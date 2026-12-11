package org.delcom.ifs25020springbootpostin.adapter.repository;

import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.exception.EntityNotFoundException;
import org.delcom.ifs25020springbootpostin.domain.repository.ICaptionRepository;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.transaction.annotation.Transactional;

public class JdbcCaptionRepository implements ICaptionRepository {

    private static final String COLUMNS = "id, cerita_id, label, isi, hashtag, favorit";
    private static final String INSERT =
            "INSERT INTO caption (cerita_id, label, isi, hashtag, favorit) VALUES (?, ?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE caption SET label = ?, isi = ?, hashtag = ?, favorit = ? WHERE id = ?";
    private static final String SELECT_BY_ID = "SELECT " + COLUMNS + " FROM caption WHERE id = ?";
    private static final String SELECT_ALL = "SELECT " + COLUMNS + " FROM caption ORDER BY id";
    private static final String SELECT_BY_CERITA =
            "SELECT " + COLUMNS + " FROM caption WHERE cerita_id = ? ORDER BY id";
    private static final String DELETE = "DELETE FROM caption WHERE id = ?";
    private static final String DELETE_BY_CERITA = "DELETE FROM caption WHERE cerita_id = ?";

    private static final RowMapper<Caption> MAPPER = (rs, rowNum) -> Caption.restore(
            rs.getLong("id"),
            rs.getLong("cerita_id"),
            rs.getString("label"),
            rs.getString("isi"),
            rs.getString("hashtag"),
            rs.getBoolean("favorit"));

    private final JdbcTemplate jdbc;

    public JdbcCaptionRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Caption save(Caption caption) {
        if (caption.getId() == null) {
            return insert(caption);
        }
        int rows = jdbc.update(UPDATE, caption.getLabel(), caption.getIsi(), caption.getHashtag(),
                caption.isFavorit(), caption.getId());
        if (rows == 0) {
            throw new EntityNotFoundException("Caption", caption.getId());
        }
        return caption;
    }

    @Override
    @Transactional
    public List<Caption> saveAll(List<Caption> captions) {
        List<Caption> saved = new ArrayList<>();
        for (Caption item : captions) {
            saved.add(save(item));
        }
        return saved;
    }

    @Override
    public Optional<Caption> findById(Long id) {
        return jdbc.query(SELECT_BY_ID, MAPPER, id).stream().findFirst();
    }

    @Override
    public List<Caption> findAll() {
        return jdbc.query(SELECT_ALL, MAPPER);
    }

    @Override
    public List<Caption> findByCeritaId(Long ceritaId) {
        return jdbc.query(SELECT_BY_CERITA, MAPPER, ceritaId);
    }

    @Override
    public void deleteById(Long id) {
        if (jdbc.update(DELETE, id) == 0) {
            throw new EntityNotFoundException("Caption", id);
        }
    }

    @Override
    public void deleteByCeritaId(Long ceritaId) {
        jdbc.update(DELETE_BY_CERITA, ceritaId);
    }

    private Caption insert(Caption item) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(INSERT, new String[] {"id"});
            ps.setLong(1, item.getCeritaId());
            ps.setString(2, item.getLabel());
            ps.setString(3, item.getIsi());
            ps.setString(4, item.getHashtag());
            ps.setBoolean(5, item.isFavorit());
            return ps;
        }, keys);
        Number id = Objects.requireNonNull(keys.getKey(), "Database tidak mengembalikan id caption");
        return item.withId(id.longValue());
    }
}
