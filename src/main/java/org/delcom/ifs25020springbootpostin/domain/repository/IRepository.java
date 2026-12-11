package org.delcom.ifs25020springbootpostin.domain.repository;

import java.util.List;
import java.util.Optional;

/** Kontrak dasar semua repository: dipakai ulang oleh User, Cerita, dan Caption. */
public interface IRepository<T, ID> {

    /** Kalau id kosong: tambah baru. Kalau id ada: ubah data yang sudah ada. */
    T save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    void deleteById(ID id);
}
