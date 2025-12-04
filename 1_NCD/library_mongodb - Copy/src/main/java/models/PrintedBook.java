package models;

public class PrintedBook extends Book {
    private int pages;

    public PrintedBook(String isbn, String title, String author, String genre, int pages) {
        super(isbn, title, author, genre, "Printed");
        this.pages = pages;
    }
}
