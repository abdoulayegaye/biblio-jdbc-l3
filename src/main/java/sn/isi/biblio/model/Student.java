package sn.isi.biblio.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Student {

    private Integer id;
    private String studentNumber;
    private String lastName;
    private String firstName;
    private String email;
    private String program;
    private String level;

    public Student(String studentNumber, String lastName, String firstName, String email,
                   String program, String level) {
        this.studentNumber = studentNumber;
        this.lastName = lastName;
        this.firstName = firstName;
        this.email = email;
        this.program = program;
        this.level = level;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    @Override
    public String toString() {
        return String.format("#%d %s %s - %s (%s %s)", id, studentNumber, getFullName(), email, program, level);
    }
}
