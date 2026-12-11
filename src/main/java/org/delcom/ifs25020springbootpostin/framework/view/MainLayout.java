package org.delcom.ifs25020springbootpostin.framework.view;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.RouterLayout;
import com.vaadin.flow.router.RouterLink;
import org.delcom.ifs25020springbootpostin.domain.entity.User;
import org.delcom.ifs25020springbootpostin.framework.auth.AuthSession;
import org.delcom.ifs25020springbootpostin.usecase.AuthUseCase;

/** Kerangka halaman setelah login: menu, nama pengguna, dan tombol keluar. */
public class MainLayout extends Div implements RouterLayout {

    private final AuthUseCase authUseCase;
    private boolean dibangun;

    public MainLayout(AuthUseCase authUseCase) {
        this.authUseCase = authUseCase;
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        if (dibangun || !AuthSession.isLoggedIn()) {
            return;
        }
        dibangun = true;
        Tampilan.pasangCss(this);
        addClassName("ck-shell");

        User user = authUseCase.getById(AuthSession.userId());

        Div menu = new Div(new RouterLink("Dashboard", HomeView.class),
                new RouterLink("Profil", ProfileView.class));
        if (AuthSession.isAdmin()) {
            menu.add(new RouterLink("Pengguna", UsersView.class),
                    new RouterLink("Postingan Pengguna", UserPostsView.class));
        }
        menu.addClassName("ck-nav-links");

        Div kanan = new Div();
        kanan.addClassName("ck-nav-user");
        if (user.getFotoPath() != null) {
            Image foto = new Image(user.getFotoPath(), "Foto " + user.getNamaLengkap());
            foto.addClassName("ck-nav-foto");
            kanan.add(foto);
        }
        Span nama = new Span(user.getNamaLengkap() + (user.isAdmin() ? " (admin)" : ""));
        Button keluar = new Button("Keluar", e -> AuthSession.logout());
        keluar.setId("logout-button");
        keluar.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
        kanan.add(nama, keluar);

        Span merek = new Span("✍️ PostIn");
        merek.addClassName("ck-brand");
        Div bar = new Div(merek, menu, kanan);
        bar.addClassName("ck-nav");
        addComponentAsFirst(bar);
    }

}
