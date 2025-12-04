package models;

public class EBook extends Book {

    private String format;

    public EBook(String isbn, String title, String author, String genre, String format){
        super(isbn, title, author, genre, "EBook", true, false);
        this.format = format;
    }

    public String getFormat(){ return format; }
}
