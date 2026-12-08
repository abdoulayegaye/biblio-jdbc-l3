package sn.isi.biblio.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Book {

    private Integer id;
    private String isbn;
    private String title;
    private Integer publicationYear;
    private String publisher;
    private Integer pageCount;
    private int totalCopies;
    private int availableCopies;
    private Category category;
    private Author author;

    public Book(String isbn, String title, Integer publicationYear, String publisher, Integer pageCount,
                int totalCopies, Category category, Author author) {
        this.isbn = isbn;
        this.title = title;
        this.publicationYear = publicationYear;
        this.publisher = publisher;
        this.pageCount = pageCount;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;   // un livre neuf : tous les exemplaires sont en rayon
        this.category = category;
        this.author = author;
    }

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    @Override
    public String toString() {
        return String.format("#%d %s - %s [%s] %d/%d dispo.",
                id, title,
                author != null ? author.getFullName() : "?",
                category != null ? category.getLabel() : "?",
                availableCopies, totalCopies);
    }
}
