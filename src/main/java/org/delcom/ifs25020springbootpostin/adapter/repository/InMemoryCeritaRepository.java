package org.delcom.ifs25020springbootpostin.adapter.repository;

import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import org.delcom.ifs25020springbootpostin.domain.exception.EntityNotFoundException;
import org.delcom.ifs25020springbootpostin.domain.repository.ICeritaRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/** Penyimpanan di memori, dipakai untuk unit test (tanpa database). */
public class InMemoryCeritaRepository implements ICeritaRepository {

    private final Map<Long, Cerita> store = new LinkedHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public Cerita save(Cerita cerita) {
        if (cerita.getId() == null) {
            Cerita saved = cerita.withId(sequence.incrementAndGet());
            store.put(saved.getId(), saved);
            return saved;
        }
        if (!store.containsKey(cerita.getId())) {
            throw new EntityNotFoundException("Cerita", cerita.getId());
        }
        store.put(cerita.getId(), cerita);
        return cerita;
    }

    @Override
    public Optional<Cerita> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Cerita> findAll() {
        List<Cerita> result = new ArrayList<>(store.values());
        result.sort(Comparator.comparing(Cerita::getId).reversed());
        return result;
    }

    @Override
    public List<Cerita> findByUserId(Long userId) {
        return findAll().stream().filter(c -> c.getUserId().equals(userId)).toList();
    }

    @Override
    public void deleteById(Long id) {
        if (store.remove(id) == null) {
            throw new EntityNotFoundException("Cerita", id);
        }
    }
}
