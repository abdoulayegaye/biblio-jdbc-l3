package sn.isi.biblio.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Author {

    private Integer id;
    private String lastName;
    private String firstName;
    private String nationality;

    public Author(String lastName, String firstName, String nationality) {
        this.lastName = lastName;
        this.firstName = firstName;
        this.nationality = nationality;
    }

    public String getFullName() {
        return (firstName == null || firstName.isBlank()) ? lastName : firstName + " " + lastName;
    }

    @Override
    public String toString() {
        return "#" + id + " " + getFullName() + (nationality != null ? " (" + nationality + ")" : "");
    }
}
