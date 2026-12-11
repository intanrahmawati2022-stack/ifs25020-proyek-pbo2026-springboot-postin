package org.delcom.ifs25020springbootpostin.adapter.presenter;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.entity.CatatanKualitas;
import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class CeritaPresenterTest {

    private final CeritaPresenter p = new CeritaPresenter();
    private final Cerita cerita = Cerita.restore(1L, 1L, "Lomba", "Santai", "Indonesia",
            "Ikut lomba coding kampus", null, LocalDateTime.of(2026, 3, 5, 10, 0), LocalDateTime.now());

    @Test
    void ikonDanJudulDanMeta() {
        assertEquals("🏆", p.ikon("Lomba"));
        assertEquals("📝", p.ikon("tidak dikenal"));
        assertEquals("🏆 Ikut lomba coding kampus", p.judul(cerita));
        assertEquals("Lomba • Santai • 3 caption • " + p.tanggal(cerita.getDibuat()), p.meta(cerita, 3));
    }

    @Test
    void teksSalin_denganDanTanpaHashtag() {
        assertEquals("isi\n\n#A", p.teksSalin(Caption.create(1L, "L", "isi", "#A")));
        assertEquals("isi", p.teksSalin(Caption.create(1L, "L", "isi", "")));
    }

    @Test
    void kelasSkor() {
        assertEquals("ck-skor-baik", p.kelasSkor(80));
        assertEquals("ck-skor-sedang", p.kelasSkor(50));
        assertEquals("ck-skor-rendah", p.kelasSkor(49));
    }

    @Test
    void barisCatatan() {
        assertEquals("✓ Hook", p.barisCatatan(new CatatanKualitas("Hook", true, "ok")));
        assertEquals("! Hook: terlalu panjang", p.barisCatatan(new CatatanKualitas("Hook", false, "terlalu panjang")));
    }
}
