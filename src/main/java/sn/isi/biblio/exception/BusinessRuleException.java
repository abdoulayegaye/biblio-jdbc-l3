package sn.isi.biblio.exception;

/** Violation d'une règle métier (ISBN déjà utilisé, catégorie encore utilisée...). */
public class BusinessRuleException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BusinessRuleException(String message) {
        super(message);
    }
}
