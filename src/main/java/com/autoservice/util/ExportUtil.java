package com.autoservice.util;

import com.autoservice.model.Exportable;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class ExportUtil {

    public static void exportToCsv(String filePath, String header, List<? extends Exportable> items) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8))) {
            writer.write(header);
            writer.newLine();
            for (Exportable item : items) {
                writer.write(item.toCsvRow());
                writer.newLine();
            }
        }
    }

    public static void exportToTxt(String filePath, String title, String header, List<? extends Exportable> items) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8))) {
            String line = "=".repeat(80);
            writer.write(line); writer.newLine();
            writer.write("  " + title); writer.newLine();
            writer.write(line); writer.newLine();
            writer.write(header); writer.newLine();
            writer.write("-".repeat(80)); writer.newLine();
            for (Exportable item : items) {
                writer.write(item.toReportLine());
                writer.newLine();
            }
            writer.write(line); writer.newLine();
            writer.write("  Total: " + items.size() + " înregistrări"); writer.newLine();
            writer.write(line); writer.newLine();
        }
    }

    public static void exportReportTxt(String filePath, String content) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8))) {
            writer.write(content);
        }
    }
}
