package org.delcom.ifs25020springbootpostin.domain.service;

/** Port hashing password. Implementasi: BCrypt (salted) di framework/auth. */
public interface IPasswordHasher {

    String hash(String raw);

    boolean matches(String raw, String hash);
}
