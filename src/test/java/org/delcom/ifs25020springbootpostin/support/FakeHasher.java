package org.delcom.ifs25020springbootpostin.support;

import org.delcom.ifs25020springbootpostin.domain.service.IPasswordHasher;

/** Hasher palsu untuk tes: cepat dan bisa diprediksi. */
public class FakeHasher implements IPasswordHasher {

    @Override
    public String hash(String raw) {
        return "hash:" + raw;
    }

    @Override
    public boolean matches(String raw, String hash) {
        return hash(raw).equals(hash);
    }
}
