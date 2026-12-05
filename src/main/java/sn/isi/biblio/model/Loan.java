package sn.isi.biblio.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Loan {

    /** Durée d'un emprunt, en jours. */
    public static final int LOAN_DURATION_DAYS = 14;
    /** Pénalité de retard, en FCFA par jour. */
    public static final int PENALTY_PER_DAY = 100;

    private Integer id;
    private Student student;
    private Book book;
    private LocalDate loanDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private int penalty;

    public Loan() {
    }

    /** Nouvel emprunt démarrant à la date donnée, échéance à +14 jours. */
    public Loan(Student student, Book book, LocalDate loanDate) {
        this.student = student;
        this.book = book;
        this.loanDate = loanDate;
        this.dueDate = loanDate.plusDays(LOAN_DURATION_DAYS);
    }

    /** Emprunt en cours : le livre n'est pas encore rendu. */
    public boolean isActive() {
        return returnDate == null;
    }

    /** En retard : en cours et échéance dépassée. */
    public boolean isOverdue(LocalDate today) {
        return isActive() && dueDate.isBefore(today);
    }

    /** Jours de retard à une date donnée (0 si pas de retard). */
    public long daysLate(LocalDate referenceDate) {
        long days = ChronoUnit.DAYS.between(dueDate, referenceDate);
        return Math.max(0, days);
    }

    /** Pénalité due si le livre est rendu à la date donnée. */
    public int computePenalty(LocalDate returnedOn) {
        return (int) daysLate(returnedOn) * PENALTY_PER_DAY;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }

    public LocalDate getLoanDate() { return loanDate; }
    public void setLoanDate(LocalDate loanDate) { this.loanDate = loanDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    public int getPenalty() { return penalty; }
    public void setPenalty(int penalty) { this.penalty = penalty; }

    @Override
    public String toString() {
        String status = isActive() ? "en cours" : "rendu le " + returnDate;
        return String.format("#%d %s -> \"%s\" | du %s au %s | %s%s",
                id,
                student != null ? student.getFullName() : "?",
                book != null ? book.getTitle() : "?",
                loanDate, dueDate, status,
                penalty > 0 ? " | pénalité " + penalty + " FCFA" : "");
    }
}
