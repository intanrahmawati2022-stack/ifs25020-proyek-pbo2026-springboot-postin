package org.delcom.ifs25020springbootpostin.adapter.presenter;

import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.entity.CatatanKualitas;
import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import org.delcom.ifs25020springbootpostin.domain.entity.JenisPostingan;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;

/** Mengubah data domain menjadi teks siap tampil. View hanya menempelkan hasilnya. */
public class CeritaPresenter {

    private static final Map<String, String> IKON = Map.of(
            JenisPostingan.PROYEK, "🛠️",
            JenisPostingan.SERTIFIKAT, "📜",
            JenisPostingan.LOMBA, "🏆",
            JenisPostingan.MAGANG, "💼",
            JenisPostingan.SEMINAR, "🎤",
            JenisPostingan.REFLEKSI, "💭");

    private static final DateTimeFormatter TANGGAL =
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("id-ID"));

    public String ikon(String jenis) {
        return IKON.getOrDefault(jenis, "📝");
    }

    public String tanggal(LocalDateTime waktu) {
        return waktu.format(TANGGAL);
    }

    /** Judul satu baris di daftar: ikon + ringkasan cerita. */
    public String judul(Cerita cerita) {
        return ikon(cerita.getJenis()) + " " + cerita.getRingkas();
    }

    public String meta(Cerita cerita, int jumlahCaption) {
        return cerita.getJenis() + " • " + cerita.getNada() + " • " + jumlahCaption
                + " caption • " + tanggal(cerita.getDibuat());
    }

    /** Teks yang disalin ke clipboard: isi caption lalu hashtag-nya. */
    public String teksSalin(Caption caption) {
        return caption.getIsi()
                + (caption.getHashtag().isBlank() ? "" : "\n\n" + caption.getHashtag());
    }

    /** Kelas CSS untuk lencana skor. */
    public String kelasSkor(int skor) {
        if (skor >= 80) {
            return "ck-skor-baik";
        }
        return skor >= 50 ? "ck-skor-sedang" : "ck-skor-rendah";
    }

    public String barisCatatan(CatatanKualitas catatan) {
        return catatan.baik()
                ? "✓ " + catatan.label()
                : "! " + catatan.label() + ": " + catatan.teks();
    }
}
