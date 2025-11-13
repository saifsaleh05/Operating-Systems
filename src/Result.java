public class Result {
    public long orders;
    public double revenue;
    public double profit;

    public void add(Result other) {
        this.orders += other.orders;
        this.revenue += other.revenue;
        this.profit += other.profit;
    }
    public static Result parse(String line) {
        Result r = new Result();
        if (line == null || line.isEmpty()) return r;
        try {
            String[] parts = line.split(",");
            if (parts.length >= 3) {
                r.orders = Long.parseLong(parts[0].trim());
                r.revenue = Double.parseDouble(parts[1].trim());
                r.profit = Double.parseDouble(parts[2].trim());
            }
        } catch (Exception e) {
            System.err.println("Error parsing result line: " + line);
        }
        return r;
    }
}
