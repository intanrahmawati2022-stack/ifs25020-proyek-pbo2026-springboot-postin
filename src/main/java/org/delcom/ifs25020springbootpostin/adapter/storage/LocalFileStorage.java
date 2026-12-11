package org.delcom.ifs25020springbootpostin.adapter.storage;

import org.delcom.ifs25020springbootpostin.domain.exception.DomainException;
import org.delcom.ifs25020springbootpostin.domain.exception.ValidationException;
import org.delcom.ifs25020springbootpostin.domain.service.IFileStorage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Menyimpan file di folder lokal dan memberi alamat publik "/uploads/nama-file".
 * Folder ini tidak permanen di server cloud: data utama tetap di PostgreSQL.
 */
public class LocalFileStorage implements IFileStorage {

    public static final String PREFIX = "/uploads/";
    public static final int MAX_BYTES = 2 * 1024 * 1024;
    private static final Set<String> EKSTENSI = Set.of("png", "jpg", "jpeg", "gif", "webp");

    private final Path folder;

    public LocalFileStorage(Path folder) {
        this.folder = folder;
    }

    @Override
    public String save(String namaAsli, byte[] isi) {
        if (isi == null || isi.length == 0) {
            throw new ValidationException("File kosong");
        }
        if (isi.length > MAX_BYTES) {
            throw new ValidationException("Ukuran file maksimal 2 MB");
        }
        String ekstensi = ekstensi(namaAsli);
        if (!EKSTENSI.contains(ekstensi)) {
            throw new ValidationException("File harus gambar (png, jpg, jpeg, gif, atau webp)");
        }
        String nama = UUID.randomUUID() + "." + ekstensi;
        try {
            Files.createDirectories(folder);
            Files.write(folder.resolve(nama), isi);
        } catch (IOException e) {
            throw new DomainException("Gagal menyimpan file: " + e.getMessage(), e);
        }
        return PREFIX + nama;
    }

    @Override
    public void delete(String alamat) {
        if (alamat == null || !alamat.startsWith(PREFIX)) {
            return;
        }
        String nama = alamat.substring(PREFIX.length());
        if (nama.isEmpty() || !nama.equals(Path.of(nama).getFileName().toString())) {
            return; // mencegah path traversal seperti "../rahasia"
        }
        try {
            Files.deleteIfExists(folder.resolve(nama));
        } catch (IOException e) {
            // File gagal dihapus tidak boleh menggagalkan operasi utama.
        }
    }

    private static String ekstensi(String nama) {
        if (nama == null) {
            return "";
        }
        int titik = nama.lastIndexOf('.');
        return titik < 0 ? "" : nama.substring(titik + 1).toLowerCase(Locale.ROOT);
    }
}
