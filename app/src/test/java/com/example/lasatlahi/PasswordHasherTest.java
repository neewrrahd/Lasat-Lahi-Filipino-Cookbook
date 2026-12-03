package com.example.lasatlahi;

import org.junit.Test;
import static org.junit.Assert.*;

public class PasswordHasherTest {

    @Test
    public void hashesAreNotStoredAsPlaintext() {
        String password = "LasaLahi-Portfolio-2026";
        String hash = PasswordHasher.hashPassword(password);

        assertNotEquals(password, hash);
        assertTrue(PasswordHasher.isHashedPassword(hash));
    }

    @Test
    public void correctPasswordVerifies() {
        String hash = PasswordHasher.hashPassword("correct horse battery staple");
        assertTrue(PasswordHasher.verifyPassword("correct horse battery staple", hash));
    }

    @Test
    public void incorrectPasswordDoesNotVerify() {
        String hash = PasswordHasher.hashPassword("correct horse battery staple");
        assertFalse(PasswordHasher.verifyPassword("incorrect password", hash));
    }

    @Test
    public void eachHashUsesItsOwnSalt() {
        String first = PasswordHasher.hashPassword("same password");
        String second = PasswordHasher.hashPassword("same password");
        assertNotEquals(first, second);
        assertTrue(PasswordHasher.verifyPassword("same password", first));
        assertTrue(PasswordHasher.verifyPassword("same password", second));
    }
}
