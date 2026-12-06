public class BookNode {
    Book book;
    BookNode left;
    BookNode right;

    public BookNode(Book book) {
        this.book = book;
        this.left = null;
        this.right = null;
    }
}