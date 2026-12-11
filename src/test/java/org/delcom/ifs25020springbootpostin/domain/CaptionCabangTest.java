package org.delcom.ifs25020springbootpostin.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.entity.CatatanKualitas;
import org.delcom.ifs25020springbootpostin.domain.exception.ValidationException;
import java.util.List;
import org.junit.jupiter.api.Test;

class CaptionCabangTest {

    private static boolean baik(Caption c, String label) {
        return c.periksa().stream().filter(n -> n.label().equals(label)).findFirst().orElseThrow().baik();
    }

    @Test
    void restore_tanpaId_ditolak() {
        assertThrows(ValidationException.class, () -> Caption.restore(null, 1L, "A", "isi", "", false));
    }

    @Test
    void create_labelNullDanLabelPanjang_dan_isiNull() {
        assertEquals("Versi", Caption.create(1L, null, "isi", "").getLabel());
        String panjang = Caption.create(1L, "L".repeat(50), "isi", "").getLabel();
        assertEquals(40, panjang.length());
        assertTrue(panjang.endsWith("…"));
        assertThrows(ValidationException.class, () -> Caption.create(1L, "A", null, ""));
    }

    @Test
    void hashtag_tandaBacaSajaDanDuplikatDibuang() {
        assertEquals("#a", Caption.create(1L, "A", "isi", "!!! #a #A").getHashtag());
        assertEquals("", Caption.create(1L, "A", "isi", "   ").getHashtag());
    }

    @Test
    void hook_melewatiBarisKosong() {
        assertEquals("Satu", Caption.create(1L, "A", "\n \nSatu\nDua", "").getHook());
    }

    @Test
    void terpotong_tanpaSpasiDipotongDiBatas() {
        Caption c = Caption.create(1L, "A", "x".repeat(300), "");
        assertTrue(c.isTerpotong());
        assertEquals(Caption.BATAS_LIHAT_SELENGKAPNYA, c.bagianTerlihat().length());
        assertEquals(90, c.bagianTersembunyi().length());
    }

    @Test
    void panjang_terlaluSingkatBaikDanTerlaluPanjang() {
        assertFalse(baik(Caption.create(1L, "A", "singkat", ""), "Panjang"));
        assertFalse(baik(Caption.create(1L, "A", ("kata ").repeat(300), ""), "Panjang"));
        assertTrue(baik(Caption.create(1L, "A", ("kata ").repeat(60), ""), "Panjang"));
    }

    @Test
    void hashtag_kurangDariTigaDitandai() {
        assertFalse(baik(Caption.create(1L, "A", "isi", "#a #b"), "Hashtag"));
        assertTrue(baik(Caption.create(1L, "A", "isi", "#a #b #c"), "Hashtag"));
    }

    @Test
    void emoji_berbagaiJenisKarakter() {
        // huruf biasa, huruf Jepang (di atas rentang simbol), simbol 0x2600, dan emoji penuh
        assertTrue(baik(Caption.create(1L, "A", "a あ ☀ 😀", ""), "Emoji"));
        assertFalse(baik(Caption.create(1L, "A", "😀😀😀", ""), "Emoji"));
    }

    @Test
    void skor_dalamRentang() {
        int skor = Caption.create(1L, "A", "singkat", "").skor();
        assertTrue(skor >= 0 && skor <= 100);
        List<CatatanKualitas> catatan = Caption.create(1L, "A", "singkat", "").periksa();
        assertEquals(6, catatan.size());
    }
}
