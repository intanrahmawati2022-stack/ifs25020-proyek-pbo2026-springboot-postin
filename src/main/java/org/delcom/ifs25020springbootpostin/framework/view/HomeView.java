package org.delcom.ifs25020springbootpostin.framework.view;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25020springbootpostin.adapter.presenter.CeritaPresenter;
import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import org.delcom.ifs25020springbootpostin.domain.entity.JenisPostingan;
import org.delcom.ifs25020springbootpostin.domain.entity.Ringkasan;
import org.delcom.ifs25020springbootpostin.domain.entity.UrutCerita;
import org.delcom.ifs25020springbootpostin.domain.exception.DomainException;
import org.delcom.ifs25020springbootpostin.domain.service.IFileStorage;
import org.delcom.ifs25020springbootpostin.framework.auth.AuthSession;
import org.delcom.ifs25020springbootpostin.usecase.AuthUseCase;
import org.delcom.ifs25020springbootpostin.usecase.CaptionUseCase;
import org.delcom.ifs25020springbootpostin.usecase.CeritaUseCase;
import org.delcom.ifs25020springbootpostin.usecase.DashboardUseCase;
import org.delcom.ifs25020springbootpostin.usecase.GenerateCaptionUseCase;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Dashboard: kartu ringkasan, tabel cerita (cari, filter, urut), dan daftar caption cerita terpilih. */
@Route(value = "", layout = MainLayout.class)
@PageTitle("PostIn - Dashboard")
public class HomeView extends Div {

    private static final String SEMUA = "Semua";

    private final CeritaUseCase ceritaUseCase;
    private final CaptionUseCase captionUseCase;
    private final GenerateCaptionUseCase generateUseCase;
    private final DashboardUseCase dashboardUseCase;
    private final AuthUseCase authUseCase;
    private final IFileStorage storage;
    private final CeritaPresenter presenter;

    private final Div ringkasanBox = new Div();
    private final TextField cari = new TextField();
    private final Select<String> filterJenis = new Select<>();
    private final Select<UrutCerita> urut = new Select<>();
    private final Grid<Cerita> grid = new Grid<>();
    private final Div kosongBox = new Div();
    private final Div detailBox = new Div();

    private Long userId;
    private Long aktifId;
    private boolean dibangun;

    public HomeView(CeritaUseCase ceritaUseCase, CaptionUseCase captionUseCase,
                    GenerateCaptionUseCase generateUseCase, DashboardUseCase dashboardUseCase,
                    AuthUseCase authUseCase, IFileStorage storage, CeritaPresenter presenter) {
        this.ceritaUseCase = ceritaUseCase;
        this.captionUseCase = captionUseCase;
        this.generateUseCase = generateUseCase;
        this.dashboardUseCase = dashboardUseCase;
        this.authUseCase = authUseCase;
        this.storage = storage;
        this.presenter = presenter;
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        if (dibangun) {
            return;
        }
        dibangun = true;
        userId = AuthSession.userId();
        addClassName("ck-page");

        add(buatHero(), ringkasanBox, buatToolbar(), buatKartuTabel(), detailBox);
        segarkan();
    }

    // ---------------------------------------------------------------- tampilan awal

    private Div buatHero() {
        Div hero = new Div();
        hero.addClassName("ck-hero");
        hero.add(new com.vaadin.flow.component.html.H1("Dashboard"));
        hero.add(new Paragraph("Ceritakan apa yang baru kamu kerjakan, biar AI yang menuliskannya "
                + "jadi caption LinkedIn yang rapi."));
        Span mode = new Span(generateUseCase.aiTersedia() ? "✨ AI aktif" : "📴 AI belum diatur");
        mode.addClassName("ck-badge-mode");
        hero.add(mode);
        return hero;
    }

    private Div buatToolbar() {
        cari.setPlaceholder("Cari isi cerita…");
        cari.setClearButtonVisible(true);
        cari.setValueChangeMode(ValueChangeMode.LAZY);
        cari.setId("cari-cerita");
        cari.addValueChangeListener(e -> segarkanTabel());

        List<String> jenis = new ArrayList<>();
        jenis.add(SEMUA);
        jenis.addAll(JenisPostingan.ALL);
        filterJenis.setItems(jenis);
        filterJenis.setValue(SEMUA);
        filterJenis.setId("filter-jenis");
        filterJenis.addValueChangeListener(e -> segarkanTabel());

        urut.setItems(UrutCerita.values());
        urut.setItemLabelGenerator(UrutCerita::getLabel);
        urut.setValue(UrutCerita.TERBARU);
        urut.setId("urut-cerita");
        urut.addValueChangeListener(e -> segarkanTabel());

        Button tambah = new Button("＋ Tambah cerita", e ->
                new CeritaFormDialog(ceritaUseCase, storage, userId, null, baru -> {
                    aktifId = baru.getId();
                    segarkan();
                }).open());
        tambah.setId("tambah-cerita");
        tambah.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Div toolbar = new Div(cari, filterJenis, urut, tambah);
        toolbar.addClassName("ck-toolbar");
        return toolbar;
    }

