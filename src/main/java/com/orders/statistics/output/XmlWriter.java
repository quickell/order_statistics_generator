package com.orders.statistics.output;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

// writes statistics to an xml file
public class XmlWriter {
    /**
     * @param statistics statistics
     * @param outputPath path to the output file
     * @throws IOException if error while writing
     */
    public void writeStatistics(Map<String, Long> statistics, Path outputPath) throws IOException {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<statistics>\n");
        
        for (Map.Entry<String, Long> entry : statistics.entrySet()) {
            xml.append("  <item>\n");
            xml.append("  <value>").append(escapeXml(entry.getKey())).append("</value>\n");
            xml.append("  <count>").append(entry.getValue()).append("</count>\n");
            xml.append("  </item>\n");
        }
        
        xml.append("</statistics>\n");
        
        Files.writeString(outputPath, xml.toString());
    }
    
//escapes special xml symbols 
    private String escapeXml(String text) {
        return text.replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;");
    }
}

