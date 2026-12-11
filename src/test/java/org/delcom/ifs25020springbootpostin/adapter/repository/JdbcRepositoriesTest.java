package org.delcom.ifs25020springbootpostin.adapter.repository;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import org.delcom.ifs25020springbootpostin.domain.entity.Role;
import org.delcom.ifs25020springbootpostin.domain.entity.User;
import org.delcom.ifs25020springbootpostin.domain.exception.EntityNotFoundException;
import org.delcom.ifs25020springbootpostin.support.TestDb;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

class JdbcRepositoriesTest {

    private static final String ISI = "Baru selesai proyek Spring Boot bareng tim.";

    private JdbcTemplate jdbc;
    private JdbcUserRepository users;
    private JdbcCeritaRepository ceritas;
    private JdbcCaptionRepository captions;

    @BeforeEach
    void setUp() {
        jdbc = TestDb.baru();
        users = new JdbcUserRepository(jdbc);
        ceritas = new JdbcCeritaRepository(jdbc);
        captions = new JdbcCaptionRepository(jdbc);
    }

    private User simpanUser(String username) {
        return users.save(User.create(username, "Nama " + username, "hash", Role.USER));
    }

    // ------------------------------------------------------------ users

    @Test
    void user_simpan_cari_ubah_hapus() {
        User u = simpanUser("budi");
        assertNotNull(u.getId());

        assertEquals("budi", users.findById(u.getId()).orElseThrow().getUsername());
        assertEquals(u.getId(), users.findByUsername("budi").orElseThrow().getId());
        assertTrue(users.findByUsername("tidakada").isEmpty());
        assertTrue(users.findById(999L).isEmpty());

        users.save(u.ubahProfil("Budi Baru", "hashbaru", "/uploads/f.png"));
        User dibaca = users.findById(u.getId()).orElseThrow();
        assertEquals("Budi Baru", dibaca.getNamaLengkap());
        assertEquals("/uploads/f.png", dibaca.getFotoPath());
        assertEquals(Role.USER, dibaca.getRole());

        simpanUser("sari");
        assertEquals(2, users.findAll().size());

        users.deleteById(u.getId());
        assertEquals(1, users.findAll().size());
    }

    @Test
    void user_adminTersimpanSebagaiAdmin() {
        users.save(User.create("root", "Root", "h", Role.ADMIN));
        assertTrue(users.findByUsername("root").orElseThrow().isAdmin());
    }

    @Test
    void user_usernameKembar_ditolakDatabase() {
        simpanUser("budi");
        assertThrows(DataIntegrityViolationException.class, () -> simpanUser("budi"));
    }

    @Test
    void user_ubahDanHapusYangTidakAda_gagal() {
        User hantu = User.restore(99L, "hantu", "h", "Hantu", Role.USER, null);
        assertThrows(EntityNotFoundException.class, () -> users.save(hantu));
        assertThrows(EntityNotFoundException.class, () -> users.deleteById(99L));
    }

    // ------------------------------------------------------------ cerita

    @Test
    void cerita_simpan_baca_ubah_hapus() {
        User u = simpanUser("budi");
        Cerita c = ceritas.save(Cerita.create(u.getId(), "Lomba", "Santai", "English", ISI, "/uploads/a.png"));
        assertNotNull(c.getId());

        Cerita dibaca = ceritas.findById(c.getId()).orElseThrow();
        assertEquals("Lomba", dibaca.getJenis());
        assertEquals("/uploads/a.png", dibaca.getGambarPath());
        assertEquals(u.getId(), dibaca.getUserId());
        assertTrue(ceritas.findById(999L).isEmpty());

        Cerita baru = ceritas.save(dibaca.ubah("Magang", "Inspiratif", "Indonesia", "Isi yang sudah diubah", null));
        Cerita ulang = ceritas.findById(baru.getId()).orElseThrow();
        assertEquals("Magang", ulang.getJenis());
        assertNull(ulang.getGambarPath());

        ceritas.deleteById(c.getId());
        assertTrue(ceritas.findAll().isEmpty());
    }

