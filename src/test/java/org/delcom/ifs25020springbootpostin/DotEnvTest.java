package org.delcom.ifs25020springbootpostin;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DotEnvTest {

    @TempDir
    Path tmp;

    @AfterEach
    void bersih() {
        for (String k : new String[] {"POSTIN_T1", "POSTIN_T2", "POSTIN_T3", "POSTIN_T4", "POSTIN_T5", "POSTIN_T6", "POSTIN_T7", "POSTIN_T8"}) {
            System.clearProperty(k);
        }
    }

    @Test
    void load_membacaPasanganKunciNilai() throws IOException {
        Path f = Files.writeString(tmp.resolve(".env"), String.join("\n",
                "# komentar", "", "POSTIN_T1=satu", "POSTIN_T2 = \"dua spasi\" ", "POSTIN_T3='tiga'",
                "POSTIN_T4=\"", "tanpa-sama-dengan", "=kosong-kunci", "POSTIN_T6=\"belum", "POSTIN_T7='belum",
                "PATH=tidak-boleh-menimpa", "POSTIN_T8="));

        DotEnv.load(f);

        assertEquals("satu", System.getProperty("POSTIN_T1"));
        assertEquals("dua spasi", System.getProperty("POSTIN_T2"));
        assertEquals("tiga", System.getProperty("POSTIN_T3"));
        assertEquals("\"", System.getProperty("POSTIN_T4"));
        assertEquals("\"belum", System.getProperty("POSTIN_T6"));
        assertEquals("'belum", System.getProperty("POSTIN_T7"));
        assertEquals("", System.getProperty("POSTIN_T8"));
        assertNull(System.getProperty("PATH"));
    }

    @Test
    void load_tidakMenimpasNilaiYangSudahAda() throws IOException {
        System.setProperty("POSTIN_T5", "asli");
        DotEnv.load(Files.writeString(tmp.resolve(".env"), "POSTIN_T5=baru"));
        assertEquals("asli", System.getProperty("POSTIN_T5"));
    }

    @Test
    void load_fileTidakAda_diabaikan() {
        assertDoesNotThrow(() -> DotEnv.load(tmp.resolve("tidak-ada")));
    }

    @Test
    void load_defaultMembacaDotEnvDiFolderKerja() {
        Set<Object> sebelum = new HashSet<>(System.getProperties().keySet());
        try {
            assertDoesNotThrow(() -> DotEnv.load());
        } finally {
            System.getProperties().keySet().retainAll(sebelum); // jangan bocorkan isi .env asli ke tes lain
        }
    }

    @Test
    void load_gagalMembaca_melempar() throws IOException {
        Path folder = Files.createDirectory(tmp.resolve("folder"));
        assertThrows(IllegalStateException.class, () -> DotEnv.load(folder));
    }
}
