package fr.cytech.jeegroupj.service;

import java.util.HashMap;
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
        Map<String, String> map = new HashMap<>(1);
        map.put(attributeName != null ? attributeName : "global", getMessage());
        return map;
    }
}
