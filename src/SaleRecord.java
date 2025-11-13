public class SaleRecord {
    String region, country, itemType, salesChannel;
    double totalRevenue, totalProfit;

    public static SaleRecord fromCsv(String[] headers, String[] values) {
        SaleRecord r = new SaleRecord();
        for (int i = 0; i < headers.length && i < values.length; i++) {
            String h = headers[i].trim().toLowerCase();
            String v = values[i].trim();
            try {
                if (h.contains("region")) r.region = v;
                else if (h.contains("country")) r.country = v;
                else if (h.contains("item type")) r.itemType = v;
                else if (h.contains("sales channel")) r.salesChannel = v;
                else if (h.contains("total revenue")) r.totalRevenue = Double.parseDouble(v);
                else if (h.contains("total profit")) r.totalProfit = Double.parseDouble(v);
            } catch (Exception ignored) {}
        }
        return r;
    }
}