    private Div buatKartuTabel() {
        grid.addComponentColumn(this::thumbnail).setHeader("Gambar").setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(presenter::judul).setHeader("Cerita").setFlexGrow(3);
        grid.addColumn(Cerita::getJenis).setHeader("Jenis").setAutoWidth(true);
        grid.addColumn(Cerita::getNada).setHeader("Nada").setAutoWidth(true);
        grid.addColumn(c -> captionUseCase.listByCerita(c.getId()).size())
                .setHeader("Caption").setAutoWidth(true);
        grid.addColumn(c -> presenter.tanggal(c.getDibuat())).setHeader("Dibuat").setAutoWidth(true);
        grid.addComponentColumn(this::aksiBaris).setHeader("Aksi").setAutoWidth(true).setFlexGrow(0);
        grid.setAllRowsVisible(true);

        kosongBox.addClassName("ck-empty");
        Div card = new Div(new H2("Ceritamu"), grid, kosongBox);
        card.addClassName("ck-card");
        return card;
    }

    private Div thumbnail(Cerita cerita) {
        Div kotak = new Div();
        if (cerita.getGambarPath() != null) {
            Image gambar = new Image(cerita.getGambarPath(), "Gambar cerita");
            gambar.addClassName("ck-thumb");
            gambar.addClickListener(e ->
                    new ImagePreviewDialog(cerita.getGambarPath(), "Gambar cerita").open());
            kotak.add(gambar);
        }
        return kotak;
    }

