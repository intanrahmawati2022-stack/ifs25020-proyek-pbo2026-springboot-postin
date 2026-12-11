package org.delcom.ifs25020springbootpostin.domain.service;

/** Port penyimpanan file unggahan (gambar cerita dan foto profil). */
public interface IFileStorage {

    /**
     * Menyimpan file lalu mengembalikan alamat publiknya (misalnya "/uploads/abc.png").
     *
     * @throws org.delcom.ifs25020springbootpostin.domain.exception.ValidationException kalau jenis atau ukuran file tidak sesuai
     */
    String save(String namaAsli, byte[] isi);

    /** Menghapus file berdasarkan alamat publiknya. Alamat yang tidak dikenal diabaikan. */
    void delete(String alamat);
}
