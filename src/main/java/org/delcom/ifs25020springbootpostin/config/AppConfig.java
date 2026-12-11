package org.delcom.ifs25020springbootpostin.config;

import org.delcom.ifs25020springbootpostin.adapter.ai.OpenAiCaptionService;
import org.delcom.ifs25020springbootpostin.adapter.repository.JdbcCaptionRepository;
import org.delcom.ifs25020springbootpostin.adapter.repository.JdbcCeritaRepository;
import org.delcom.ifs25020springbootpostin.adapter.repository.JdbcUserRepository;
import org.delcom.ifs25020springbootpostin.adapter.repository.SchemaInitializer;
import org.delcom.ifs25020springbootpostin.adapter.presenter.CeritaPresenter;
import org.delcom.ifs25020springbootpostin.adapter.storage.LocalFileStorage;
import org.delcom.ifs25020springbootpostin.domain.repository.ICaptionRepository;
import org.delcom.ifs25020springbootpostin.domain.repository.ICeritaRepository;
import org.delcom.ifs25020springbootpostin.domain.repository.IUserRepository;
import org.delcom.ifs25020springbootpostin.domain.service.ICaptionAiService;
import org.delcom.ifs25020springbootpostin.domain.service.IFileStorage;
import org.delcom.ifs25020springbootpostin.domain.service.IPasswordHasher;
import org.delcom.ifs25020springbootpostin.framework.auth.PasswordHasher;
import org.delcom.ifs25020springbootpostin.usecase.AuthUseCase;
import org.delcom.ifs25020springbootpostin.usecase.CaptionUseCase;
import org.delcom.ifs25020springbootpostin.usecase.CeritaUseCase;
import org.delcom.ifs25020springbootpostin.usecase.DashboardUseCase;
import org.delcom.ifs25020springbootpostin.usecase.GenerateCaptionUseCase;
import org.delcom.ifs25020springbootpostin.usecase.SeedUseCase;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.JdbcTemplate;

/** Composition root: satu-satunya tempat semua layer dirangkai menjadi bean. */
@Configuration
public class AppConfig {

    private static final Logger log = LoggerFactory.getLogger(AppConfig.class);

    /** initMethod: setelah dibuat, Spring langsung memanggil initialize() untuk membuat tabel. */
    @Bean(initMethod = "initialize")
    public SchemaInitializer schemaInitializer(JdbcTemplate jdbcTemplate) {
        return new SchemaInitializer(jdbcTemplate);
    }

    @Bean
    @DependsOn("schemaInitializer")
    public IUserRepository userRepository(JdbcTemplate jdbcTemplate) {
        return new JdbcUserRepository(jdbcTemplate);
    }

    @Bean
    @DependsOn("schemaInitializer")
    public ICeritaRepository ceritaRepository(JdbcTemplate jdbcTemplate) {
        return new JdbcCeritaRepository(jdbcTemplate);
    }

    @Bean
    @DependsOn("schemaInitializer")
    public ICaptionRepository captionRepository(JdbcTemplate jdbcTemplate) {
        return new JdbcCaptionRepository(jdbcTemplate);
    }

    @Bean
    public IPasswordHasher passwordHasher() {
        return new PasswordHasher();
    }

    @Bean
    public IFileStorage fileStorage(@Value("${postin.upload-dir:uploads}") String folder) {
        return new LocalFileStorage(Path.of(folder));
    }

    @Bean
    public ICaptionAiService captionAiService(
            @Value("${postin.openai.endpoint:}") String endpoint,
            @Value("${postin.openai.key:}") String key,
            @Value("${postin.openai.model:}") String model,
            @Value("${postin.openai.timeout-seconds:60}") int timeoutSeconds) {
        OpenAiCaptionService ai = new OpenAiCaptionService(endpoint, key, model, timeoutSeconds);
        if (ai.tersedia()) {
            log.info("Caption AI aktif (model {})", model);
        } else {
            log.warn("OPENAI_ENDPOINT / OPENAI_KEY / OPENAI_MODEL belum lengkap, fitur AI belum bisa dipakai");
        }
        return ai;
    }

    @Bean
    public AuthUseCase authUseCase(IUserRepository userRepository, IPasswordHasher passwordHasher) {
        return new AuthUseCase(userRepository, passwordHasher);
    }

    @Bean
    public CeritaUseCase ceritaUseCase(ICeritaRepository ceritaRepository,
                                       ICaptionRepository captionRepository, IFileStorage fileStorage) {
        return new CeritaUseCase(ceritaRepository, captionRepository, fileStorage);
    }

    @Bean
    public CaptionUseCase captionUseCase(ICaptionRepository captionRepository,
                                         ICeritaRepository ceritaRepository) {
        return new CaptionUseCase(captionRepository, ceritaRepository);
    }

    @Bean
    public GenerateCaptionUseCase generateCaptionUseCase(CeritaUseCase ceritaUseCase,
                                                         ICaptionRepository captionRepository,
                                                         ICaptionAiService captionAiService) {
        return new GenerateCaptionUseCase(ceritaUseCase, captionRepository, captionAiService);
    }

    @Bean
    public DashboardUseCase dashboardUseCase(ICeritaRepository ceritaRepository,
                                             ICaptionRepository captionRepository) {
        return new DashboardUseCase(ceritaRepository, captionRepository);
    }

    @Bean
    public SeedUseCase seedUseCase(AuthUseCase authUseCase, CeritaUseCase ceritaUseCase) {
        return new SeedUseCase(authUseCase, ceritaUseCase);
    }

    @Bean
    public CeritaPresenter ceritaPresenter() {
        return new CeritaPresenter();
    }

    /** Saat aplikasi start: buat akun admin dari ROOT_* kalau belum ada. */
    @Bean
    public ApplicationRunner seedRunner(SeedUseCase seedUseCase,
                                        @Value("${postin.root.username:admin}") String username,
                                        @Value("${postin.root.name:Administrator}") String nama,
                                        @Value("${postin.root.password:}") String password) {
        return args -> {
            if (password.isBlank()) {
                log.warn("ROOT_PASSWORD kosong, akun admin tidak dibuat");
            } else if (seedUseCase.seed(username, nama, password)) {
                log.info("Akun admin '{}' dan data contoh dibuat", username);
            }
        };
    }
}
