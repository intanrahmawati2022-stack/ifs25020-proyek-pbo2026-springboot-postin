package org.delcom.ifs25020springbootpostin.adapter.ai;

import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import org.delcom.ifs25020springbootpostin.domain.exception.AiCaptionException;
import org.delcom.ifs25020springbootpostin.domain.service.ICaptionAiService;
import java.util.ArrayList;
import java.util.List;

/**
 * AI palsu untuk tes dan demo tanpa jaringan: tidak memanggil API nyata.
 * Isinya dirangkai dari cerita, jadi bisa diprediksi.
 */
public class InMemoryCaptionAiService implements ICaptionAiService {

    private final boolean aktif;
    private final String galat;

    /** AI palsu yang selalu berhasil. */
    public InMemoryCaptionAiService() {
        this(true, null);
    }

    /**
     * @param aktif nilai yang dikembalikan tersedia()
     * @param galat kalau tidak null, generate() selalu gagal dengan pesan ini
     */
    public InMemoryCaptionAiService(boolean aktif, String galat) {
        this.aktif = aktif;
        this.galat = galat;
    }

    @Override
    public boolean tersedia() {
        return aktif;
    }

    @Override
    public List<Caption> generate(Cerita cerita, List<Caption> yangSudahAda, String arahan)
            throws AiCaptionException {
        if (galat != null) {
            throw new AiCaptionException(galat);
        }
        String tambahan = arahan == null || arahan.isBlank() ? "" : " (" + arahan.trim() + ")";
        int mulai = yangSudahAda == null ? 0 : yangSudahAda.size();
        List<Caption> hasil = new ArrayList<>();
        String[] label = {"Cerita", "Pelajaran", "Singkat"};
        for (int i = 0; i < label.length; i++) {
            hasil.add(Caption.create(cerita.getId(), label[i],
                    "Versi " + (mulai + i + 1) + tambahan + ": " + cerita.getIsi()
                            + "\n\nPernah mengalami hal serupa?",
                    "#MahasiswaIT #Belajar #" + cerita.getJenis()));
        }
        return hasil;
    }
}
