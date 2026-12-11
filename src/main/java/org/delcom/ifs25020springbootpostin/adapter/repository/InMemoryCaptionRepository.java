package org.delcom.ifs25020springbootpostin.adapter.repository;

import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.exception.EntityNotFoundException;
import org.delcom.ifs25020springbootpostin.domain.repository.ICaptionRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/** Penyimpanan di memori, dipakai untuk unit test (tanpa database). */
public class InMemoryCaptionRepository implements ICaptionRepository {

    private final Map<Long, Caption> store = new LinkedHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public Caption save(Caption caption) {
        if (caption.getId() == null) {
            Caption saved = caption.withId(sequence.incrementAndGet());
            store.put(saved.getId(), copy(saved));
            return saved;
        }
        if (!store.containsKey(caption.getId())) {
            throw new EntityNotFoundException("Caption", caption.getId());
        }
        store.put(caption.getId(), copy(caption));
        return caption;
    }

    @Override
    public List<Caption> saveAll(List<Caption> captions) {
        List<Caption> saved = new ArrayList<>();
        for (Caption item : captions) {
            saved.add(save(item));
        }
        return saved;
    }

    @Override
    public Optional<Caption> findById(Long id) {
        return Optional.ofNullable(store.get(id)).map(InMemoryCaptionRepository::copy);
    }

    @Override
    public List<Caption> findAll() {
        List<Caption> result = new ArrayList<>();
        for (Caption item : store.values()) {
            result.add(copy(item));
        }
        result.sort(Comparator.comparing(Caption::getId));
        return result;
    }

    @Override
    public List<Caption> findByCeritaId(Long ceritaId) {
        return findAll().stream().filter(c -> c.getCeritaId().equals(ceritaId)).toList();
    }

    @Override
    public void deleteById(Long id) {
        if (store.remove(id) == null) {
            throw new EntityNotFoundException("Caption", id);
        }
    }

    @Override
    public void deleteByCeritaId(Long ceritaId) {
        store.values().removeIf(c -> c.getCeritaId().equals(ceritaId));
    }

    private static Caption copy(Caption c) {
        return Caption.restore(c.getId(), c.getCeritaId(), c.getLabel(), c.getIsi(),
                c.getHashtag(), c.isFavorit());
    }
}
