package sn.isi.biblio.model;

public class Author {

    private Integer id;
    private String lastName;
    private String firstName;
    private String nationality;

    public Author() {
    }

    public Author(String lastName, String firstName, String nationality) {
        this.lastName = lastName;
        this.firstName = firstName;
        this.nationality = nationality;
    }

    public Author(Integer id, String lastName, String firstName, String nationality) {
        this(lastName, firstName, nationality);
        this.id = id;
    }

    public String getFullName() {
        return (firstName == null || firstName.isBlank()) ? lastName : firstName + " " + lastName;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    @Override
    public String toString() {
        return "#" + id + " " + getFullName() + (nationality != null ? " (" + nationality + ")" : "");
    }
}
