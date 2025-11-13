import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public class Worker {
    private static final Pattern CSV_SPLIT =
            Pattern.compile(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

    public static void main(String[] args) throws Exception {
        if (args.length < 3) {
            System.err.println("Usage: Worker <file1;file2;...> <key> <value>");
            System.exit(1);
        }

        String filesArg = args[0];
        String key = args[1];
        String value = args[2];
        String[] files = filesArg.split(";");

        Result total = new Result();

        for (String file : files) {
            processFile(file.trim(), key, value, total);
        }

        System.out.println(total.orders + "," + total.revenue + "," + total.profit);
    }

    private static void processFile(String path, String key, String value, Result total) {
        try (BufferedReader br = Files.newBufferedReader(Paths.get(path))) {
            String header = br.readLine();
            if (header == null) return;
            String[] headers = splitCsv(header);
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = splitCsv(line);
                SaleRecord r = SaleRecord.fromCsv(headers, data);
                if (matches(r, key, value)) {
                    total.orders++;
                    total.revenue += r.totalRevenue;
                    total.profit += r.totalProfit;
                }
            }
        } catch (Exception e) {
            System.err.println("Worker error reading " + path + ": " + e.getMessage());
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
