package org.delcom.ifs25020springbootpostin.adapter.repository;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import org.delcom.ifs25020springbootpostin.domain.entity.Role;
import org.delcom.ifs25020springbootpostin.domain.entity.User;
import org.delcom.ifs25020springbootpostin.domain.exception.EntityNotFoundException;
import java.util.List;
import org.junit.jupiter.api.Test;

class InMemoryRepositoriesTest {

    private static final String ISI = "Baru selesai proyek Spring Boot bareng tim.";

    @Test
    void user() {
        InMemoryUserRepository repo = new InMemoryUserRepository();
        User u = repo.save(User.create("budi", "Budi", "h", Role.USER));

        assertEquals(u.getId(), repo.findByUsername("budi").orElseThrow().getId());
        assertTrue(repo.findByUsername("lain").isEmpty());
        assertTrue(repo.findById(u.getId()).isPresent());
        repo.save(u.ubahProfil("Budi Baru", null, null));
        assertEquals("Budi Baru", repo.findAll().get(0).getNamaLengkap());
        assertThrows(EntityNotFoundException.class,
                () -> repo.save(User.restore(9L, "x.y", "h", "X", Role.USER, null)));
        repo.deleteById(u.getId());
        assertThrows(EntityNotFoundException.class, () -> repo.deleteById(u.getId()));
    }

    @Test
    void cerita() {
        InMemoryCeritaRepository repo = new InMemoryCeritaRepository();
        Cerita a = repo.save(Cerita.create(1L, "Proyek", "Santai", "Indonesia", ISI, null));
        Cerita b = repo.save(Cerita.create(1L, "Proyek", "Santai", "Indonesia", ISI, null));
        Cerita c = repo.save(Cerita.create(2L, "Proyek", "Santai", "Indonesia", ISI, null));

        assertEquals(c.getId(), repo.findAll().get(0).getId());
        assertEquals(b.getId(), repo.findByUserId(1L).get(0).getId());
        assertEquals(2, repo.findByUserId(1L).size());
        repo.save(a.ubah("Lomba", "Santai", "Indonesia", ISI, null));
        assertEquals("Lomba", repo.findById(a.getId()).orElseThrow().getJenis());
        assertThrows(EntityNotFoundException.class,
                () -> repo.save(Cerita.create(1L, "Proyek", "Santai", "Indonesia", ISI, null).withId(99L)));
        repo.deleteById(a.getId());
        assertThrows(EntityNotFoundException.class, () -> repo.deleteById(a.getId()));
    }

    @Test
    void caption() {
        InMemoryCaptionRepository repo = new InMemoryCaptionRepository();
        List<Caption> dua = repo.saveAll(List.of(
                Caption.create(1L, "A", "isi a", ""), Caption.create(2L, "B", "isi b", "")));

        assertEquals(2, repo.findAll().size());
        assertEquals(1, repo.findByCeritaId(1L).size());
        Caption c = repo.findById(dua.get(0).getId()).orElseThrow();
        c.setFavorit(true);
        repo.save(c);
        assertTrue(repo.findById(c.getId()).orElseThrow().isFavorit());
        assertTrue(repo.findById(99L).isEmpty());
        assertThrows(EntityNotFoundException.class,
                () -> repo.save(Caption.restore(99L, 1L, "A", "isi", "", false)));

        repo.deleteByCeritaId(2L);
        assertEquals(1, repo.findAll().size());
        repo.deleteById(c.getId());
        assertThrows(EntityNotFoundException.class, () -> repo.deleteById(c.getId()));
    }
}
