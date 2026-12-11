package org.delcom.ifs25020springbootpostin.support;

import org.delcom.ifs25020springbootpostin.adapter.repository.SchemaInitializer;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

/** Database H2 (mode PostgreSQL) baru dan bersih untuk tiap tes. */
public final class TestDb {

    private static final AtomicInteger NOMOR = new AtomicInteger();

    private TestDb() {
    }

    public static JdbcTemplate baru() {
        DriverManagerDataSource ds = new DriverManagerDataSource(
                "jdbc:h2:mem:postin" + NOMOR.incrementAndGet()
                        + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1",
                "sa", "");
        JdbcTemplate jdbc = new JdbcTemplate(ds);
        new SchemaInitializer(jdbc).initialize();
        return jdbc;
    }
}
