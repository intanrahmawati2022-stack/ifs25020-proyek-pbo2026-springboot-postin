package org.delcom.ifs25020springbootpostin.domain.service;

import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import org.delcom.ifs25020springbootpostin.domain.exception.AiCaptionException;
import java.util.List;

/** Port ke AI penulis caption. Implementasinya ada di adapter (HTTP atau in-memory untuk tes). */
public interface ICaptionAiService {

    /** True kalau AI sudah dikonfigurasi (endpoint, key, dan model terisi). */
    boolean tersedia();

    /**
     * Membuat beberapa versi caption untuk sebuah cerita.
     * Hasilnya belum punya id dan belum tersimpan.
     *
     * @param yangSudahAda caption yang sudah ada, supaya versi baru tidak mengulang yang lama
     * @param arahan       permintaan tambahan dari pengguna (boleh kosong)
     * @throws AiCaptionException kalau AI gagal atau jawabannya tidak valid
     */
    List<Caption> generate(Cerita cerita, List<Caption> yangSudahAda, String arahan)
            throws AiCaptionException;
}
