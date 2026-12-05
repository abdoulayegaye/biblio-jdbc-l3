package sn.isi.biblio.service;

import sn.isi.biblio.exception.BusinessRuleException;

/** Contrôles de saisie communs aux services. */
final class Validation {

    private Validation() {
    }

    static String required(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleException("Le champ « " + fieldName + " » est obligatoire.");
        }
        return value.trim();
    }

    static String optional(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
