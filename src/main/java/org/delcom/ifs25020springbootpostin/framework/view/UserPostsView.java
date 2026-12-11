package org.delcom.ifs25020springbootpostin.framework.view;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25020springbootpostin.adapter.presenter.CeritaPresenter;
import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import org.delcom.ifs25020springbootpostin.domain.entity.User;
import org.delcom.ifs25020springbootpostin.usecase.AuthUseCase;
import org.delcom.ifs25020springbootpostin.usecase.CaptionUseCase;
import org.delcom.ifs25020springbootpostin.usecase.CeritaUseCase;
import java.util.List;

/** Halaman admin: melihat cerita dan caption milik pengguna lain (baca-saja). */
@Route(value = "user-posts/:userId?", layout = MainLayout.class)
@PageTitle("PostIn - Postingan Pengguna")
public class UserPostsView extends Div implements BeforeEnterObserver {

    private final AuthUseCase authUseCase;
    private final CeritaUseCase ceritaUseCase;
    private final CaptionUseCase captionUseCase;
    private final CeritaPresenter presenter;

    private final Select<User> pilihPengguna = new Select<>();
    private final Div isi = new Div();
    private Long idDariUrl;
    private boolean dibangun;

    public UserPostsView(AuthUseCase authUseCase, CeritaUseCase ceritaUseCase,
                         CaptionUseCase captionUseCase, CeritaPresenter presenter) {
        this.authUseCase = authUseCase;
        this.ceritaUseCase = ceritaUseCase;
        this.captionUseCase = captionUseCase;
        this.presenter = presenter;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        idDariUrl = event.getRouteParameters().get("userId").map(UserPostsView::ke).orElse(null);
    }

    private static Long ke(String teks) {
        try {
            return Long.valueOf(teks);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        if (dibangun) {
            return;
        }
        dibangun = true;
        addClassName("ck-page");

        List<User> semua = authUseCase.daftarPengguna();
        pilihPengguna.setLabel("Pilih pengguna");
        pilihPengguna.setItems(semua);
        pilihPengguna.setItemLabelGenerator(u -> u.getNamaLengkap() + " (" + u.getUsername() + ")");
        pilihPengguna.setWidth("360px");
        pilihPengguna.addValueChangeListener(e -> gambar(e.getValue()));
        semua.stream().filter(u -> u.getId().equals(idDariUrl)).findFirst()
                .ifPresent(pilihPengguna::setValue);

        Paragraph info = new Paragraph("Tampilan baca-saja. Admin tidak bisa mengubah data pengguna lain.");
        info.addClassName("ck-sub");
        Div kartu = new Div(new H2("Postingan pengguna"), info, pilihPengguna);
        kartu.addClassName("ck-card");
        add(kartu, isi);
    }

    private void gambar(User pengguna) {
        isi.removeAll();
        if (pengguna == null) {
            return;
        }
        List<Cerita> daftar = ceritaUseCase.listByUser(pengguna.getId());
        if (daftar.isEmpty()) {
            Div kosong = new Div(new H3("Belum ada cerita"));
            kosong.addClassName("ck-empty");
            isi.add(kosong);
            return;
        }
        for (Cerita cerita : daftar) {
            Div kartu = new Div();
            kartu.addClassNames("ck-card", "ck-main");
            kartu.add(new H3(presenter.judul(cerita)));
            List<Caption> captions = captionUseCase.listByCerita(cerita.getId());
            Paragraph meta = new Paragraph(presenter.meta(cerita, captions.size()));
            meta.addClassName("ck-sub");
            kartu.add(meta);
            if (cerita.getGambarPath() != null) {
                Image gambar = new Image(cerita.getGambarPath(), "Gambar cerita");
                gambar.addClassName("ck-thumb-besar");
                gambar.addClickListener(e ->
                        new ImagePreviewDialog(cerita.getGambarPath(), "Gambar cerita").open());
                kartu.add(gambar);
            }
            Div cerit = new Div(new Span(cerita.getIsi()));
            cerit.addClassName("ck-story");
            kartu.add(cerit);
            for (Caption c : captions) {
                kartu.add(KartuCaption.buat(c, presenter, pengguna.getNamaLengkap(), null));
            }
            isi.add(kartu);
        }
    }
}
