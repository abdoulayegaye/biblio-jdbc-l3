package sn.isi.biblio.model;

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

    public Book() {
    }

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

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Integer getPublicationYear() { return publicationYear; }
    public void setPublicationYear(Integer publicationYear) { this.publicationYear = publicationYear; }

    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }

    public Integer getPageCount() { return pageCount; }
    public void setPageCount(Integer pageCount) { this.pageCount = pageCount; }

    public int getTotalCopies() { return totalCopies; }
    public void setTotalCopies(int totalCopies) { this.totalCopies = totalCopies; }

    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public Author getAuthor() { return author; }
    public void setAuthor(Author author) { this.author = author; }

    @Override
    public String toString() {
        return String.format("#%d %s - %s [%s] %d/%d dispo.",
                id, title,
                author != null ? author.getFullName() : "?",
                category != null ? category.getLabel() : "?",
                availableCopies, totalCopies);
    }
}
