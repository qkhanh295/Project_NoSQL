package models;

public class Book {
    protected String isbn;
    protected String title;
    protected String author;
    protected String genre;
    protected String bookType;
    protected boolean isAvailable;
    protected boolean isBorrowable;

    public Book(){}

    public Book(String isbn, String title, String author, String genre,
                String bookType, boolean isAvailable, boolean isBorrowable){
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.bookType = bookType;
        this.isAvailable = isAvailable;
        this.isBorrowable = isBorrowable;
    }

    public String getIsbn(){ return isbn; }
    public String getTitle(){ return title; }
    public String getAuthor(){ return author; }
    public String getGenre(){ return genre; }
    public String getBookType(){ return bookType; }
    public boolean isAvailable(){ return isAvailable; }
}
