package sn.isi.biblio.model;

public class Student {

    private Integer id;
    private String studentNumber;
    private String lastName;
    private String firstName;
    private String email;
    private String program;
    private String level;

    public Student() {
    }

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

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getStudentNumber() { return studentNumber; }
    public void setStudentNumber(String studentNumber) { this.studentNumber = studentNumber; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getProgram() { return program; }
    public void setProgram(String program) { this.program = program; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    @Override
    public String toString() {
        return String.format("#%d %s %s - %s (%s %s)", id, studentNumber, getFullName(), email, program, level);
    }
}
