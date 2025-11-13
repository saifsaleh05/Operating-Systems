import java.io.*;
import java.nio.file.*;
import java.util.*;

public class MultiProcessingApproach {

    public static void run(String folderPath, String key, String value) throws Exception {
        int[] processCounts = {2, 4, 8, 16, 20};
        List<Path> csvFiles = listCsvFiles(folderPath);

        if (csvFiles.isEmpty()) {
            System.out.println("No CSV files found in " + folderPath);
            return;
        }

        System.out.println("\n===== MULTIPROCESSING APPROACH =====");

        for (int numProcs : processCounts) {
            System.out.println("\nRunning with " + numProcs + " child processes...");
            long start = System.currentTimeMillis();

            Result total = executeProcesses(csvFiles, numProcs, key, value);

            long elapsed = System.currentTimeMillis() - start;
            System.out.printf("→ Processes: %2d | Orders: %d | Revenue: %.2f | Profit: %.2f | Time: %d ms%n", numProcs, total.orders, total.revenue, total.profit, elapsed);
        }
    }

    private static Result executeProcesses(List<Path> files, int numProcs, String key, String value) throws Exception {
        List<List<Path>> chunks = splitFiles(files, numProcs);
        List<Process> processes = new ArrayList<>();
        List<String> outputs = new ArrayList<>();
        String javaCmd = System.getProperty("java.home") + File.separator + "bin" + File.separator + "java";

        for (List<Path> chunk : chunks) {
            if (chunk.isEmpty()) continue;
            String fileArg = String.join(";", chunk.stream().map(Path::toString).toArray(String[]::new));

            List<String> command = new ArrayList<>();
            command.add(javaCmd);
            command.add("-cp");
            command.add(System.getProperty("java.class.path"));
            command.add("Worker");
            command.add(fileArg);
            command.add(key);
            command.add(value);

            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            Process p = pb.start();
            processes.add(p);
        }

        for (Process p : processes) {
            BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line = br.readLine();
            if (line != null) outputs.add(line.trim());
            p.waitFor();
        }

        Result total = new Result();
        for (String out : outputs) {
            total.add(Result.parse(out));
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
}
