package org.delcom.ifs25020springbootpostin.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import org.delcom.ifs25020springbootpostin.adapter.presenter.CeritaPresenter;
import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import org.delcom.ifs25020springbootpostin.domain.exception.DomainException;
import org.delcom.ifs25020springbootpostin.usecase.GenerateCaptionUseCase;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Alur AI: arahan (prompt) -> ProgressBar saat AI bekerja -> pratinjau -> Terapkan (simpan).
 * AI dipanggil di thread lain supaya halaman tidak macet.
 */
public class GenerateAiDialog extends Dialog {

    private final GenerateCaptionUseCase generateUseCase;
    private final CeritaPresenter presenter;
    private final Long userId;
    private final Cerita cerita;
    private final String namaPengguna;
    private final Runnable setelahSimpan;
    private final UI ui;

    private final TextField arahan = new TextField("Arahan tambahan (opsional)");
    private final Button generate = new Button("✨ Generate");
    private final Button terapkan = new Button("Terapkan yang dipilih");
    private final ProgressBar progress = new ProgressBar();
    private final Paragraph status = new Paragraph();
    private final Div pratinjau = new Div();
    private final Map<Checkbox, Caption> pilihan = new LinkedHashMap<>();

    public GenerateAiDialog(GenerateCaptionUseCase generateUseCase, CeritaPresenter presenter,
                            Long userId, Cerita cerita, String namaPengguna, Runnable setelahSimpan) {
        this.generateUseCase = generateUseCase;
        this.presenter = presenter;
        this.userId = userId;
        this.cerita = cerita;
        this.namaPengguna = namaPengguna;
        this.setelahSimpan = setelahSimpan;
        this.ui = UI.getCurrent();

        setHeaderTitle("✨ Generate caption dengan AI");
        setWidth("640px");

        Paragraph ringkas = new Paragraph("Cerita: " + cerita.getRingkas());
        ringkas.addClassName("ck-sub");
        arahan.setWidthFull();
        arahan.setPlaceholder("contoh: tekankan pelajaran soal CI/CD, maksimal 3 paragraf");
        arahan.setId("ai-arahan");
        generate.setId("ai-generate");
        generate.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        generate.addClickListener(e -> mulai());
        progress.setIndeterminate(true);
        progress.setVisible(false);
        status.addClassName("ck-sub");
        pratinjau.addClassName("ck-preview");

        if (!generateUseCase.aiTersedia()) {
            status.setText("AI belum diatur. Isi OPENAI_ENDPOINT, OPENAI_KEY, dan OPENAI_MODEL di .env.");
            generate.setEnabled(false);
        }

        add(ringkas, arahan, generate, progress, status, pratinjau);

        Button tutup = new Button("Tutup", e -> close());
        terapkan.setId("ai-terapkan");
        terapkan.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        terapkan.setEnabled(false);
        terapkan.addClickListener(e -> terapkan());
        getFooter().add(tutup, terapkan);
    }

    private void mulai() {
        generate.setEnabled(false);
        terapkan.setEnabled(false);
        progress.setVisible(true);
        status.setText("AI lagi menulis captionmu…");
        pratinjau.removeAll();
        pilihan.clear();
        ui.setPollInterval(500);

        String arahanTeks = arahan.getValue();
        CompletableFuture
                .supplyAsync(() -> generateUseCase.preview(userId, cerita.getId(), arahanTeks))
                .whenComplete((hasil, error) -> ui.access(() -> {
                    ui.setPollInterval(-1);
                    progress.setVisible(false);
                    generate.setEnabled(true);
                    if (error != null) {
                        Throwable sebab = error.getCause() != null ? error.getCause() : error;
                        status.setText("Gagal: " + sebab.getMessage());
                        Tampilan.error("Gagal meminta caption: " + sebab.getMessage());
                    } else {
                        tampilkan(hasil);
                    }
                }));
    }

    private void tampilkan(List<Caption> hasil) {
        status.setText(hasil.size() + " caption siap. Pilih yang mau disimpan lalu klik Terapkan.");
        for (Caption c : hasil) {
            Checkbox pilih = new Checkbox("Simpan", true);
            pilihan.put(pilih, c);
            Div aksi = new Div(pilih);
            aksi.addClassName("ck-caption-actions");
            pratinjau.add(KartuCaption.buat(c, presenter, namaPengguna, aksi));
        }
        terapkan.setEnabled(true);
    }

    private void terapkan() {
        List<Caption> terpilih = new ArrayList<>();
        pilihan.forEach((kotak, caption) -> {
            if (Boolean.TRUE.equals(kotak.getValue())) {
                terpilih.add(caption);
            }
        });
        try {
            List<Caption> tersimpan = generateUseCase.simpan(userId, cerita.getId(), terpilih);
            close();
            Tampilan.sukses(tersimpan.size() + " caption disimpan");
            setelahSimpan.run();
        } catch (DomainException e) {
            Tampilan.error(e.getMessage());
        }
    }
}
