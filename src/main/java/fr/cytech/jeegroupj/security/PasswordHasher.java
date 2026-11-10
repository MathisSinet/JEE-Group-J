package fr.cytech.jeegroupj.security;

import org.mindrot.jbcrypt.BCrypt;
import java.nio.charset.StandardCharsets;

public class PasswordHasher {

    public static String hash(String password) {
        if (password == null ||
            password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Mot de passe invalide");
        }

        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }

    public static boolean verify(String password, String hash) {
        if (password == null || hash == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(password, hash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}


/*

A mettre dans le service d'authentification
// Inscription
String passwordHash = PasswordHasher.hash(password);

// Connexion
boolean valide = PasswordHasher.verify(
    passwordSaisi,
    user.getPasswordHash()
);

 */