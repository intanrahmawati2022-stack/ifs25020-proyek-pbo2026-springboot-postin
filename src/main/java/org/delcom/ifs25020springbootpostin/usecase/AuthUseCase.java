package org.delcom.ifs25020springbootpostin.usecase;

import org.delcom.ifs25020springbootpostin.domain.entity.Role;
import org.delcom.ifs25020springbootpostin.domain.entity.User;
import org.delcom.ifs25020springbootpostin.domain.exception.EntityNotFoundException;
import org.delcom.ifs25020springbootpostin.domain.exception.ValidationException;
import org.delcom.ifs25020springbootpostin.domain.repository.IUserRepository;
import org.delcom.ifs25020springbootpostin.domain.service.IPasswordHasher;
import java.util.List;
import java.util.Locale;

/** Register, login, profil, dan daftar pengguna. */
public class AuthUseCase {

    private final IUserRepository userRepo;
    private final IPasswordHasher hasher;

    public AuthUseCase(IUserRepository userRepo, IPasswordHasher hasher) {
        this.userRepo = userRepo;
        this.hasher = hasher;
    }

    /** Pendaftaran publik: selalu menjadi USER biasa. */
    public User register(String username, String namaLengkap, String password) {
        return buat(username, namaLengkap, password, Role.USER);
    }

    /** Membuat admin kalau username itu belum ada. True kalau benar-benar dibuat. */
    public boolean pastikanAdmin(String username, String namaLengkap, String password) {
        if (username != null && userRepo.findByUsername(username.trim().toLowerCase(Locale.ROOT)).isPresent()) {
            return false;
        }
        buat(username, namaLengkap, password, Role.ADMIN);
        return true;
    }

    public User login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new ValidationException("Username dan password wajib diisi");
        }
        User user = userRepo.findByUsername(username.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ValidationException("Username atau password salah"));
        if (!hasher.matches(password, user.getPasswordHash())) {
            throw new ValidationException("Username atau password salah");
        }
        return user;
    }

    public User getById(Long id) {
        return userRepo.findById(id).orElseThrow(() -> new EntityNotFoundException("Pengguna", id));
    }

    /**
     * Mengubah profil. passwordBaru kosong berarti password tidak diganti,
     * fotoPath null berarti foto tidak diganti.
     */
    public User ubahProfil(Long id, String namaLengkap, String passwordBaru, String fotoPath) {
        User user = getById(id);
        String hashBaru = null;
        if (passwordBaru != null && !passwordBaru.isEmpty()) {
            User.periksaPassword(passwordBaru);
            hashBaru = hasher.hash(passwordBaru);
        }
        return userRepo.save(user.ubahProfil(namaLengkap, hashBaru, fotoPath));
    }

    public List<User> daftarPengguna() {
        return userRepo.findAll();
    }

    private User buat(String username, String namaLengkap, String password, Role role) {
        User.periksaPassword(password);
        // Memvalidasi username & nama lebih dulu lewat User.create dengan hash sementara.
        User calon = User.create(username, namaLengkap, "x", role);
        if (userRepo.findByUsername(calon.getUsername()).isPresent()) {
            throw new ValidationException("Username sudah dipakai");
        }
        return userRepo.save(User.create(calon.getUsername(), calon.getNamaLengkap(),
                hasher.hash(password), role));
    }
}
