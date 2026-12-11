package org.delcom.ifs25020springbootpostin.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25020springbootpostin.adapter.repository.InMemoryCaptionRepository;
import org.delcom.ifs25020springbootpostin.adapter.repository.InMemoryCeritaRepository;
import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import org.delcom.ifs25020springbootpostin.domain.entity.UrutCerita;
import org.delcom.ifs25020springbootpostin.domain.exception.EntityNotFoundException;
import org.delcom.ifs25020springbootpostin.domain.exception.ForbiddenException;
import org.delcom.ifs25020springbootpostin.domain.exception.ValidationException;
import org.delcom.ifs25020springbootpostin.support.FakeStorage;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CeritaUseCaseTest {

    private static final String ISI = "Baru selesai proyek Spring Boot bareng tim.";

    private InMemoryCaptionRepository captions;
    private FakeStorage storage;
    private CeritaUseCase useCase;

    @BeforeEach
    void setUp() {
        captions = new InMemoryCaptionRepository();
        storage = new FakeStorage();
        useCase = new CeritaUseCase(new InMemoryCeritaRepository(), captions, storage);
    }

    @Test
    void create_dan_getMilik() {
        Cerita c = useCase.create(1L, "Proyek", "Santai", "Indonesia", ISI, null);

        assertNotNull(c.getId());
        assertEquals(ISI, useCase.getMilik(1L, c.getId()).getIsi());
    }

    @Test
    void create_tidakValid_ditolak() {
        assertThrows(ValidationException.class, () -> useCase.create(1L, "Proyek", "Santai", "Indonesia", "x", null));
    }

    @Test
    void getMilik_orangLain_atauTidakAda() {
        Cerita c = useCase.create(1L, "Proyek", "Santai", "Indonesia", ISI, null);

        assertThrows(ForbiddenException.class, () -> useCase.getMilik(2L, c.getId()));
        assertThrows(EntityNotFoundException.class, () -> useCase.getMilik(1L, 99L));
    }

    @Test
    void update_mengubahIsi_gambarSamaTidakDihapus() {
        Cerita c = useCase.create(1L, "Proyek", "Santai", "Indonesia", ISI, "/uploads/a.png");

        Cerita baru = useCase.update(1L, c.getId(), "Lomba", "Santai", "Indonesia", "Isi baru yang panjang", "/uploads/a.png");

        assertEquals("Lomba", baru.getJenis());
        assertTrue(storage.dihapus.isEmpty());
    }

    @Test
    void update_gambarDiganti_gambarLamaDihapus() {
        Cerita c = useCase.create(1L, "Proyek", "Santai", "Indonesia", ISI, "/uploads/a.png");
        useCase.update(1L, c.getId(), "Proyek", "Santai", "Indonesia", ISI, "/uploads/b.png");
        assertEquals(List.of("/uploads/a.png"), storage.dihapus);
    }

    @Test
    void update_gambarDilepas_gambarLamaDihapus() {
        Cerita c = useCase.create(1L, "Proyek", "Santai", "Indonesia", ISI, "/uploads/a.png");
        useCase.update(1L, c.getId(), "Proyek", "Santai", "Indonesia", ISI, null);
        assertEquals(List.of("/uploads/a.png"), storage.dihapus);
    }

    @Test
    void update_tanpaGambarLama_tidakAdaYangDihapus() {
        Cerita c = useCase.create(1L, "Proyek", "Santai", "Indonesia", ISI, null);
        useCase.update(1L, c.getId(), "Proyek", "Santai", "Indonesia", ISI, "/uploads/b.png");
        assertTrue(storage.dihapus.isEmpty());
    }

    @Test
    void update_orangLain_ditolak() {
        Cerita c = useCase.create(1L, "Proyek", "Santai", "Indonesia", ISI, null);
        assertThrows(ForbiddenException.class,
                () -> useCase.update(2L, c.getId(), "Proyek", "Santai", "Indonesia", ISI, null));
    }

    @Test
    void delete_menghapusCaptionDanGambar() {
        Cerita c = useCase.create(1L, "Proyek", "Santai", "Indonesia", ISI, "/uploads/a.png");
        captions.save(Caption.create(c.getId(), "A", "isi", ""));

        useCase.delete(1L, c.getId());

        assertTrue(captions.findByCeritaId(c.getId()).isEmpty());
        assertEquals(List.of("/uploads/a.png"), storage.dihapus);
        assertThrows(EntityNotFoundException.class, () -> useCase.getMilik(1L, c.getId()));
    }

    @Test
    void delete_tanpaGambar_dan_orangLain() {
        Cerita c = useCase.create(1L, "Proyek", "Santai", "Indonesia", ISI, null);
        assertThrows(ForbiddenException.class, () -> useCase.delete(2L, c.getId()));
        useCase.delete(1L, c.getId());
        assertTrue(storage.dihapus.isEmpty());
    }

    @Test
    void search_cariFilterDanUrut() throws InterruptedException {
        Cerita a = useCase.create(1L, "Proyek", "Santai", "Indonesia", "Belajar Spring Boot hari ini", null);
        Thread.sleep(5);
        Cerita b = useCase.create(1L, "Lomba", "Santai", "Indonesia", "Ikut lomba coding kampus", null);
        useCase.create(2L, "Proyek", "Santai", "Indonesia", "Cerita milik orang lain ya", null);

        assertEquals(List.of(b.getId(), a.getId()),
                useCase.listByUser(1L).stream().map(Cerita::getId).toList());
        assertEquals(List.of(a.getId(), b.getId()),
                useCase.search(1L, null, null, UrutCerita.TERLAMA).stream().map(Cerita::getId).toList());
        assertEquals(1, useCase.search(1L, "  SPRING ", "Semua", UrutCerita.TERBARU).size());
        assertEquals(1, useCase.search(1L, "", "lomba", null).size());
        assertEquals(2, useCase.search(1L, "", " ", null).size());
        assertEquals(2, useCase.search(1L, "", "semua", null).size());
        assertTrue(useCase.search(1L, "tidak ada", "Semua", null).isEmpty());
    }
}
