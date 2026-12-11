package org.delcom.ifs25020springbootpostin.adapter.repository;

import org.delcom.ifs25020springbootpostin.domain.entity.Role;
import org.delcom.ifs25020springbootpostin.domain.entity.User;
import org.delcom.ifs25020springbootpostin.domain.exception.EntityNotFoundException;
import org.delcom.ifs25020springbootpostin.domain.repository.IUserRepository;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

public class JdbcUserRepository implements IUserRepository {

    private static final String COLUMNS = "id, username, password_hash, full_name, role, photo_path";
    private static final String INSERT =
            "INSERT INTO users (username, password_hash, full_name, role, photo_path) VALUES (?, ?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE users SET username = ?, password_hash = ?, full_name = ?, role = ?, photo_path = ? WHERE id = ?";
    private static final String SELECT_BY_ID = "SELECT " + COLUMNS + " FROM users WHERE id = ?";
    private static final String SELECT_BY_USERNAME = "SELECT " + COLUMNS + " FROM users WHERE username = ?";
    private static final String SELECT_ALL = "SELECT " + COLUMNS + " FROM users ORDER BY id";
    private static final String DELETE = "DELETE FROM users WHERE id = ?";

    private static final RowMapper<User> MAPPER = (rs, rowNum) -> User.restore(
            rs.getLong("id"),
            rs.getString("username"),
            rs.getString("password_hash"),
            rs.getString("full_name"),
            Role.valueOf(rs.getString("role")),
            rs.getString("photo_path"));

    private final JdbcTemplate jdbc;

    public JdbcUserRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public User save(User user) {
        if (user.getId() == null) {
            return insert(user);
        }
        int rows = jdbc.update(UPDATE, user.getUsername(), user.getPasswordHash(), user.getNamaLengkap(),
                user.getRole().name(), user.getFotoPath(), user.getId());
        if (rows == 0) {
            throw new EntityNotFoundException("Pengguna", user.getId());
        }
        return user;
    }

    @Override
    public Optional<User> findById(Long id) {
        return jdbc.query(SELECT_BY_ID, MAPPER, id).stream().findFirst();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return jdbc.query(SELECT_BY_USERNAME, MAPPER, username).stream().findFirst();
    }

    @Override
    public List<User> findAll() {
        return jdbc.query(SELECT_ALL, MAPPER);
    }

    @Override
    public void deleteById(Long id) {
        if (jdbc.update(DELETE, id) == 0) {
            throw new EntityNotFoundException("Pengguna", id);
        }
    }

    private User insert(User user) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(INSERT, new String[] {"id"});
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getNamaLengkap());
            ps.setString(4, user.getRole().name());
            ps.setString(5, user.getFotoPath());
            return ps;
        }, keys);
        Number id = Objects.requireNonNull(keys.getKey(), "Database tidak mengembalikan id pengguna");
        return user.withId(id.longValue());
    }
}
