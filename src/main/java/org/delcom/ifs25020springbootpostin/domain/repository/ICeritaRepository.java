package org.delcom.ifs25020springbootpostin.domain.repository;

import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import java.util.List;

public interface ICeritaRepository extends IRepository<Cerita, Long> {

    /** Semua cerita milik satu pengguna, yang terbaru di atas. */
    List<Cerita> findByUserId(Long userId);
}
