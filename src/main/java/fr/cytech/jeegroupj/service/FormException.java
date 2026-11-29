package fr.cytech.jeegroupj.service;

import java.util.Map;

/**
 * Exception to represent invalid form parameters
 */
public class FormException extends Exception {
    /**
     * Name of the invalid attribute
     */
    private String attributeName;

    /**
     * Builds a new FormException
     * @param message error message
     */
    public FormException(String message) {
        super(message);
    }

    /**
     * Builds a new FormException
     * @param attributeName name of the invalid attribute
     * @param message error message
     */
    public FormException(String attributeName, String message) {
        this(message);
        this.attributeName = attributeName;
    }

    /**
     * Invalid attribute
     * @return the invalid attribute, or null for a non-field-related error
     */
    public String getAttributeName() {
        return attributeName;
    }

    /**
     * Returns a map representing the error
     * @return {attribute: message}
     */
    public Map<String, String> getErrorMap() {
        return Map.of(attributeName != null ? attributeName : "global", getMessage());
    }

    public String getMessageWithField() {
        if (getAttributeName() != null)
            return "Erreur dans le champ " + getAttributeName() + " : " + getMessage();
        else return getMessage();
    }
}