    private Div aksiBaris(Cerita cerita) {
        Button buka = new Button("Caption", e -> pilih(cerita.getId()));
        buka.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
        Button ubah = new Button("Ubah", e ->
                new CeritaFormDialog(ceritaUseCase, storage, userId, cerita, hasil -> segarkan()).open());
        ubah.addThemeVariants(ButtonVariant.LUMO_SMALL);
        Button hapus = new Button("Hapus", e -> konfirmasiHapusCerita(cerita));
        hapus.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY,
                ButtonVariant.LUMO_SMALL);
        Div aksi = new Div(buka, ubah, hapus);
        aksi.addClassName("ck-actions");
        return aksi;
    }

    // ---------------------------------------------------------------- aksi

    private void pilih(Long id) {
        aktifId = id;
        gambarDetail();
    }

    private void konfirmasiHapusCerita(Cerita cerita) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Hapus cerita ini?");
        dialog.setText("Semua caption dan gambar dari cerita ini ikut terhapus dan tidak bisa dikembalikan.");
        dialog.setCancelable(true);
        dialog.setCancelText("Batal");
        dialog.setConfirmText("Hapus");
        dialog.setConfirmButtonTheme("error primary");
        dialog.addConfirmListener(e -> {
            try {
                ceritaUseCase.delete(userId, cerita.getId());
                if (cerita.getId().equals(aktifId)) {
                    aktifId = null;
                }
            } catch (DomainException ex) {
                Tampilan.error(ex.getMessage());
            }
            segarkan();
        });
        dialog.open();
    }

    private void konfirmasiHapusCaption(Caption caption) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Hapus caption ini?");
        dialog.setText("Caption \"" + caption.getLabel() + "\" akan dihapus.");
        dialog.setCancelable(true);
        dialog.setCancelText("Batal");
        dialog.setConfirmText("Hapus");
        dialog.setConfirmButtonTheme("error primary");
        dialog.addConfirmListener(e -> {
            try {
                captionUseCase.delete(userId, caption.getId());
            } catch (DomainException ex) {
                Tampilan.error(ex.getMessage());
            }
            segarkan();
        });
        dialog.open();
    }

    private void salin(Caption caption) {
        UI ui = UI.getCurrent();
        if (ui != null) {
            ui.getPage().executeJs("navigator.clipboard.writeText($0)", presenter.teksSalin(caption));
        }
        Tampilan.sukses("Caption tersalin. Tinggal tempel di LinkedIn.");
    }

    private void ubahFavorit(Caption caption, boolean nilai) {
        try {
            captionUseCase.setFavorit(userId, caption.getId(), nilai);
        } catch (DomainException e) {
            Tampilan.error(e.getMessage());
        }
        segarkan();
    }

    // ---------------------------------------------------------------- menggambar ulang

    private void segarkan() {
        gambarRingkasan();
        segarkanTabel();
        gambarDetail();
    }

    private void gambarRingkasan() {
        Ringkasan r = dashboardUseCase.ringkasan(userId);
        ringkasanBox.removeAll();
        ringkasanBox.addClassName("ck-stats");
        ringkasanBox.add(kartuAngka("Total cerita", r.totalCerita()),
                kartuAngka("Total caption", r.totalCaption()),
                kartuAngka("Caption favorit", r.totalFavorit()),
                kartuAngka("Rata-rata skor", r.rataRataSkor()),
                kartuAngka("Cerita tanpa caption", r.ceritaTanpaCaption()));
    }

    private Div kartuAngka(String label, int nilai) {
        Span angka = new Span(String.valueOf(nilai));
        angka.addClassName("ck-stat-value");
        Span teks = new Span(label);
        teks.addClassName("ck-stat-label");
        Div kartu = new Div(angka, teks);
        kartu.addClassName("ck-stat");
        return kartu;
    }

    private void segarkanTabel() {
        List<Cerita> daftar = ceritaUseCase.search(userId, cari.getValue(), filterJenis.getValue(),
                urut.getValue());
        grid.setItems(daftar);
        grid.setVisible(!daftar.isEmpty());
        kosongBox.removeAll();
        if (daftar.isEmpty()) {
            kosongBox.add(new Paragraph("Belum ada cerita yang cocok. Klik \"Tambah cerita\" untuk memulai."));
        }
    }

    private void gambarDetail() {
        detailBox.removeAll();
        if (aktifId == null) {
            return;
        }
        Cerita aktif;
        try {
            aktif = ceritaUseCase.getMilik(userId, aktifId);
        } catch (DomainException e) {
            aktifId = null;
            return;
        }
        detailBox.addClassNames("ck-card", "ck-main");
        String nama = authUseCase.getById(userId).getNamaLengkap();

        Div judul = new Div(new H2(presenter.ikon(aktif.getJenis()) + " " + aktif.getJenis()));
        Paragraph meta = new Paragraph(aktif.getNada() + " • " + aktif.getBahasa());
        meta.addClassName("ck-sub");
        judul.add(meta);

        Button ai = new Button("✨ Generate dengan AI", e ->
                new GenerateAiDialog(generateUseCase, presenter, userId, aktif, nama,
                        this::segarkan).open());
        ai.setId("generate-ai");
        ai.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
        Button manual = new Button("＋ Caption manual", e ->
                new CaptionFormDialog(captionUseCase, userId, aktif.getId(), null,
                        this::segarkan).open());
        manual.addThemeVariants(ButtonVariant.LUMO_SMALL);
        Div aksi = new Div(ai, manual);
        aksi.addClassName("ck-actions");
        Div kepala = new Div(judul, aksi);
        kepala.addClassName("ck-detail-head");
        detailBox.add(kepala);

        Div cerita = new Div(new Span(aktif.getIsi()));
        cerita.addClassName("ck-story");
        detailBox.add(cerita);

        List<Caption> captions = captionUseCase.listByCerita(aktif.getId()).stream()
                .sorted(Comparator.comparing(Caption::isFavorit).reversed())
                .toList();
        if (captions.isEmpty()) {
            Div kosong = new Div(new H3("Belum ada caption"),
                    new Paragraph("Klik \"Generate dengan AI\" atau tambahkan caption manual."));
            kosong.addClassName("ck-empty");
            detailBox.add(kosong);
            return;
        }
        for (Caption c : captions) {
            detailBox.add(KartuCaption.buat(c, presenter, nama, aksiCaption(c)));
        }
    }

    private Div aksiCaption(Caption c) {
        Button tombolSalin = new Button("📋 Salin", e -> salin(c));
        tombolSalin.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
        Button favorit = new Button(c.isFavorit() ? "⭐ Favorit" : "☆ Favorit",
                e -> ubahFavorit(c, !c.isFavorit()));
        favorit.addThemeVariants(ButtonVariant.LUMO_SMALL);
        Button ubah = new Button("Ubah", e ->
                new CaptionFormDialog(captionUseCase, userId, c.getCeritaId(), c,
                        this::segarkan).open());
        ubah.addThemeVariants(ButtonVariant.LUMO_SMALL);
        Button hapus = new Button("✕", e -> konfirmasiHapusCaption(c));
        hapus.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_SMALL);
        hapus.getElement().setAttribute("aria-label", "Hapus caption " + c.getLabel());
        Div aksi = new Div(tombolSalin, favorit, ubah, hapus);
        aksi.addClassName("ck-caption-actions");
        return aksi;
    }
}
