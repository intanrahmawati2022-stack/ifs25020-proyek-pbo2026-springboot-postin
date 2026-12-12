package org.delcom.ifs25020springbootpostin;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;

import com.vaadin.flow.server.AppShellSettings;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

/** Menguji App tanpa benar-benar menyalakan server (SpringApplication di-mock). */
class AppMainTest {

    @Test
    void main_menjalankanSpringApplication() {
        String[] args = {"--contoh=1"};
        try (MockedStatic<SpringApplication> spring = mockStatic(SpringApplication.class)) {
            App.main(args);
            spring.verify(() -> SpringApplication.run(App.class, args));
        }
    }

    @Test
    void configurePage_memasangFavicon() {
        AppShellSettings settings = mock(AppShellSettings.class);

        new App().configurePage(settings);

        verify(settings).addFavIcon("icon", "icons/postin.svg", "any");
    }
}
