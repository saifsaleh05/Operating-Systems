import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public class MultiThreadingApproach {

    public static void run(String folderPath, String key, String value) throws Exception {
        int[] threadCounts = {2, 4, 8, 16, 20};
        List<Path> csvFiles = listCsvFiles(folderPath);

        if (csvFiles.isEmpty()) {
            System.out.println("No CSV files found in " + folderPath);
            return;
        }

        System.out.println("\n===== MULTITHREADING APPROACH =====");

        for (int numThreads : threadCounts) {
            System.out.println("\nRunning with " + numThreads + " threads...");
            long start = System.currentTimeMillis();

            Result total = executeThreads(csvFiles, numThreads, key, value);

            long elapsed = System.currentTimeMillis() - start;
            System.out.printf("→ Threads: %2d | Orders: %d | Revenue: %.2f | Profit: %.2f | Time: %d ms%n",
                    numThreads, total.orders, total.revenue, total.profit, elapsed);
        }
    }

    private static Result executeThreads(List<Path> files, int numThreads, String key, String value) throws InterruptedException {
        List<List<Path>> chunks = splitFiles(files, numThreads);
        List<Thread> threads = new ArrayList<>();
        List<Result> partialResults = new ArrayList<>(Collections.nCopies(numThreads, null));

        for (int i = 0; i < numThreads; i++) {
            final int idx = i;
            final List<Path> chunk = chunks.get(i);

            Thread t = new Thread(() -> {
                Result local = new Result();
                for (Path p : chunk) {
                    processFile(p.toString(), key, value, local);
                }
                partialResults.set(idx, local);
            });

            threads.add(t);
            t.start();
        }

        for (Thread t : threads) {
            t.join();
        }

        Result total = new Result();
        for (Result r : partialResults) {
            if (r != null) total.add(r);
        }

        return total;
    }

    private static List<Path> listCsvFiles(String folderPath) throws IOException {
        List<Path> files = new ArrayList<>();
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(Paths.get(folderPath), "*.csv")) {
            for (Path p : ds) files.add(p.toAbsolutePath());
        }
        Collections.sort(files);
        return files;
    }

    private static List<List<Path>> splitFiles(List<Path> files, int parts) {
        List<List<Path>> chunks = new ArrayList<>();
        for (int i = 0; i < parts; i++) chunks.add(new ArrayList<>());
        for (int i = 0; i < files.size(); i++) {
            chunks.get(i % parts).add(files.get(i));
        }
        return chunks;
    }

    private static final Pattern CSV_SPLIT =
            Pattern.compile(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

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
                    synchronized (total) {
                        total.orders++;
                        total.revenue += r.totalRevenue;
                        total.profit += r.totalProfit;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Thread error reading " + path + ": " + e.getMessage());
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
