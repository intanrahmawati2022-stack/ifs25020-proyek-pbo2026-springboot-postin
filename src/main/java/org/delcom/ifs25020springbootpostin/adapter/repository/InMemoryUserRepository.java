package org.delcom.ifs25020springbootpostin.adapter.repository;

import org.delcom.ifs25020springbootpostin.domain.entity.User;
import org.delcom.ifs25020springbootpostin.domain.exception.EntityNotFoundException;
import org.delcom.ifs25020springbootpostin.domain.repository.IUserRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/** Penyimpanan di memori, dipakai untuk unit test (tanpa database). */
public class InMemoryUserRepository implements IUserRepository {

    private final Map<Long, User> store = new LinkedHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public User save(User user) {
        if (user.getId() == null) {
            User saved = user.withId(sequence.incrementAndGet());
            store.put(saved.getId(), saved);
            return saved;
        }
        if (!store.containsKey(user.getId())) {
            throw new EntityNotFoundException("Pengguna", user.getId());
        }
        store.put(user.getId(), user);
        return user;
    }

    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return store.values().stream().filter(u -> u.getUsername().equals(username)).findFirst();
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void deleteById(Long id) {
        if (store.remove(id) == null) {
            throw new EntityNotFoundException("Pengguna", id);
        }
    }
}
