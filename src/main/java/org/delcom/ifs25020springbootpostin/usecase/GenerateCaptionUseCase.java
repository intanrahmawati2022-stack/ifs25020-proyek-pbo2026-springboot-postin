package org.delcom.ifs25020springbootpostin.usecase;

import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import org.delcom.ifs25020springbootpostin.domain.exception.AiCaptionException;
import org.delcom.ifs25020springbootpostin.domain.exception.ValidationException;
import org.delcom.ifs25020springbootpostin.domain.repository.ICaptionRepository;
import org.delcom.ifs25020springbootpostin.domain.service.ICaptionAiService;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Alur AI dua langkah: preview() meminta caption ke AI tanpa menyimpan,
 * lalu simpan() menyimpan caption yang disetujui pengguna.
 */
public class GenerateCaptionUseCase {

    private final CeritaUseCase ceritaUseCase;
    private final ICaptionRepository captionRepo;
    private final ICaptionAiService ai;

    public GenerateCaptionUseCase(CeritaUseCase ceritaUseCase, ICaptionRepository captionRepo,
                                  ICaptionAiService ai) {
        this.ceritaUseCase = ceritaUseCase;
        this.captionRepo = captionRepo;
        this.ai = ai;
    }

    public boolean aiTersedia() {
        return ai.tersedia();
    }

    /** Meminta caption ke AI. Hasilnya belum tersimpan dan tidak memuat caption yang sudah ada. */
    public List<Caption> preview(Long userId, Long ceritaId, String arahan) {
        Cerita cerita = ceritaUseCase.getMilik(userId, ceritaId);
        List<Caption> sudahAda = captionRepo.findByCeritaId(ceritaId);
        List<Caption> hasil = ai.generate(cerita, sudahAda, arahan == null ? "" : arahan.trim());

        Set<String> kunci = new HashSet<>();
        for (Caption c : sudahAda) {
            kunci.add(normalisasi(c.getIsi()));
        }
        List<Caption> baru = new ArrayList<>();
        for (Caption c : hasil) {
            if (kunci.add(normalisasi(c.getIsi()))) {
                baru.add(c);
            }
        }
        if (baru.isEmpty()) {
            throw new AiCaptionException("AI hanya menghasilkan caption yang sudah ada, coba lagi");
        }
        return baru;
    }

    /** Menyimpan caption hasil preview yang disetujui pengguna. */
    public List<Caption> simpan(Long userId, Long ceritaId, List<Caption> terpilih) {
        ceritaUseCase.getMilik(userId, ceritaId);
        if (terpilih == null || terpilih.isEmpty()) {
            throw new ValidationException("Pilih minimal satu caption untuk disimpan");
        }
        for (Caption c : terpilih) {
            if (!ceritaId.equals(c.getCeritaId())) {
                throw new ValidationException("Caption tidak cocok dengan ceritanya");
            }
        }
        return captionRepo.saveAll(terpilih);
    }

    private static String normalisasi(String isi) {
        return isi.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
    }
}
