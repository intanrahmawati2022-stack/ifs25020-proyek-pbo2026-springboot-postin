package org.delcom.ifs25020springbootpostin.usecase;

import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import org.delcom.ifs25020springbootpostin.domain.entity.Ringkasan;
import org.delcom.ifs25020springbootpostin.domain.repository.ICaptionRepository;
import org.delcom.ifs25020springbootpostin.domain.repository.ICeritaRepository;
import java.util.List;

/** Menghitung angka kartu ringkasan di dashboard. */
public class DashboardUseCase {

    private final ICeritaRepository ceritaRepo;
    private final ICaptionRepository captionRepo;

    public DashboardUseCase(ICeritaRepository ceritaRepo, ICaptionRepository captionRepo) {
        this.ceritaRepo = ceritaRepo;
        this.captionRepo = captionRepo;
    }

    public Ringkasan ringkasan(Long userId) {
        List<Cerita> cerita = ceritaRepo.findByUserId(userId);
        int totalCaption = 0;
        int favorit = 0;
        int jumlahSkor = 0;
        int tanpaCaption = 0;
        for (Cerita c : cerita) {
            List<Caption> captions = captionRepo.findByCeritaId(c.getId());
            if (captions.isEmpty()) {
                tanpaCaption++;
            }
            for (Caption cap : captions) {
                totalCaption++;
                jumlahSkor += cap.skor();
                if (cap.isFavorit()) {
                    favorit++;
                }
            }
        }
        int rata = totalCaption == 0 ? 0 : Math.round(jumlahSkor / (float) totalCaption);
        return new Ringkasan(cerita.size(), totalCaption, favorit, rata, tanpaCaption);
    }
}
