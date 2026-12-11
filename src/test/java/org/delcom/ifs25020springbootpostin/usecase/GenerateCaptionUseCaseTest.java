package org.delcom.ifs25020springbootpostin.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25020springbootpostin.adapter.ai.InMemoryCaptionAiService;
import org.delcom.ifs25020springbootpostin.adapter.repository.InMemoryCaptionRepository;
import org.delcom.ifs25020springbootpostin.adapter.repository.InMemoryCeritaRepository;
import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import org.delcom.ifs25020springbootpostin.domain.exception.AiCaptionException;
import org.delcom.ifs25020springbootpostin.domain.exception.ForbiddenException;
import org.delcom.ifs25020springbootpostin.domain.exception.ValidationException;
import org.delcom.ifs25020springbootpostin.domain.service.ICaptionAiService;
import org.delcom.ifs25020springbootpostin.support.FakeStorage;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GenerateCaptionUseCaseTest {

    private InMemoryCaptionRepository captions;
    private CeritaUseCase ceritaUseCase;
    private Long ceritaId;

    @BeforeEach
    void setUp() {
        InMemoryCeritaRepository ceritaRepo = new InMemoryCeritaRepository();
        captions = new InMemoryCaptionRepository();
        ceritaUseCase = new CeritaUseCase(ceritaRepo, captions, new FakeStorage());
        ceritaId = ceritaUseCase.create(1L, "Proyek", "Santai", "Indonesia",
                "Baru selesai proyek Spring Boot bareng tim.", null).getId();
    }

    private GenerateCaptionUseCase dengan(ICaptionAiService ai) {
        return new GenerateCaptionUseCase(ceritaUseCase, captions, ai);
    }

    @Test
    void aiTersedia_mengikutiPort() {
        assertTrue(dengan(new InMemoryCaptionAiService()).aiTersedia());
        assertFalse(dengan(new InMemoryCaptionAiService(false, null)).aiTersedia());
    }

    @Test
    void preview_tidakMenyimpan_lalu_simpan() {
        GenerateCaptionUseCase uc = dengan(new InMemoryCaptionAiService());

        List<Caption> hasil = uc.preview(1L, ceritaId, "  tekankan CI/CD ");

        assertEquals(3, hasil.size());
        assertTrue(hasil.get(0).getIsi().contains("tekankan CI/CD"));
        assertTrue(captions.findByCeritaId(ceritaId).isEmpty());

        List<Caption> tersimpan = uc.simpan(1L, ceritaId, hasil.subList(0, 2));
        assertEquals(2, tersimpan.size());
        assertEquals(2, captions.findByCeritaId(ceritaId).size());
    }

    @Test
    void preview_arahanNull_diterima() {
        assertEquals(3, dengan(new InMemoryCaptionAiService()).preview(1L, ceritaId, null).size());
    }

    @Test
    void preview_semuaSudahAda_gagal() {
        ICaptionAiService tetap = new ICaptionAiService() {
            @Override
            public boolean tersedia() {
                return true;
            }

            @Override
            public List<Caption> generate(Cerita c, List<Caption> ada, String arahan) {
                return List.of(Caption.create(c.getId(), "A", "Isi   SAMA", ""),
                        Caption.create(c.getId(), "B", "isi sama", ""));
            }
        };
        GenerateCaptionUseCase uc = dengan(tetap);
        List<Caption> pertama = uc.preview(1L, ceritaId, "");
        assertEquals(1, pertama.size()); // duplikat dalam satu hasil dibuang
        uc.simpan(1L, ceritaId, pertama);

        assertThrows(AiCaptionException.class, () -> uc.preview(1L, ceritaId, ""));
    }

    @Test
    void preview_aiGagal_dan_orangLain() {
        assertThrows(AiCaptionException.class,
                () -> dengan(new InMemoryCaptionAiService(true, "AI mati")).preview(1L, ceritaId, ""));
        assertThrows(ForbiddenException.class,
                () -> dengan(new InMemoryCaptionAiService()).preview(2L, ceritaId, ""));
    }

    @Test
    void simpan_validasi() {
        GenerateCaptionUseCase uc = dengan(new InMemoryCaptionAiService());
        Caption asing = Caption.create(999L, "A", "isi", "");

        assertThrows(ValidationException.class, () -> uc.simpan(1L, ceritaId, null));
        assertThrows(ValidationException.class, () -> uc.simpan(1L, ceritaId, List.of()));
        assertThrows(ValidationException.class, () -> uc.simpan(1L, ceritaId, List.of(asing)));
        assertThrows(ForbiddenException.class, () -> uc.simpan(2L, ceritaId, List.of(asing)));
    }
}
