import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("========== Sales Data Analysis ==========");
        System.out.println("Filter by:");
        System.out.println("(a) Region");
        System.out.println("(b) Country");
        System.out.println("(c) Item Type");
        System.out.println("(d) Sales Channel");
        System.out.println("----------------------------------------");
        System.out.print("Enter your choice (a/b/c/d): ");
        String choice = sc.nextLine().trim().toLowerCase();

        String key;
        switch (choice) {
            case "a" -> key = "region";
            case "b" -> key = "country";
            case "c" -> key = "itemtype";
            case "d" -> key = "saleschannel";
            default -> {
                System.out.println("Invalid input, defaulting to 'country'");
                key = "country";
            }
        }

        System.out.print("Enter filter value (example: Ireland, Clothes, etc): ");
        String value = sc.nextLine().trim();
        String folderPath = "/Users/saif/Desktop/Operating Systems/Projects/OSProject1/sales-data-1M";

        System.out.println("\n=== Running Naive Approach ===");
        long startNaive = System.currentTimeMillis();
        Result naiveResult = NaiveApproach.run(folderPath, key, value);
        long timeNaive = System.currentTimeMillis() - startNaive;

        System.out.println("\n--------- Naive Results ---------");
        System.out.println("Total Orders: " + naiveResult.orders);
        System.out.printf("Total Revenue: %.2f\n", naiveResult.revenue);
        System.out.printf("Total Profit: %.2f\n", naiveResult.profit);
        System.out.println("Execution Time: " + timeNaive + " ms");
        System.out.println("----------------------------------");

        try {
            MultiProcessingApproach.run(folderPath, key, value);
        } catch (Exception e) {
            System.err.println("Error in multiprocessing: " + e.getMessage());
        }
        try {
            MultiThreadingApproach.run(folderPath, key, value);
        } catch (Exception e) {
            System.err.println("Error in multithreading: " + e.getMessage());
        }
    }
}
