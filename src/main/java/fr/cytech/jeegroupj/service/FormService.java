package fr.cytech.jeegroupj.service;

import jakarta.servlet.http.HttpServletRequest;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Useful functions for forms
 */
public class FormService {
    private static final Pattern NAME_PATTERN = Pattern.compile("[a-zA-Z-]+");
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "((?!\\.)[\\w\\-_.]*[^.])(@\\w+)(\\.\\w+(\\.\\w+)?[^.\\W])");
    private static final Pattern PHONE_PATTERN = Pattern.compile("\\+?\\d+");
    private static final Pattern ADDRESS_PATTERN = Pattern.compile("[\\w\\-,; ]+");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
        "(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[^A-Za-z0-9 ])[\\w!@#$%^&*()+\\-=\\[\\]{};':\"\\\\|,.<>?~` ]{8,}");


    /**
     * Parses a parameter
     * @param params map of parameters
     * @param paramName name of the parameter to parse
     * @return the value of the parameter, with leading and trailing whitespace removed
     * @throws FormException if the parameter is absent or blank
     */
    public static String parseParam(Map<String, String> params, String paramName)
        throws FormException
    {
        String param = params.get(paramName);
        if (param == null || param.isBlank()) {
            throw new FormException(paramName, "Veuillez remplir ce champ");
        }

        return param.strip();
    }

    /**
     * Parses a parameter
     * @param params map of parameters
     * @param paramName name of the parameter to parse
     * @param maxLength maximum length of the parameter
     * @return the value of the parameter, with leading and trailing whitespace removed
     * @throws FormException if the parameter is absent, blank or exceeds the character limit
     */
    public static String parseParam(Map<String, String> params, String paramName, int maxLength)
        throws FormException
    {
        String param = parseParam(params, paramName);

        if (param.length() > maxLength) {
            throw new FormException(paramName, "Ce champ doit faire au maximum " + maxLength + " caractères");
        }

        return param;
    }

    /**
     * Checks if the given string matches the given regex pattern
     * @param pattern regex pattern
     * @param string string to check the pattern in
     * @return true if the string matches the pattern
     */
    public static boolean validate(Pattern pattern, String string) {
        return pattern.matcher(string).matches();
    }

    /**
     * Checks if the given string is a valid name
     * @param string string to check
     * @return true if the string is a valid name
     */
    public static boolean validateName(String string) {
        return validate(NAME_PATTERN, string);
    }

    /**
     * Checks if the string is a valid email
     * @param string string to check
     * @return true if the string is a valid email
     */
    public static boolean validateEmail(String string) {
        return validate(EMAIL_PATTERN, string);
    }

    /**
     * Checks if the string is a valid phone number
     * @param string string to check
     * @return true if the string is a valid phone number
     */
    public static boolean validatePhone(String string) {
        return validate(PHONE_PATTERN, string);
    }

    /**
     * Checks if the string is a valid postal address
     * @param string string to check
     * @return true if the string is a valid address
     */
    public static boolean validateAddress(String string) {
        return validate(ADDRESS_PATTERN, string);
    }

    /**
     * Checks if the string is a strong enough password
     * @param string string to check
     * @return true if the string is a strong enough password
     */
    public static boolean validatePassword(String string) {
        return validate(PASSWORD_PATTERN, string);
    }

    /**
     * Converts a parameter map given by {@link HttpServletRequest#getParameterMap()} to {@code Map<String, String>}
     * @param oldMap map given by {@link HttpServletRequest#getParameterMap()}
     * @return a new map replacing all {@code String[]} by their first element, if present
     */
    public static Map<String, String> convertParameterMap(Map<String, String[]> oldMap) {
        Map<String, String> map = new HashMap<>();

        oldMap.forEach((paramName, paramList) -> {
            if (paramList != null && paramList.length > 0) {
                map.put(paramName, paramList[0]);
            }
        });

        return map;
    }
}
