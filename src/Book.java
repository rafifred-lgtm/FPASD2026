public class Book {
    int catalogId;
    String title;
    String author;
    int stock;
    int demandCount;
    int branchId;
    int[] branchStocks;


    public Book(int catalogId, String title, String author, int stock, int demandCount, int branchId) {
        this.catalogId = catalogId;
        this.title = title;
        this.author = author;
        this.stock = stock;
        this.demandCount = demandCount;
        this.branchId = branchId;
        this.branchStocks = new int[6];
        if (branchId >= 0 && branchId < 6) {
            this.branchStocks[branchId] = stock;
        }
    }

    public boolean transferStock(int fromBranch, int toBranch, int qty) {
        if (qty <= 0 || branchStocks[fromBranch] < qty) {
            return false;
        }
        branchStocks[fromBranch] -= qty;
        branchStocks[toBranch] += qty;

        if (branchStocks[fromBranch] == 0) {
            this.branchId = toBranch;
        }
        return true;
    }
    
    public String getStockDistribution(String[] branchNames) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < branchStocks.length; i++) {
            if (branchStocks[i] > 0) {
                if (sb.length() > 0) {
                    sb.append(", ");
                }
                String shortName = branchNames[i].replace("Cabang ", "").replace("Perpus ", "");
                sb.append(shortName).append(":").append(branchStocks[i]);
            }
        }
        return sb.length() > 0 ? sb.toString() : "Habis";
    }
}