package org.delcom.ifs25020springbootpostin.usecase;

import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import org.delcom.ifs25020springbootpostin.domain.entity.UrutCerita;
import org.delcom.ifs25020springbootpostin.domain.exception.EntityNotFoundException;
import org.delcom.ifs25020springbootpostin.domain.exception.ForbiddenException;
import org.delcom.ifs25020springbootpostin.domain.repository.ICaptionRepository;
import org.delcom.ifs25020springbootpostin.domain.repository.ICeritaRepository;
import org.delcom.ifs25020springbootpostin.domain.service.IFileStorage;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** CRUD cerita beserta pencarian, filter jenis, dan pengurutan. Setiap cerita milik satu pengguna. */
public class CeritaUseCase {

    private final ICeritaRepository ceritaRepo;
    private final ICaptionRepository captionRepo;
    private final IFileStorage storage;

    public CeritaUseCase(ICeritaRepository ceritaRepo, ICaptionRepository captionRepo,
                         IFileStorage storage) {
        this.ceritaRepo = ceritaRepo;
        this.captionRepo = captionRepo;
        this.storage = storage;
    }

    /** Data dicek dulu oleh Cerita.create sebelum menyentuh database. */
    public Cerita create(Long userId, String jenis, String nada, String bahasa, String isi,
                         String gambarPath) {
        return ceritaRepo.save(Cerita.create(userId, jenis, nada, bahasa, isi, gambarPath));
    }

    /**
     * Mengubah cerita milik userId. gambarPath adalah alamat gambar yang diinginkan sesudah
     * perubahan (null berarti tanpa gambar). Gambar lama dihapus kalau diganti atau dilepas.
     */
    public Cerita update(Long userId, Long id, String jenis, String nada, String bahasa,
                         String isi, String gambarPath) {
        Cerita lama = getMilik(userId, id);
        Cerita baru = ceritaRepo.save(lama.ubah(jenis, nada, bahasa, isi, gambarPath));
        if (lama.getGambarPath() != null && !lama.getGambarPath().equals(baru.getGambarPath())) {
            storage.delete(lama.getGambarPath());
        }
        return baru;
    }

    /** Cerita milik userId. Kalau milik orang lain: ForbiddenException. */
    public Cerita getMilik(Long userId, Long id) {
        Cerita cerita = ceritaRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cerita", id));
        if (!cerita.milik(userId)) {
            throw new ForbiddenException("Cerita ini bukan milikmu");
        }
        return cerita;
    }

    /** Menghapus cerita, semua caption-nya, dan gambarnya. */
    public void delete(Long userId, Long id) {
        Cerita cerita = getMilik(userId, id);
        captionRepo.deleteByCeritaId(id);
        ceritaRepo.deleteById(id);
        if (cerita.getGambarPath() != null) {
            storage.delete(cerita.getGambarPath());
        }
    }

    /** Semua cerita satu pengguna, yang terbaru di atas. */
    public List<Cerita> listByUser(Long userId) {
        return search(userId, null, null, UrutCerita.TERBARU);
    }

    /**
     * Mencari cerita satu pengguna.
     *
     * @param kata  potongan teks cerita (kosong = semua)
     * @param jenis jenis postingan (kosong atau "Semua" = semua jenis)
     * @param urut  urutan; null dianggap TERBARU
     */
    public List<Cerita> search(Long userId, String kata, String jenis, UrutCerita urut) {
        String kunci = kata == null ? "" : kata.trim().toLowerCase(Locale.ROOT);
        boolean semuaJenis = jenis == null || jenis.isBlank() || "Semua".equalsIgnoreCase(jenis.trim());
        Comparator<Cerita> terbaru = Comparator.comparing(Cerita::getDibuat)
                .thenComparing(Cerita::getId);
        Comparator<Cerita> urutan = urut == UrutCerita.TERLAMA ? terbaru : terbaru.reversed();
        return ceritaRepo.findByUserId(userId).stream()
                .filter(c -> kunci.isEmpty() || c.getIsi().toLowerCase(Locale.ROOT).contains(kunci))
                .filter(c -> semuaJenis || c.getJenis().equalsIgnoreCase(jenis.trim()))
                .sorted(urutan)
                .toList();
    }
}
