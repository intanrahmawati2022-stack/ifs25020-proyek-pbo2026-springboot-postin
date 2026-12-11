package org.delcom.ifs25020springbootpostin.domain.entity;

import org.delcom.ifs25020springbootpostin.domain.exception.ValidationException;
import java.time.LocalDateTime;

/** Satu cerita dari pengguna, misalnya "Baru selesai proyek Spring Boot bareng tim". */
public final class Cerita {

    private static final int MIN_ISI = 10;
    private static final int MAX_ISI = 1500;
    private static final int MAX_RINGKAS = 60;

    private final Long id;
    private final Long userId;
    private final String jenis;
    private final String nada;
    private final String bahasa;
    private final String isi;
    private final String gambarPath;
    private final LocalDateTime dibuat;
    private final LocalDateTime diubah;

    private Cerita(Long id, Long userId, String jenis, String nada, String bahasa, String isi,
                   String gambarPath, LocalDateTime dibuat, LocalDateTime diubah) {
        if (userId == null) {
            throw new ValidationException("Cerita harus punya pemilik");
        }
        if (isi == null || isi.isBlank()) {
            throw new ValidationException("Cerita tidak boleh kosong");
        }
        String text = isi.trim();
        if (text.length() < MIN_ISI) {
            throw new ValidationException("Cerita minimal " + MIN_ISI + " karakter");
        }
        if (text.length() > MAX_ISI) {
            throw new ValidationException("Cerita maksimal " + MAX_ISI + " karakter");
        }
        this.id = id;
        this.userId = userId;
        this.jenis = JenisPostingan.normalize(jenis);
        this.nada = Nada.normalize(nada);
        this.bahasa = Bahasa.normalize(bahasa);
        this.isi = text;
        this.gambarPath = gambarPath == null || gambarPath.isBlank() ? null : gambarPath.trim();
        this.dibuat = dibuat;
        this.diubah = diubah;
    }

    /** Cerita baru dari form. Belum punya id (id dibuat database). */
    public static Cerita create(Long userId, String jenis, String nada, String bahasa, String isi,
                                String gambarPath) {
        LocalDateTime sekarang = LocalDateTime.now();
        return new Cerita(null, userId, jenis, nada, bahasa, isi, gambarPath, sekarang, sekarang);
    }

    /** Membentuk Cerita dari baris database. */
    public static Cerita restore(Long id, Long userId, String jenis, String nada, String bahasa,
                                 String isi, String gambarPath, LocalDateTime dibuat,
                                 LocalDateTime diubah) {
        if (id == null) {
            throw new ValidationException("Id cerita tidak boleh kosong");
        }
        return new Cerita(id, userId, jenis, nada, bahasa, isi, gambarPath, dibuat, diubah);
    }

    /** Salinan yang sama, tapi dengan id dari database. */
    public Cerita withId(Long newId) {
        return new Cerita(newId, userId, jenis, nada, bahasa, isi, gambarPath, dibuat, diubah);
    }

    /** Salinan dengan isi baru. Id, pemilik, dan waktu dibuat tetap. */
    public Cerita ubah(String jenisBaru, String nadaBaru, String bahasaBaru, String isiBaru,
                       String gambarBaru) {
        return new Cerita(id, userId, jenisBaru, nadaBaru, bahasaBaru, isiBaru, gambarBaru,
                dibuat, LocalDateTime.now());
    }

    public boolean milik(Long idPengguna) {
        return userId.equals(idPengguna);
    }

    /** Potongan awal cerita untuk judul di daftar. */
    public String getRingkas() {
        String satuBaris = isi.replaceAll("\\s+", " ");
        if (satuBaris.length() <= MAX_RINGKAS) {
            return satuBaris;
        }
        return satuBaris.substring(0, MAX_RINGKAS - 1).trim() + "…";
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getJenis() {
        return jenis;
    }

    public String getNada() {
        return nada;
    }

    public String getBahasa() {
        return bahasa;
    }

    public String getIsi() {
        return isi;
    }

    public String getGambarPath() {
        return gambarPath;
    }

    public LocalDateTime getDibuat() {
        return dibuat;
    }

    public LocalDateTime getDiubah() {
        return diubah;
    }
}
