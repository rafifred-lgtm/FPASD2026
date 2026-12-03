public class Book {
    int catalogId;
    String title;
    String author;
    int stock;
    int demandCount;
    int branchId; // Lokasi cabang penyimpanan buku (0-5)

    public Book(int catalogId, String title, String author, int stock, int demandCount, int branchId) {
        this.catalogId = catalogId;
        this.title = title;
        this.author = author;
        this.stock = stock;
        this.demandCount = demandCount;
        this.branchId = branchId;
    }
}