package models;

public class Book {
    protected String isbn;
    protected String title;
    protected String author;
    protected String genre;
    protected String type;

    public Book(String isbn, String title, String author, String genre, String type) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.type = type;
    }

    public String getISBN() { return isbn; }
}
