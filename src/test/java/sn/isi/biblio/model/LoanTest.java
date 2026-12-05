package sn.isi.biblio.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests unitaires : aucune base de données nécessaire. */
class LoanTest {

    private static final LocalDate LOAN_DATE = LocalDate.of(2026, 12, 1);

    private Loan newLoan() {
        return new Loan(new Student(), new Book(), LOAN_DATE);
    }

    @Test
    void dueDateIsFourteenDaysAfterLoanDate() {
        assertEquals(LocalDate.of(2026, 12, 15), newLoan().getDueDate());
    }

    @Test
    void newLoanIsActive() {
        assertTrue(newLoan().isActive());
    }

    @Test
    void returnedLoanIsNotActiveNorOverdue() {
        Loan loan = newLoan();
        loan.setReturnDate(LocalDate.of(2026, 12, 30));
        assertFalse(loan.isActive());
        assertFalse(loan.isOverdue(LocalDate.of(2027, 1, 10)));
    }

    @Test
    void loanIsNotOverdueOnDueDate() {
        assertFalse(newLoan().isOverdue(LocalDate.of(2026, 12, 15)));
    }

    @Test
    void loanIsOverdueTheDayAfterDueDate() {
        assertTrue(newLoan().isOverdue(LocalDate.of(2026, 12, 16)));
    }

    @Test
    void daysLateIsZeroBeforeDueDate() {
        assertEquals(0, newLoan().daysLate(LocalDate.of(2026, 12, 10)));
    }

    @Test
    void penaltyIsOneHundredFcfaPerDayLate() {
        // rendu le 20/12 pour une échéance au 15/12 : 5 jours x 100 FCFA
        assertEquals(500, newLoan().computePenalty(LocalDate.of(2026, 12, 20)));
    }

    @Test
    void noPenaltyWhenReturnedOnTime() {
        assertEquals(0, newLoan().computePenalty(LocalDate.of(2026, 12, 15)));
    }
}
