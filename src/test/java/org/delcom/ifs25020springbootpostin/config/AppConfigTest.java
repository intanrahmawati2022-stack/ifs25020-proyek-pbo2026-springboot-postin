package org.delcom.ifs25020springbootpostin.config;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25020springbootpostin.adapter.repository.SchemaInitializer;
import org.delcom.ifs25020springbootpostin.domain.repository.ICaptionRepository;
import org.delcom.ifs25020springbootpostin.domain.repository.ICeritaRepository;
import org.delcom.ifs25020springbootpostin.domain.repository.IUserRepository;
import org.delcom.ifs25020springbootpostin.domain.service.ICaptionAiService;
import org.delcom.ifs25020springbootpostin.domain.service.IFileStorage;
import org.delcom.ifs25020springbootpostin.domain.service.IPasswordHasher;
import org.delcom.ifs25020springbootpostin.support.TestDb;
import org.delcom.ifs25020springbootpostin.usecase.AuthUseCase;
import org.delcom.ifs25020springbootpostin.usecase.CeritaUseCase;
import org.delcom.ifs25020springbootpostin.usecase.SeedUseCase;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;

/** Merangkai semua bean secara manual (tanpa Spring) untuk membuktikan composition root benar. */
class AppConfigTest {

    @TempDir
    Path tmp;

    @Test
    void semuaBeanTerangkaiDanSeedBerjalan() throws Exception {
        AppConfig cfg = new AppConfig();
        JdbcTemplate jdbc = TestDb.baru();

        SchemaInitializer schema = cfg.schemaInitializer(jdbc);
        schema.initialize();
        IUserRepository users = cfg.userRepository(jdbc);
        ICeritaRepository ceritas = cfg.ceritaRepository(jdbc);
        ICaptionRepository captions = cfg.captionRepository(jdbc);
        IPasswordHasher hasher = cfg.passwordHasher();
        IFileStorage storage = cfg.fileStorage(tmp.toString());
        ICaptionAiService mati = cfg.captionAiService("", "", "", 5);
        ICaptionAiService hidup = cfg.captionAiService("https://x.id/v1", "k", "m", 5);

        assertFalse(mati.tersedia());
        assertTrue(hidup.tersedia());
        assertNotNull(cfg.ceritaPresenter());

        AuthUseCase auth = cfg.authUseCase(users, hasher);
        CeritaUseCase cerita = cfg.ceritaUseCase(ceritas, captions, storage);
        assertNotNull(cfg.captionUseCase(captions, ceritas));
        assertNotNull(cfg.generateCaptionUseCase(cerita, captions, hidup));
        assertNotNull(cfg.dashboardUseCase(ceritas, captions));
        SeedUseCase seed = cfg.seedUseCase(auth, cerita);

        ApplicationRunner kosong = cfg.seedRunner(seed, "admin", "Administrator", " ");
        kosong.run(null);
        assertTrue(users.findAll().isEmpty());

        ApplicationRunner runner = cfg.seedRunner(seed, "admin", "Administrator", "adminpass1");
        runner.run(null);
        runner.run(null); // kedua kali: tidak menggandakan
        assertEquals(1, users.findAll().size());
        assertTrue(auth.login("admin", "adminpass1").isAdmin());
        assertEquals(5, ceritas.findAll().size());
    }
}
