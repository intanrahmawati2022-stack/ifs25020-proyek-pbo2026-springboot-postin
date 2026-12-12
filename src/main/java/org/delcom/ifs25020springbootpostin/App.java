package org.delcom.ifs25020springbootpostin;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Meta;
import com.vaadin.flow.server.AppShellSettings;
import com.vaadin.flow.theme.lumo.Lumo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@Meta(name = "description", content = "PostIn: generator caption LinkedIn untuk mahasiswa dengan bantuan AI, lengkap dengan hashtag dan skor kualitas.")
@StyleSheet(Lumo.STYLESHEET)
public class App implements AppShellConfigurator {

    /** Ikon tab browser; file-nya dilayani statis dari /icons/** (publik). */
    @Override
    public void configurePage(AppShellSettings settings) {
        settings.addFavIcon("icon", "icons/postin.svg", "any");
    }

    public static void main(String[] args) {
        DotEnv.load();
        SpringApplication.run(App.class, args);
    }
}
