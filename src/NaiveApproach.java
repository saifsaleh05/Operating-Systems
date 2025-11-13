import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public class NaiveApproach {

    private static final Pattern CSV_SPLIT =
            Pattern.compile(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

    public static Result run(String folderPath, String key, String value) {
        Result total = new Result();
        List<Path> csvFiles = listCsvFiles(folderPath);
        if (csvFiles.isEmpty()) {
            System.out.println("No CSV files found in " + folderPath);
            return total;
        }

        for (Path file : csvFiles) {
            processFile(file.toString(), key, value, total);
        }
        return total;
    }

    private static List<Path> listCsvFiles(String folderPath) {
        List<Path> files = new ArrayList<>();
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(Paths.get(folderPath), "*.csv")) {
            for (Path p : ds) files.add(p);
        } catch (IOException e) {
            System.err.println("Error reading folder: " + e.getMessage());
        }
        return files;
    }

    private static void processFile(String path, String key, String value, Result total) {
        try (BufferedReader br = Files.newBufferedReader(Paths.get(path))) {
            String header = br.readLine();
            if (header == null) return;

            String[] headers = splitCsv(header);
            String line;

            while ((line = br.readLine()) != null) {
                String[] data = splitCsv(line);
                SaleRecord record = SaleRecord.fromCsv(headers, data);

                if (matches(record, key, value)) {
                    total.orders++;
                    total.revenue += record.totalRevenue;
                    total.profit += record.totalProfit;
                }
            }

        } catch (Exception e) {
            System.err.println("Error reading " + path + ": " + e.getMessage());
        }
    }

    private static boolean matches(SaleRecord r, String key, String value) {
        value = value.trim().toLowerCase();
        return switch (key.toLowerCase()) {
            case "region" -> r.region.toLowerCase().equals(value);
            case "country" -> r.country.toLowerCase().equals(value);
            case "itemtype", "item type" -> r.itemType.toLowerCase().equals(value);
            case "saleschannel", "sales channel" -> r.salesChannel.toLowerCase().equals(value);
            default -> false;
        };
    }

    private static String[] splitCsv(String line) {
        List<String> out = new ArrayList<>();
        Matcher m = CSV_SPLIT.matcher(line);
        int prev = 0;
        while (m.find()) {
            out.add(line.substring(prev, m.start()));
            prev = m.end();
        }
        out.add(line.substring(prev));
        for (int i = 0; i < out.size(); i++) {
            String s = out.get(i).trim();
            if (s.startsWith("\"") && s.endsWith("\"") && s.length() > 1)
                s = s.substring(1, s.length() - 1);
            out.set(i, s);
        }
        return out.toArray(new String[0]);
    }
}
