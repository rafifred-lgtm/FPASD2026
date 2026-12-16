import java.util.ArrayList;
import java.util.List;

public class CatalogBST {
    BookNode root;

    public void insert(Book book) {
        root = insertRec(root, book);
    }

    private BookNode insertRec(BookNode root, Book book) {
        if (root == null) {
            return new BookNode(book);
        }
        if (book.catalogId < root.book.catalogId) {
            root.left = insertRec(root.left, book);
        } else if (book.catalogId > root.book.catalogId) {
            root.right = insertRec(root.right, book);
        } else {

            root.book.stock += book.stock;
            for (int i = 0; i < root.book.branchStocks.length; i++) {
                root.book.branchStocks[i] += book.branchStocks[i];
            }
            root.book.demandCount += book.demandCount;
        }
        return root;
    }

    public Book search(int catalogId) {
        return searchRec(root, catalogId);
    }

    private Book searchRec(BookNode root, int catalogId) {
        if (root == null) {
            return null;
        }
        if (catalogId == root.book.catalogId) {
            return root.book;
        }
        if (catalogId < root.book.catalogId) {
            return searchRec(root.left, catalogId);
        }
        return searchRec(root.right, catalogId);
    }

    public Book findMin() {
        if (root == null) {
            return null;
        }
        BookNode curr = root;
        while (curr.left != null) {
            curr = curr.left;
        }
        return curr.book;
    }

    public Book findMax() {
        if (root == null) {
            return null;
        }
        BookNode curr = root;
        while (curr.right != null) {
            curr = curr.right;
        }
        return curr.book;
    }

    public List<Book> getSortedCatalog() {
        List<Book> list = new ArrayList<>();
        inOrderRec(root, list);
        return list;
    }

    private void inOrderRec(BookNode root, List<Book> list) {
        if (root != null) {
            inOrderRec(root.left, list);
            list.add(root.book);
            inOrderRec(root.right, list);
        }
    }
}