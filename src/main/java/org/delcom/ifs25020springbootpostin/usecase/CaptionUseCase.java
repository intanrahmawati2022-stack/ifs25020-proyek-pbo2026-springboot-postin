package org.delcom.ifs25020springbootpostin.usecase;

import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import org.delcom.ifs25020springbootpostin.domain.exception.EntityNotFoundException;
import org.delcom.ifs25020springbootpostin.domain.exception.ForbiddenException;
import org.delcom.ifs25020springbootpostin.domain.repository.ICaptionRepository;
import org.delcom.ifs25020springbootpostin.domain.repository.ICeritaRepository;
import java.util.List;

/** CRUD caption. Hanya pemilik cerita yang boleh menambah, mengubah, atau menghapus. */
public class CaptionUseCase {

    private final ICaptionRepository captionRepo;
    private final ICeritaRepository ceritaRepo;

    public CaptionUseCase(ICaptionRepository captionRepo, ICeritaRepository ceritaRepo) {
        this.captionRepo = captionRepo;
        this.ceritaRepo = ceritaRepo;
    }

    /** Semua caption milik satu cerita (tanpa pemeriksaan pemilik: dipakai juga oleh admin). */
    public List<Caption> listByCerita(Long ceritaId) {
        cerita(ceritaId);
        return captionRepo.findByCeritaId(ceritaId);
    }

    public Caption tambah(Long userId, Long ceritaId, String label, String isi, String hashtag) {
        milikPengguna(userId, cerita(ceritaId));
        return captionRepo.save(Caption.create(ceritaId, label, isi, hashtag));
    }

    public Caption ubah(Long userId, Long captionId, String label, String isi, String hashtag) {
        Caption lama = getMilik(userId, captionId);
        return captionRepo.save(lama.ubah(label, isi, hashtag));
    }

    /** Menandai (true) atau melepas tanda (false) caption favorit. */
    public Caption setFavorit(Long userId, Long captionId, boolean favorit) {
        Caption caption = getMilik(userId, captionId);
        caption.setFavorit(favorit);
        return captionRepo.save(caption);
    }

    public void delete(Long userId, Long captionId) {
        getMilik(userId, captionId);
        captionRepo.deleteById(captionId);
    }

    private Caption getMilik(Long userId, Long captionId) {
        Caption caption = captionRepo.findById(captionId)
                .orElseThrow(() -> new EntityNotFoundException("Caption", captionId));
        milikPengguna(userId, cerita(caption.getCeritaId()));
        return caption;
    }

    private Cerita cerita(Long ceritaId) {
        return ceritaRepo.findById(ceritaId)
                .orElseThrow(() -> new EntityNotFoundException("Cerita", ceritaId));
    }

    private static void milikPengguna(Long userId, Cerita cerita) {
        if (!cerita.milik(userId)) {
            throw new ForbiddenException("Caption ini bukan milikmu");
        }
    }
}
