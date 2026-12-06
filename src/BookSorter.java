import java.util.List;

public class BookSorter {
    public static void sortByLowestStock(List<Book> books) {
        int n = books.size();
        for (int i = 0; i < n - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < n; j++) {
                if (books.get(j).stock < books.get(minIdx).stock) {
                    minIdx = j;
                }
            }
            Book temp = books.get(minIdx);
            books.set(minIdx, books.get(i));
            books.set(i, temp);
        }
    }

    public static void sortByHighestDemand(List<Book> books) {
        int n = books.size();
        for (int i = 0; i < n - 1; i++) {
            int maxIdx = i;
            for (int j = i + 1; j < n; j++) {
                if (books.get(j).demandCount > books.get(maxIdx).demandCount) {
                    maxIdx = j;
                }
            }
            Book temp = books.get(maxIdx);
            books.set(maxIdx, books.get(i));
            books.set(i, temp);
        }
    }
}
