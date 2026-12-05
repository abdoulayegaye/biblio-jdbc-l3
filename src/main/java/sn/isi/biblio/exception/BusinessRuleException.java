package sn.isi.biblio.exception;

/** Violation d'une règle métier (stock épuisé, trop d'emprunts, retard...). */
public class BusinessRuleException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BusinessRuleException(String message) {
        super(message);
    }
}
