package sn.isi.biblio.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Getter
@Setter
@NoArgsConstructor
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
