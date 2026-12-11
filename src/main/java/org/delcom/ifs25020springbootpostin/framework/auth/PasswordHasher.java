package org.delcom.ifs25020springbootpostin.framework.auth;

import org.delcom.ifs25020springbootpostin.domain.service.IPasswordHasher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** Hash password dengan BCrypt: lambat dan memakai salt acak otomatis (bukan SHA-256). */
public class PasswordHasher implements IPasswordHasher {

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    @Override
    public String hash(String raw) {
        return ENCODER.encode(raw);
    }

    @Override
    public boolean matches(String raw, String hash) {
        return ENCODER.matches(raw, hash);
    }
}
