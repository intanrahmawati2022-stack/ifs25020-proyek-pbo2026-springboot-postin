package org.delcom.ifs25020springbootpostin.adapter.ai;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import org.delcom.ifs25020springbootpostin.domain.exception.AiCaptionException;
import java.util.List;
import org.junit.jupiter.api.Test;

class InMemoryCaptionAiServiceTest {

    private static final Cerita CERITA = Cerita.create(1L, "Magang", "Santai", "Indonesia",
            "Sedang mencari magang backend", null).withId(4L);

    @Test
    void generate_tigaVersi_denganArahan() {
        InMemoryCaptionAiService ai = new InMemoryCaptionAiService();
        Caption lama = Caption.create(4L, "A", "isi", "");

        List<Caption> hasil = ai.generate(CERITA, List.of(lama), " singkat ");

        assertTrue(ai.tersedia());
        assertEquals(3, hasil.size());
        assertTrue(hasil.get(0).getIsi().startsWith("Versi 2 (singkat):"));
        assertEquals(4L, hasil.get(0).getCeritaId());
    }

    @Test
    void generate_tanpaArahanDanTanpaCaptionLama() {
        InMemoryCaptionAiService ai = new InMemoryCaptionAiService();
        assertTrue(ai.generate(CERITA, null, null).get(0).getIsi().startsWith("Versi 1:"));
        assertTrue(ai.generate(CERITA, List.of(), " ").get(0).getIsi().startsWith("Versi 1:"));
    }

    @Test
    void tidakAktifDanGagal() {
        InMemoryCaptionAiService ai = new InMemoryCaptionAiService(false, "rusak");
        assertFalse(ai.tersedia());
        assertThrows(AiCaptionException.class, () -> ai.generate(CERITA, List.of(), ""));
    }
}
