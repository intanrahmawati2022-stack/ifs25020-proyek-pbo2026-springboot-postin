package org.delcom.ifs25020springbootpostin.framework.auth;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PasswordHasherTest {

    private final PasswordHasher hasher = new PasswordHasher();

    @Test
    void hash_berSaltDanBisaDiverifikasi() {
        String a = hasher.hash("rahasia123");
        String b = hasher.hash("rahasia123");

        assertNotEquals(a, b); // salt acak: hash sama-sama berbeda
        assertNotEquals("rahasia123", a);
        assertTrue(a.length() <= 255);
        assertTrue(hasher.matches("rahasia123", a));
        assertFalse(hasher.matches("salah", a));
    }
}
