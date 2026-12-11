package org.delcom.ifs25020springbootpostin.framework.view;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteParameters;
import org.delcom.ifs25020springbootpostin.domain.entity.User;
import org.delcom.ifs25020springbootpostin.usecase.AuthUseCase;

/** Halaman admin: daftar semua pengguna. */
@Route(value = "users", layout = MainLayout.class)
@PageTitle("PostIn - Pengguna")
public class UsersView extends Div {

    private final AuthUseCase authUseCase;
    private final Grid<User> grid = new Grid<>();
    private boolean dibangun;

    public UsersView(AuthUseCase authUseCase) {
        this.authUseCase = authUseCase;
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        if (dibangun) {
            return;
        }
        dibangun = true;
        addClassName("ck-page");

        grid.addComponentColumn(u -> {
            Div kotak = new Div();
            if (u.getFotoPath() != null) {
                Image foto = new Image(u.getFotoPath(), "Foto " + u.getNamaLengkap());
                foto.addClassName("ck-thumb");
                kotak.add(foto);
            }
            return kotak;
        }).setHeader("Foto").setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(User::getUsername).setHeader("Username");
        grid.addColumn(User::getNamaLengkap).setHeader("Nama lengkap");
        grid.addColumn(u -> u.getRole().name()).setHeader("Role").setAutoWidth(true);
        grid.addComponentColumn(u -> {
            Button lihat = new Button("Lihat postingan", e -> UI.getCurrent().navigate(
                    UserPostsView.class, new RouteParameters("userId", String.valueOf(u.getId()))));
            lihat.addThemeVariants(ButtonVariant.LUMO_SMALL);
            return lihat;
        }).setHeader("Aksi").setAutoWidth(true).setFlexGrow(0);
        grid.setItems(authUseCase.daftarPengguna());
        grid.setAllRowsVisible(true);

        Div kartu = new Div(new H2("Daftar pengguna"), grid);
        kartu.addClassName("ck-card");
        add(kartu);
    }
}
