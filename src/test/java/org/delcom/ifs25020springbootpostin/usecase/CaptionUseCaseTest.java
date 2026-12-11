package org.delcom.ifs25020springbootpostin.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25020springbootpostin.adapter.repository.InMemoryCaptionRepository;
import org.delcom.ifs25020springbootpostin.adapter.repository.InMemoryCeritaRepository;
import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import org.delcom.ifs25020springbootpostin.domain.exception.EntityNotFoundException;
import org.delcom.ifs25020springbootpostin.domain.exception.ForbiddenException;
import org.delcom.ifs25020springbootpostin.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CaptionUseCaseTest {

    private CaptionUseCase useCase;
    private Long ceritaId;

    @BeforeEach
    void setUp() {
        InMemoryCeritaRepository ceritaRepo = new InMemoryCeritaRepository();
        useCase = new CaptionUseCase(new InMemoryCaptionRepository(), ceritaRepo);
        ceritaId = ceritaRepo.save(Cerita.create(1L, "Proyek", "Santai", "Indonesia",
                "Baru selesai proyek Spring Boot bareng tim.", null)).getId();
    }

    @Test
    void tambah_dan_list() {
        Caption c = useCase.tambah(1L, ceritaId, "Cerita", "Isi caption", "#A #B #C");

        assertNotNull(c.getId());
        assertEquals(1, useCase.listByCerita(ceritaId).size());
    }

    @Test
    void tambah_orangLain_ceritaTakAda_isiKosong() {
        assertThrows(ForbiddenException.class, () -> useCase.tambah(2L, ceritaId, "A", "isi", ""));
        assertThrows(EntityNotFoundException.class, () -> useCase.tambah(1L, 99L, "A", "isi", ""));
        assertThrows(ValidationException.class, () -> useCase.tambah(1L, ceritaId, "A", " ", ""));
        assertThrows(EntityNotFoundException.class, () -> useCase.listByCerita(99L));
    }

    @Test
    void ubah_dan_favorit_dan_hapus() {
        Caption c = useCase.tambah(1L, ceritaId, "Cerita", "Isi caption", "");

        Caption diubah = useCase.ubah(1L, c.getId(), "Baru", "Isi baru", "#X");
        assertEquals("Baru", diubah.getLabel());

        assertTrue(useCase.setFavorit(1L, c.getId(), true).isFavorit());
        assertTrue(useCase.listByCerita(ceritaId).get(0).isFavorit());
        assertFalse(useCase.setFavorit(1L, c.getId(), false).isFavorit());

        useCase.delete(1L, c.getId());
        assertTrue(useCase.listByCerita(ceritaId).isEmpty());
    }

    @Test
    void ubahFavoritHapus_orangLain_atauTidakAda() {
        Caption c = useCase.tambah(1L, ceritaId, "Cerita", "Isi caption", "");

        assertThrows(ForbiddenException.class, () -> useCase.ubah(2L, c.getId(), "A", "isi", ""));
        assertThrows(ForbiddenException.class, () -> useCase.setFavorit(2L, c.getId(), true));
        assertThrows(ForbiddenException.class, () -> useCase.delete(2L, c.getId()));
        assertThrows(EntityNotFoundException.class, () -> useCase.delete(1L, 99L));
    }
}
