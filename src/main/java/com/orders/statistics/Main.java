package com.orders.statistics;

import com.orders.statistics.model.Order;
import com.orders.statistics.output.XmlWriter;
import com.orders.statistics.parser.JsonParser;
import com.orders.statistics.statistics.StatisticsCalculator;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;

// main class for program to generate statistics from Json files supports parallel processing of files  
public class Main {
    private static final JsonParser parser = new JsonParser();
    private static final StatisticsCalculator calculator = new StatisticsCalculator();
    private static final XmlWriter writer = new XmlWriter();
// if the user runs the program without arguments or with one argument they will see a prompt on how to run it correctly :)
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Використання: java -jar statistics-generator.jar <шлях_до_папки> <назва_атрибута> [кількість_потоків]");
            System.out.println("Приклад: java -jar statistics-generator.jar ./data status 4");
            System.out.println("\nДоступні атрибути:");
            System.out.println("  - id");
            System.out.println("  - client_id");
            System.out.println("  - order_date");
            System.out.println("  - status");
            System.out.println("  - categories (багатозначний, через кому)");
            System.out.println("  - amount");
            System.out.println("  - payment_method");
            System.exit(1);
        }
        String directoryPath = args[0];
        String attributeName = args[1];
        
        // number of threads
        int threadCount;
        if (args.length > 2) {
            threadCount = Integer.parseInt(args[2]);
        } else {
            // automaticaly number of cores * 2
            int availableProcessors = Runtime.getRuntime().availableProcessors();
            threadCount = availableProcessors * 2;
            System.out.println("Кількість потоків не вказано. Використовується оптимальне значення: " + threadCount + " (ядер CPU: " + availableProcessors + ")");
        }
        try {
            long startTime = System.currentTimeMillis();
            // collect all json files
            List<Path> jsonFiles = collectJsonFiles(Paths.get(directoryPath));
            if (jsonFiles.isEmpty()) {
                System.out.println("JSON файли не знайдено в директорії: " + directoryPath);
                System.exit(1);
            }
            
            System.out.println("Знайдено " + jsonFiles.size() + " JSON файлів");
            System.out.println("Використовується " + threadCount + " потоків");
            
            List<Order> allOrders = parseFilesParallel(jsonFiles, threadCount);
            
            System.out.println("Загальна кількість замовлень: " + allOrders.size());

            Map<String, Long> statistics = calculator.calculateStatistics(allOrders, attributeName);
            statistics = calculator.sortByCountDescending(statistics);
            
            // write result to xml file
            String outputFileName = "statistics_by_" + attributeName + ".xml";
            Path outputPath = Paths.get(outputFileName);
            writer.writeStatistics(statistics, outputPath);
            
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            
            System.out.println("Статистика збережена в файл: " + outputFileName);
            System.out.println("Час виконання: " + duration + " мс");
            System.out.println("Знайдено " + statistics.size() + " унікальних значень");
            
        } catch (IllegalArgumentException e) {
            System.err.println("Помилка аргументів: " + e.getMessage());
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Помилка вводу/виводу: " + e.getMessage());
            System.exit(1);
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Помилка виконання: " + e.getMessage());
            System.exit(1);
        }
    }
    
    //collect all json files from the directory
    private static List<Path> collectJsonFiles(Path directory) throws IOException {
        List<Path> jsonFiles = new ArrayList<>();
        
        if (!Files.exists(directory) || !Files.isDirectory(directory)) {
            throw new IllegalArgumentException("Директорія не існує: " + directory);
        }
        try (Stream<Path> paths = Files.walk(directory)) {
            paths.filter(Files::isRegularFile)
            .filter(path -> path.toString().toLowerCase().endsWith(".json"))
            .forEach(jsonFiles::add);
        }
        return jsonFiles;
    }
    //parse files in parallel using thread pool
    private static List<Order> parseFilesParallel(List<Path> jsonFiles, int threadCount) 
        throws InterruptedException, ExecutionException {
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<List<Order>>> futures = new ArrayList<>();
        // start parsing each file in a separate thread
        for (Path file : jsonFiles) {
            Future<List<Order>> future = executor.submit(() -> {
                try {
                    return parser.parseFile(file);
                } catch (IOException e) {
                    System.err.println("Помилка при парсингу " + file + ": " + e.getMessage());
                    return Collections.emptyList();
                }
            });
            futures.add(future);
        }
        
        // collect ALL parsed orders
        List<Order> allOrders = new ArrayList<>();
        for (Future<List<Order>> future : futures) {
            allOrders.addAll(future.get());
        }
        executor.shutdown();
        return allOrders;
    }
}

