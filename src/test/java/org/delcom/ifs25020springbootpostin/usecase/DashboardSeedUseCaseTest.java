package org.delcom.ifs25020springbootpostin.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25020springbootpostin.adapter.repository.InMemoryCaptionRepository;
import org.delcom.ifs25020springbootpostin.adapter.repository.InMemoryCeritaRepository;
import org.delcom.ifs25020springbootpostin.adapter.repository.InMemoryUserRepository;
import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import org.delcom.ifs25020springbootpostin.domain.entity.Ringkasan;
import org.delcom.ifs25020springbootpostin.domain.entity.User;
import org.delcom.ifs25020springbootpostin.support.FakeHasher;
import org.delcom.ifs25020springbootpostin.support.FakeStorage;
import org.junit.jupiter.api.Test;

class DashboardSeedUseCaseTest {

    @Test
    void ringkasan_kosong() {
        DashboardUseCase uc = new DashboardUseCase(new InMemoryCeritaRepository(), new InMemoryCaptionRepository());
        assertEquals(new Ringkasan(0, 0, 0, 0, 0), uc.ringkasan(1L));
    }

    @Test
    void ringkasan_menghitungSemua() {
        InMemoryCeritaRepository ceritaRepo = new InMemoryCeritaRepository();
        InMemoryCaptionRepository captionRepo = new InMemoryCaptionRepository();
        Long a = ceritaRepo.save(Cerita.create(1L, "Proyek", "Santai", "Indonesia", "Cerita pertama saya", null)).getId();
        ceritaRepo.save(Cerita.create(1L, "Lomba", "Santai", "Indonesia", "Cerita kedua saya ya", null));
        ceritaRepo.save(Cerita.create(2L, "Lomba", "Santai", "Indonesia", "Cerita orang lain", null));
        Caption c1 = captionRepo.save(Caption.create(a, "A", "isi caption pendek", ""));
        c1.setFavorit(true);
        captionRepo.save(c1);
        captionRepo.save(Caption.create(a, "B", "isi lain yang pendek", ""));

        Ringkasan r = new DashboardUseCase(ceritaRepo, captionRepo).ringkasan(1L);

        assertEquals(2, r.totalCerita());
        assertEquals(2, r.totalCaption());
        assertEquals(1, r.totalFavorit());
        assertEquals(1, r.ceritaTanpaCaption());
        assertTrue(r.rataRataSkor() >= 0 && r.rataRataSkor() <= 100);
    }

    @Test
    void seed_membuatAdminDanCeritaContohSekali() {
        InMemoryUserRepository users = new InMemoryUserRepository();
        InMemoryCeritaRepository ceritaRepo = new InMemoryCeritaRepository();
        AuthUseCase auth = new AuthUseCase(users, new FakeHasher());
        CeritaUseCase cerita = new CeritaUseCase(ceritaRepo, new InMemoryCaptionRepository(), new FakeStorage());
        SeedUseCase seed = new SeedUseCase(auth, cerita);

        assertTrue(seed.seed("admin", "Administrator", "adminpass1"));
        assertFalse(seed.seed("admin", "Administrator", "adminpass1"));

        User admin = auth.login("admin", "adminpass1");
        assertTrue(admin.isAdmin());
        assertEquals(5, cerita.listByUser(admin.getId()).size());
    }
}
