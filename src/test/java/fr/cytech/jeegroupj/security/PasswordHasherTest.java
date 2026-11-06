
package fr.cytech.jeegroupj.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PasswordHasherTest {

    // Test 1 : Un mot de passe peut être haché
    @Test
    void testHash() {
        String password = "Assurance2026!";

        String hash = PasswordHasher.hash(password);

        assertNotNull(hash);
        assertNotEquals(password, hash);
    }

    // Test 2 : Deux mots de passe identiques
    // produisent des hachages différents
    @Test
    void testSalt() {
        String password = "Assurance2026!";

        String hash1 = PasswordHasher.hash(password);
        String hash2 = PasswordHasher.hash(password);

        assertNotEquals(hash1, hash2);
    }

    // Test 3 : Vérification d'un bon mot de passe
    @Test
    void testCorrectPassword() {
        String password = "Assurance2026!";

        String hash = PasswordHasher.hash(password);

        assertTrue(PasswordHasher.verify(password, hash));
    }

    // Test 4 : Vérification d'un mauvais mot de passe
    @Test
    void testIncorrectPassword() {
        String hash = PasswordHasher.hash("Assurance2026!");

        assertFalse(
            PasswordHasher.verify("WrongPassword", hash)
        );
    }

    // Test 5 : Gestion des valeurs nulles
    @Test
    void testNullPassword() {
        assertThrows(
            IllegalArgumentException.class,
            () -> PasswordHasher.hash(null)
        );

        assertFalse(PasswordHasher.verify(null, null));
    }
}