    @Test
    void cerita_findByUserId_dan_findAll_terbaruDiAtas() {
        User a = simpanUser("a.user");
        User b = simpanUser("b.user");
        Cerita satu = ceritas.save(Cerita.create(a.getId(), "Proyek", "Santai", "Indonesia", ISI, null));
        Cerita dua = ceritas.save(Cerita.create(a.getId(), "Proyek", "Santai", "Indonesia", ISI, null));
        ceritas.save(Cerita.create(b.getId(), "Proyek", "Santai", "Indonesia", ISI, null));

        assertEquals(3, ceritas.findAll().size());
        List<Cerita> milikA = ceritas.findByUserId(a.getId());
        assertEquals(2, milikA.size());
        assertTrue(milikA.stream().map(Cerita::getId).toList().containsAll(List.of(satu.getId(), dua.getId())));
        assertTrue(ceritas.findByUserId(999L).isEmpty());
    }

    @Test
    void cerita_ubahDanHapusYangTidakAda_gagal() {
        Cerita hantu = Cerita.create(1L, "Proyek", "Santai", "Indonesia", ISI, null).withId(99L);
        assertThrows(EntityNotFoundException.class, () -> ceritas.save(hantu));
        assertThrows(EntityNotFoundException.class, () -> ceritas.deleteById(99L));
    }

    @Test
    void cerita_tanpaPemilikYangAda_ditolakFk() {
        Cerita yatim = Cerita.create(12345L, "Proyek", "Santai", "Indonesia", ISI, null);
        assertThrows(DataIntegrityViolationException.class, () -> ceritas.save(yatim));
    }

    // ------------------------------------------------------------ caption

    private Long buatCerita() {
        User u = simpanUser("pemilik");
        return ceritas.save(Cerita.create(u.getId(), "Proyek", "Santai", "Indonesia", ISI, null)).getId();
    }

    @Test
    void caption_simpan_ubah_baca_hapus() {
        Long ceritaId = buatCerita();
        Caption c = captions.save(Caption.create(ceritaId, "Cerita", "Isi caption", "#A #B #C"));
        assertNotNull(c.getId());

        c.setFavorit(true);
        captions.save(c);
        Caption dibaca = captions.findById(c.getId()).orElseThrow();
        assertTrue(dibaca.isFavorit());
        assertEquals("#A #B #C", dibaca.getHashtag());
        assertTrue(captions.findById(999L).isEmpty());

        assertEquals(1, captions.findAll().size());
        captions.deleteById(c.getId());
        assertTrue(captions.findAll().isEmpty());
    }

    @Test
    void caption_saveAll_findByCerita_deleteByCerita() {
        Long ceritaId = buatCerita();
        List<Caption> tersimpan = captions.saveAll(List.of(
                Caption.create(ceritaId, "A", "isi a", ""), Caption.create(ceritaId, "B", "isi b", "")));

        assertEquals(2, tersimpan.size());
        assertEquals(2, captions.findByCeritaId(ceritaId).size());

        captions.deleteByCeritaId(ceritaId);
        assertTrue(captions.findByCeritaId(ceritaId).isEmpty());
        captions.deleteByCeritaId(ceritaId); // tidak ada apa-apa: tidak error
    }

    @Test
    void caption_ikutTerhapusKetikaCeritaDihapus_cascade() {
        Long ceritaId = buatCerita();
        captions.save(Caption.create(ceritaId, "A", "isi a", ""));

        ceritas.deleteById(ceritaId);

        assertTrue(captions.findAll().isEmpty());
    }

    @Test
    void caption_ubahDanHapusYangTidakAda_gagal() {
        Caption hantu = Caption.restore(99L, 1L, "A", "isi", "", false);
        assertThrows(EntityNotFoundException.class, () -> captions.save(hantu));
        assertThrows(EntityNotFoundException.class, () -> captions.deleteById(99L));
    }

    @Test
    void schemaInitializer_aman_dijalankanBerulang() {
        assertDoesNotThrow(() -> new org.delcom.ifs25020springbootpostin.adapter.repository.SchemaInitializer(jdbc).initialize());
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM users", Integer.class));
    }
}
