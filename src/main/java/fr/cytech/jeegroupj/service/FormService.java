package fr.cytech.jeegroupj.service;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class FormService {
    private static final Pattern NAME_PATTERN = Pattern.compile("[a-zA-Z-]+");
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "((?!\\.)[\\w\\-_.]*[^.])(@\\w+)(\\.\\w+(\\.\\w+)?[^.\\W])");
    private static final Pattern PHONE_PATTERN = Pattern.compile("\\+?\\d+");
    private static final Pattern ADDRESS_PATTERN = Pattern.compile("[\\w\\-,; ]+");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
        "(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[^A-Za-z0-9 ])[\\w!@#$%^&*()+\\-=\\[\\]{};':\"\\\\|,.<>?~` ]{8,}");


    public static String parseParam(Map<String, String> params, String paramName)
        throws FormException
    {
        String param = params.get(paramName);
        if (param == null || param.isBlank()) {
            throw new FormException(paramName, "Veuillez remplir ce champ");
        }

        return param.strip();
    }

    public static String parseParam(Map<String, String> params, String paramName, int maxLength)
        throws FormException
    {
        String param = parseParam(params, paramName);

        if (param.length() > maxLength) {
            throw new FormException(paramName, "Ce champ doit faire au maximum " + maxLength + " caractères");
        }

        return param;
    }

    public static boolean validate(Pattern pattern, String string) {
        return pattern.matcher(string).matches();
    }

    public static boolean validateName(String string) {
        return validate(NAME_PATTERN, string);
    }

    public static boolean validateEmail(String string) {
        return validate(EMAIL_PATTERN, string);
    }

    public static boolean validatePhone(String string) {
        return validate(PHONE_PATTERN, string);
    }

    public static boolean validateAddress(String string) {
        return validate(ADDRESS_PATTERN, string);
    }

    public static boolean validatePassword(String string) {
        return validate(PASSWORD_PATTERN, string);
    }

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
