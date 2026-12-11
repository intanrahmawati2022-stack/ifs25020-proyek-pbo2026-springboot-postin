package org.delcom.ifs25020springbootpostin.adapter.repository;

import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import org.delcom.ifs25020springbootpostin.domain.exception.EntityNotFoundException;
import org.delcom.ifs25020springbootpostin.domain.repository.ICeritaRepository;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

public class JdbcCeritaRepository implements ICeritaRepository {

    private static final String COLUMNS =
            "id, user_id, jenis, nada, bahasa, isi, gambar_path, dibuat, diubah";
    private static final String INSERT =
            "INSERT INTO cerita (user_id, jenis, nada, bahasa, isi, gambar_path, dibuat, diubah) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE cerita SET jenis = ?, nada = ?, bahasa = ?, isi = ?, gambar_path = ?, diubah = ? "
                    + "WHERE id = ?";
    private static final String SELECT_BY_ID = "SELECT " + COLUMNS + " FROM cerita WHERE id = ?";
    private static final String SELECT_ALL =
            "SELECT " + COLUMNS + " FROM cerita ORDER BY dibuat DESC, id DESC";
    private static final String SELECT_BY_USER =
            "SELECT " + COLUMNS + " FROM cerita WHERE user_id = ? ORDER BY dibuat DESC, id DESC";
    private static final String DELETE = "DELETE FROM cerita WHERE id = ?";

    private static final RowMapper<Cerita> MAPPER = (rs, rowNum) -> Cerita.restore(
            rs.getLong("id"),
            rs.getLong("user_id"),
            rs.getString("jenis"),
            rs.getString("nada"),
            rs.getString("bahasa"),
            rs.getString("isi"),
            rs.getString("gambar_path"),
            rs.getTimestamp("dibuat").toLocalDateTime(),
            rs.getTimestamp("diubah").toLocalDateTime());

    private final JdbcTemplate jdbc;

    public JdbcCeritaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Cerita save(Cerita cerita) {
        if (cerita.getId() == null) {
            return insert(cerita);
        }
        int rows = jdbc.update(UPDATE, cerita.getJenis(), cerita.getNada(), cerita.getBahasa(),
                cerita.getIsi(), cerita.getGambarPath(), Timestamp.valueOf(cerita.getDiubah()),
                cerita.getId());
        if (rows == 0) {
            throw new EntityNotFoundException("Cerita", cerita.getId());
        }
        return cerita;
    }

    @Override
    public Optional<Cerita> findById(Long id) {
        return jdbc.query(SELECT_BY_ID, MAPPER, id).stream().findFirst();
    }

    @Override
    public List<Cerita> findAll() {
        return jdbc.query(SELECT_ALL, MAPPER);
    }

    @Override
    public List<Cerita> findByUserId(Long userId) {
        return jdbc.query(SELECT_BY_USER, MAPPER, userId);
    }

    @Override
    public void deleteById(Long id) {
        if (jdbc.update(DELETE, id) == 0) {
            throw new EntityNotFoundException("Cerita", id);
        }
    }

    private Cerita insert(Cerita cerita) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(INSERT, new String[] {"id"});
            ps.setLong(1, cerita.getUserId());
            ps.setString(2, cerita.getJenis());
            ps.setString(3, cerita.getNada());
            ps.setString(4, cerita.getBahasa());
            ps.setString(5, cerita.getIsi());
            ps.setString(6, cerita.getGambarPath());
            ps.setTimestamp(7, Timestamp.valueOf(cerita.getDibuat()));
            ps.setTimestamp(8, Timestamp.valueOf(cerita.getDiubah()));
            return ps;
        }, keys);
        Number id = Objects.requireNonNull(keys.getKey(), "Database tidak mengembalikan id cerita");
        return cerita.withId(id.longValue());
    }
}
