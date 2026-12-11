package org.delcom.ifs25020springbootpostin.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.delcom.ifs25020springbootpostin.domain.entity.Role;
import org.delcom.ifs25020springbootpostin.domain.entity.User;
import org.delcom.ifs25020springbootpostin.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

class UserTest {

    @Test
    void create_merapikanUsernameDanNama() {
        User u = User.create("  Budi.Santoso ", "  Budi Santoso ", "hash", Role.USER);

        assertEquals("budi.santoso", u.getUsername());
        assertEquals("Budi Santoso", u.getNamaLengkap());
        assertEquals("hash", u.getPasswordHash());
        assertEquals(Role.USER, u.getRole());
        assertFalse(u.isAdmin());
        assertNull(u.getId());
        assertNull(u.getFotoPath());
    }

    @Test
    void create_roleKosong_menjadiUser() {
        assertEquals(Role.USER, User.create("budi", "Budi", "h", null).getRole());
    }

    @Test
    void create_admin() {
        assertTrue(User.create("root", "Root", "h", Role.ADMIN).isAdmin());
    }

    @Test
    void create_usernameKosong_ditolak() {
        assertThrows(ValidationException.class, () -> User.create(null, "Budi", "h", Role.USER));
        assertThrows(ValidationException.class, () -> User.create("  ", "Budi", "h", Role.USER));
    }

    @Test
    void create_usernameTerlaluPendekAtauPanjang_ditolak() {
        assertThrows(ValidationException.class, () -> User.create("ab", "Budi", "h", Role.USER));
        assertThrows(ValidationException.class,
                () -> User.create("a".repeat(51), "Budi", "h", Role.USER));
    }

    @Test
    void create_usernameBerkarakterTerlarang_ditolak() {
        assertThrows(ValidationException.class, () -> User.create("budi santoso", "Budi", "h", Role.USER));
        assertThrows(ValidationException.class, () -> User.create("budi@mail", "Budi", "h", Role.USER));
    }

    @Test
    void create_namaKosongAtauTerlaluPanjang_ditolak() {
        assertThrows(ValidationException.class, () -> User.create("budi", null, "h", Role.USER));
        assertThrows(ValidationException.class, () -> User.create("budi", " ", "h", Role.USER));
        assertThrows(ValidationException.class,
                () -> User.create("budi", "n".repeat(201), "h", Role.USER));
    }

    @Test
    void create_hashKosong_ditolak() {
        assertThrows(ValidationException.class, () -> User.create("budi", "Budi", null, Role.USER));
        assertThrows(ValidationException.class, () -> User.create("budi", "Budi", " ", Role.USER));
    }

    @Test
    void restore_tanpaId_ditolak() {
        assertThrows(ValidationException.class,
                () -> User.restore(null, "budi", "h", "Budi", Role.USER, null));
    }

    @Test
    void restore_dan_withId() {
        User u = User.restore(3L, "budi", "h", "Budi", Role.ADMIN, " /uploads/a.png ");

        assertEquals(3L, u.getId());
        assertEquals("/uploads/a.png", u.getFotoPath());
        assertEquals(9L, u.withId(9L).getId());
    }

    @Test
    void restore_fotoKosong_menjadiNull() {
        assertNull(User.restore(1L, "budi", "h", "Budi", Role.USER, "  ").getFotoPath());
    }

    @Test
    void ubahProfil_nullBerartiTidakBerubah() {
        User u = User.restore(1L, "budi", "hashlama", "Budi", Role.USER, "/uploads/a.png");

        User sama = u.ubahProfil("Budi Baru", null, null);
        assertEquals("Budi Baru", sama.getNamaLengkap());
        assertEquals("hashlama", sama.getPasswordHash());
        assertEquals("/uploads/a.png", sama.getFotoPath());

        User beda = u.ubahProfil("Budi", "hashbaru", "/uploads/b.png");
        assertEquals("hashbaru", beda.getPasswordHash());
        assertEquals("/uploads/b.png", beda.getFotoPath());
        assertEquals(1L, beda.getId());
        assertEquals("budi", beda.getUsername());
    }

    @Test
    void periksaPassword_minimalDelapan() {
        User.periksaPassword("12345678");
        assertThrows(ValidationException.class, () -> User.periksaPassword("1234567"));
        assertThrows(ValidationException.class, () -> User.periksaPassword(null));
    }
}
