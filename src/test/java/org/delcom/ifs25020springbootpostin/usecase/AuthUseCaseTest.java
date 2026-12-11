package org.delcom.ifs25020springbootpostin.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25020springbootpostin.adapter.repository.InMemoryUserRepository;
import org.delcom.ifs25020springbootpostin.domain.entity.Role;
import org.delcom.ifs25020springbootpostin.domain.entity.User;
import org.delcom.ifs25020springbootpostin.domain.exception.EntityNotFoundException;
import org.delcom.ifs25020springbootpostin.domain.exception.ValidationException;
import org.delcom.ifs25020springbootpostin.support.FakeHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuthUseCaseTest {

    private AuthUseCase auth;

    @BeforeEach
    void setUp() {
        auth = new AuthUseCase(new InMemoryUserRepository(), new FakeHasher());
    }

    @Test
    void register_membuatUserDenganHash() {
        User u = auth.register("Budi", "Budi Santoso", "rahasia123");

        assertNotNull(u.getId());
        assertEquals("budi", u.getUsername());
        assertEquals(Role.USER, u.getRole());
        assertEquals("hash:rahasia123", u.getPasswordHash());
    }

    @Test
    void register_passwordPendek_ditolak() {
        assertThrows(ValidationException.class, () -> auth.register("budi", "Budi", "pendek"));
    }

    @Test
    void register_usernameKembar_ditolak() {
        auth.register("budi", "Budi", "rahasia123");
        ValidationException e = assertThrows(ValidationException.class,
                () -> auth.register("BUDI", "Budi Lain", "rahasia123"));
        assertEquals("Username sudah dipakai", e.getMessage());
    }

    @Test
    void register_dataTidakValid_ditolak() {
        assertThrows(ValidationException.class, () -> auth.register("", "Budi", "rahasia123"));
        assertThrows(ValidationException.class, () -> auth.register("budi", "", "rahasia123"));
    }

    @Test
    void login_berhasil() {
        auth.register("budi", "Budi", "rahasia123");
        assertEquals("budi", auth.login(" Budi ", "rahasia123").getUsername());
    }

    @Test
    void login_salah_ditolak() {
        auth.register("budi", "Budi", "rahasia123");
        assertThrows(ValidationException.class, () -> auth.login("budi", "salahsalah"));
        assertThrows(ValidationException.class, () -> auth.login("tidakada", "rahasia123"));
    }

    @Test
    void login_kosong_ditolak() {
        assertThrows(ValidationException.class, () -> auth.login(null, "x"));
        assertThrows(ValidationException.class, () -> auth.login(" ", "x"));
        assertThrows(ValidationException.class, () -> auth.login("budi", null));
        assertThrows(ValidationException.class, () -> auth.login("budi", ""));
    }

    @Test
    void pastikanAdmin_hanyaMembuatSekali() {
        assertTrue(auth.pastikanAdmin("admin", "Administrator", "adminpass1"));
        assertFalse(auth.pastikanAdmin("ADMIN", "Administrator", "adminpass1"));
        assertTrue(auth.login("admin", "adminpass1").isAdmin());
    }

    @Test
    void pastikanAdmin_usernameNull_ditolak() {
        assertThrows(ValidationException.class, () -> auth.pastikanAdmin(null, "A", "adminpass1"));
    }

    @Test
    void getById_dan_tidakDitemukan() {
        User u = auth.register("budi", "Budi", "rahasia123");
        assertEquals("budi", auth.getById(u.getId()).getUsername());
        assertThrows(EntityNotFoundException.class, () -> auth.getById(99L));
    }

    @Test
    void ubahProfil_namaTanpaPasswordDanFoto() {
        User u = auth.register("budi", "Budi", "rahasia123");

        User hasil = auth.ubahProfil(u.getId(), "Budi Baru", "", null);

        assertEquals("Budi Baru", hasil.getNamaLengkap());
        assertEquals("hash:rahasia123", hasil.getPasswordHash());
        assertNull(hasil.getFotoPath());
    }

    @Test
    void ubahProfil_passwordDanFoto() {
        User u = auth.register("budi", "Budi", "rahasia123");

        User hasil = auth.ubahProfil(u.getId(), "Budi", "passwordbaru", "/uploads/f.png");

        assertEquals("hash:passwordbaru", hasil.getPasswordHash());
        assertEquals("/uploads/f.png", hasil.getFotoPath());
        assertDoesNotThrow(() -> auth.login("budi", "passwordbaru"));
    }

    @Test
    void ubahProfil_passwordBaruPendek_ditolak() {
        User u = auth.register("budi", "Budi", "rahasia123");
        assertThrows(ValidationException.class, () -> auth.ubahProfil(u.getId(), "Budi", "pendek", null));
        assertNull(auth.ubahProfil(u.getId(), "Budi", null, null).getFotoPath());
    }

    @Test
    void daftarPengguna() {
        auth.register("budi", "Budi", "rahasia123");
        auth.register("sari", "Sari", "rahasia123");
        assertEquals(2, auth.daftarPengguna().size());
    }
}
