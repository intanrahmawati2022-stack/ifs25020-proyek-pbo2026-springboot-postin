package org.delcom.ifs25020springbootpostin.domain.repository;

import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import java.util.List;

public interface ICaptionRepository extends IRepository<Caption, Long> {

    /** Simpan banyak caption baru sekaligus (untuk hasil AI). */
    List<Caption> saveAll(List<Caption> captions);

    List<Caption> findByCeritaId(Long ceritaId);

    /** Hapus semua caption milik satu cerita. */
    void deleteByCeritaId(Long ceritaId);
}
