package org.delcom.ifs25020springbootpostin.usecase;

import org.delcom.ifs25020springbootpostin.domain.entity.JenisPostingan;
import org.delcom.ifs25020springbootpostin.domain.entity.Nada;
import org.delcom.ifs25020springbootpostin.domain.entity.Bahasa;
import org.delcom.ifs25020springbootpostin.domain.entity.User;
import java.util.List;

/** Data awal: akun admin dari ROOT_* dan beberapa cerita contoh (hanya kalau admin masih kosong). */
public class SeedUseCase {

    private record Contoh(String jenis, String nada, String isi) {
    }

    private static final List<Contoh> CONTOH = List.of(
            new Contoh(JenisPostingan.PROYEK, Nada.PROFESIONAL,
                    "Baru selesai proyek Spring Boot bareng tim. Belajar CI/CD, sempat gagal build "
                            + "beberapa kali sebelum akhirnya berhasil."),
            new Contoh(JenisPostingan.SERTIFIKAT, Nada.PROFESIONAL,
                    "Lulus kursus dasar jaringan komputer. Paling berkesan saat praktik "
                            + "konfigurasi router."),
            new Contoh(JenisPostingan.LOMBA, Nada.SANTAI,
                    "Ikut lomba coding tingkat kampus. Belum juara, tapi belajar banyak soal "
                            + "kerja tim dan manajemen waktu."),
            new Contoh(JenisPostingan.MAGANG, Nada.PROFESIONAL,
                    "Sedang mencari magang di bidang backend. Sudah membuat beberapa proyek "
                            + "Spring Boot dan siap belajar di dunia kerja."),
            new Contoh(JenisPostingan.REFLEKSI, Nada.INSPIRATIF,
                    "Semester ini saya belajar bahwa debugging bukan soal cepat, tapi soal sabar "
                            + "membaca pesan error dengan teliti."));

    private final AuthUseCase authUseCase;
    private final CeritaUseCase ceritaUseCase;

    public SeedUseCase(AuthUseCase authUseCase, CeritaUseCase ceritaUseCase) {
        this.authUseCase = authUseCase;
        this.ceritaUseCase = ceritaUseCase;
    }

    /**
     * Membuat admin + cerita contoh. Aman dipanggil berkali-kali: tidak menggandakan data.
     *
     * @return true kalau ada data baru yang dibuat
     */
    public boolean seed(String username, String namaLengkap, String password) {
        boolean adminBaru = authUseCase.pastikanAdmin(username, namaLengkap, password);
        if (!adminBaru) {
            return false;
        }
        User admin = authUseCase.login(username, password);
        for (Contoh c : CONTOH) {
            ceritaUseCase.create(admin.getId(), c.jenis(), c.nada(), Bahasa.INDONESIA, c.isi(), null);
        }
        return true;
    }
}
