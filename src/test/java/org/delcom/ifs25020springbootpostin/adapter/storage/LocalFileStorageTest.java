package org.delcom.ifs25020springbootpostin.adapter.storage;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25020springbootpostin.domain.exception.DomainException;
import org.delcom.ifs25020springbootpostin.domain.exception.ValidationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LocalFileStorageTest {

    @TempDir
    Path tmp;

    @Test
    void save_menulisFileDanMengembalikanAlamatPublik() throws IOException {
        LocalFileStorage s = new LocalFileStorage(tmp.resolve("sub"));

        String alamat = s.save("Foto.PNG", new byte[] {1, 2, 3});

        assertTrue(alamat.startsWith("/uploads/") && alamat.endsWith(".png"));
        Path file = tmp.resolve("sub").resolve(alamat.substring("/uploads/".length()));
        assertArrayEquals(new byte[] {1, 2, 3}, Files.readAllBytes(file));
    }

    @Test
    void save_validasi() {
        LocalFileStorage s = new LocalFileStorage(tmp);
        assertThrows(ValidationException.class, () -> s.save("a.png", null));
        assertThrows(ValidationException.class, () -> s.save("a.png", new byte[0]));
        assertThrows(ValidationException.class, () -> s.save("a.png", new byte[LocalFileStorage.MAX_BYTES + 1]));
        assertThrows(ValidationException.class, () -> s.save("a.exe", new byte[] {1}));
        assertThrows(ValidationException.class, () -> s.save("tanpaekstensi", new byte[] {1}));
        assertThrows(ValidationException.class, () -> s.save(null, new byte[] {1}));
    }

    @Test
    void save_folderTidakBisaDibuat_gagal() throws IOException {
        Path berkas = Files.writeString(tmp.resolve("berkas"), "x");
        LocalFileStorage s = new LocalFileStorage(berkas.resolve("anak"));
        assertThrows(DomainException.class, () -> s.save("a.png", new byte[] {1}));
    }

    @Test
    void delete_menghapusFile_dan_mengabaikanAlamatAneh() throws IOException {
        LocalFileStorage s = new LocalFileStorage(tmp);
        String alamat = s.save("a.jpg", new byte[] {1});
        Path file = tmp.resolve(alamat.substring("/uploads/".length()));
        assertTrue(Files.exists(file));

        s.delete(alamat);
        assertFalse(Files.exists(file));

        Path aman = Files.writeString(tmp.resolve("aman.txt"), "x");
        s.delete(null);
        s.delete("/lain/aman.txt");
        s.delete("/uploads/");
        s.delete("/uploads/../aman.txt");
        s.delete("/uploads/tidak-ada.png");
        assertTrue(Files.exists(aman));
    }

    @Test
    void delete_gagalDihapus_tidakMelempar() throws IOException {
        LocalFileStorage s = new LocalFileStorage(tmp);
        Path folder = Files.createDirectory(tmp.resolve("x.png"));
        Files.writeString(folder.resolve("isi"), "x");
        assertDoesNotThrow(() -> s.delete("/uploads/x.png"));
    }
}
