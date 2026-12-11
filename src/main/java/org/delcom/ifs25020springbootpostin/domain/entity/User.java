package org.delcom.ifs25020springbootpostin.domain.entity;

import org.delcom.ifs25020springbootpostin.domain.exception.ValidationException;
import java.util.Locale;
import java.util.regex.Pattern;

/** Akun pengguna PostIn. Password disimpan sebagai hash (BCrypt), tidak pernah teks asli. */
public final class User {

    public static final int MIN_PASSWORD = 8;
    private static final int MIN_USERNAME = 3;
    private static final int MAX_USERNAME = 50;
    private static final int MAX_NAMA = 200;
    private static final Pattern POLA_USERNAME = Pattern.compile("[a-z0-9._-]+");

    private final Long id;
    private final String username;
    private final String passwordHash;
    private final String namaLengkap;
    private final Role role;
    private final String fotoPath;

    private User(Long id, String username, String passwordHash, String namaLengkap, Role role,
                 String fotoPath) {
        this.id = id;
        this.username = bersihkanUsername(username);
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new ValidationException("Password tidak boleh kosong");
        }
        this.passwordHash = passwordHash;
        this.namaLengkap = bersihkanNama(namaLengkap);
        this.role = role == null ? Role.USER : role;
        this.fotoPath = fotoPath == null || fotoPath.isBlank() ? null : fotoPath.trim();
    }

    /** Pengguna baru (belum punya id). passwordHash adalah hasil hash, bukan password asli. */
    public static User create(String username, String namaLengkap, String passwordHash, Role role) {
        return new User(null, username, passwordHash, namaLengkap, role, null);
    }

    /** Membentuk User dari baris database. */
    public static User restore(Long id, String username, String passwordHash, String namaLengkap,
                               Role role, String fotoPath) {
        if (id == null) {
            throw new ValidationException("Id pengguna tidak boleh kosong");
        }
        return new User(id, username, passwordHash, namaLengkap, role, fotoPath);
    }

    public User withId(Long newId) {
        return new User(newId, username, passwordHash, namaLengkap, role, fotoPath);
    }

    /** Salinan dengan profil baru. hashBaru / fotoBaru boleh null: berarti tidak diubah. */
    public User ubahProfil(String namaBaru, String hashBaru, String fotoBaru) {
        return new User(id, username, hashBaru == null ? passwordHash : hashBaru, namaBaru, role,
                fotoBaru == null ? fotoPath : fotoBaru);
    }

    public static void periksaPassword(String raw) {
        if (raw == null || raw.length() < MIN_PASSWORD) {
            throw new ValidationException("Password minimal " + MIN_PASSWORD + " karakter");
        }
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    private static String bersihkanUsername(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ValidationException("Username tidak boleh kosong");
        }
        String text = raw.trim().toLowerCase(Locale.ROOT);
        if (text.length() < MIN_USERNAME || text.length() > MAX_USERNAME) {
            throw new ValidationException("Username " + MIN_USERNAME + " sampai " + MAX_USERNAME
                    + " karakter");
        }
        if (!POLA_USERNAME.matcher(text).matches()) {
            throw new ValidationException("Username hanya boleh huruf kecil, angka, titik, "
                    + "garis bawah, dan strip");
        }
        return text;
    }

    private static String bersihkanNama(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ValidationException("Nama lengkap tidak boleh kosong");
        }
        String text = raw.trim();
        if (text.length() > MAX_NAMA) {
            throw new ValidationException("Nama lengkap maksimal " + MAX_NAMA + " karakter");
        }
        return text;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public Role getRole() {
        return role;
    }

    public String getFotoPath() {
        return fotoPath;
    }
}
