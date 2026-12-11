package org.delcom.ifs25020springbootpostin.support;

import org.delcom.ifs25020springbootpostin.domain.service.IFileStorage;
import java.util.ArrayList;
import java.util.List;

/** Penyimpanan file palsu: hanya mencatat apa yang disimpan dan dihapus. */
public class FakeStorage implements IFileStorage {

    public final List<String> disimpan = new ArrayList<>();
    public final List<String> dihapus = new ArrayList<>();

    @Override
    public String save(String namaAsli, byte[] isi) {
        String alamat = "/uploads/" + namaAsli;
        disimpan.add(alamat);
        return alamat;
    }

    @Override
    public void delete(String alamat) {
        dihapus.add(alamat);
    }
}
