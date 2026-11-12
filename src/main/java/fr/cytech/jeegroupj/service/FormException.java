package fr.cytech.jeegroupj.service;

import java.util.Map;

public class FormException extends Exception {
    private String attributeName;

    public FormException(String message) {
        super(message);
    }

    public FormException(String attributeName, String message) {
        this(message);
        this.attributeName = attributeName;
    }

    public String getAttributeName() {
        return attributeName;
    }

    public Map<String, String> getErrorMap() {
        return Map.of(attributeName != null ? attributeName : "global", getMessage());
    }
}
