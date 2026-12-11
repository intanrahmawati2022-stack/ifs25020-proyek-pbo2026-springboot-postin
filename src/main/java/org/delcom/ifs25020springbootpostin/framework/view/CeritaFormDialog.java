package org.delcom.ifs25020springbootpostin.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.streams.UploadHandler;
import org.delcom.ifs25020springbootpostin.domain.entity.Bahasa;
import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import org.delcom.ifs25020springbootpostin.domain.entity.JenisPostingan;
import org.delcom.ifs25020springbootpostin.domain.entity.Nada;
import org.delcom.ifs25020springbootpostin.domain.exception.DomainException;
import org.delcom.ifs25020springbootpostin.domain.service.IFileStorage;
import org.delcom.ifs25020springbootpostin.usecase.CeritaUseCase;
import java.util.function.Consumer;

/** Dialog tambah atau ubah cerita, termasuk unggah gambar pendukung. */
public class CeritaFormDialog extends Dialog {

    private final CeritaUseCase ceritaUseCase;
    private final IFileStorage storage;
    private final Long userId;
    private final Cerita diubah;
    private final Consumer<Cerita> setelahSimpan;
    private final UI ui;

    private final TextArea isi = new TextArea("Ceritakan apa adanya");
    private final Select<String> jenis = new Select<>();
    private final Select<String> nada = new Select<>();
    private final Select<String> bahasa = new Select<>();
    private final Div areaGambar = new Div();
    private final Span infoUnggah = new Span();

    private String gambarSekarang;
    private byte[] gambarBaru;
    private String namaGambarBaru;

    /** diubah null berarti cerita baru. */
    public CeritaFormDialog(CeritaUseCase ceritaUseCase, IFileStorage storage, Long userId,
                            Cerita diubah, Consumer<Cerita> setelahSimpan) {
        this.ceritaUseCase = ceritaUseCase;
        this.storage = storage;
        this.userId = userId;
        this.diubah = diubah;
        this.setelahSimpan = setelahSimpan;
        this.ui = UI.getCurrent();
        this.gambarSekarang = diubah == null ? null : diubah.getGambarPath();

        setHeaderTitle(diubah == null ? "Tambah cerita" : "Ubah cerita");
        setWidth("520px");

        isi.setId("cerita-isi");
        isi.setWidthFull();
        isi.setMinHeight("140px");
        isi.setMaxLength(1500);
        isi.setHelperText("Tulis seperti bercerita ke teman, AI yang merapikan (min. 10 karakter).");

        jenis.setLabel("Jenis postingan");
        jenis.setItems(JenisPostingan.ALL);
        nada.setLabel("Nada");
        nada.setItems(Nada.ALL);
        bahasa.setLabel("Bahasa");
        bahasa.setItems(Bahasa.ALL);
        jenis.setWidthFull();
        nada.setWidthFull();
        bahasa.setWidthFull();

        if (diubah == null) {
            jenis.setValue(JenisPostingan.PROYEK);
            nada.setValue(Nada.PROFESIONAL);
            bahasa.setValue(Bahasa.INDONESIA);
        } else {
            isi.setValue(diubah.getIsi());
            jenis.setValue(diubah.getJenis());
            nada.setValue(diubah.getNada());
            bahasa.setValue(diubah.getBahasa());
        }

        Upload unggah = new Upload(UploadHandler.inMemory((metadata, data) -> {
            gambarBaru = data;
            namaGambarBaru = metadata.fileName();
            if (ui != null) {
                ui.access(() -> infoUnggah.setText("Siap diunggah: " + namaGambarBaru));
            }
        }));
        unggah.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        unggah.setMaxFiles(1);
        unggah.setMaxFileSize(LimitUnggah.MAKS_BYTE);
        unggah.setDropAllowed(true);
        unggah.setId("cerita-upload");

        areaGambar.addClassName("ck-upload-area");
        gambarLama();

        Div form = new Div(isi, jenis, nada, bahasa, new Span("Gambar pendukung (opsional, maks 2 MB)"),
                areaGambar, unggah, infoUnggah);
        form.addClassName("ck-form");
        add(form);

        Button batal = new Button("Batal", e -> close());
        Button simpan = new Button("Simpan", e -> simpan());
        simpan.setId("cerita-simpan");
        simpan.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        getFooter().add(batal, simpan);
    }

    private void gambarLama() {
        areaGambar.removeAll();
        if (gambarSekarang != null) {
            Image gambar = new Image(gambarSekarang, "Gambar cerita");
            gambar.addClassName("ck-thumb-besar");
            Button lepas = new Button("Hapus gambar", e -> {
                gambarSekarang = null;
                gambarLama();
            });
            lepas.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY,
                    ButtonVariant.LUMO_SMALL);
            areaGambar.add(gambar, lepas);
        }
    }

    private void simpan() {
        String alamatBaru = null;
        try {
            String alamat = gambarSekarang;
            if (gambarBaru != null) {
                alamatBaru = storage.save(namaGambarBaru, gambarBaru);
                alamat = alamatBaru;
            }
            Cerita hasil = diubah == null
                    ? ceritaUseCase.create(userId, jenis.getValue(), nada.getValue(),
                            bahasa.getValue(), isi.getValue(), alamat)
                    : ceritaUseCase.update(userId, diubah.getId(), jenis.getValue(), nada.getValue(),
                            bahasa.getValue(), isi.getValue(), alamat);
            close();
            Tampilan.sukses("Cerita tersimpan");
            setelahSimpan.accept(hasil);
        } catch (DomainException e) {
            if (alamatBaru != null) {
                storage.delete(alamatBaru); // jangan tinggalkan file yatim kalau data ditolak
            }
            Tampilan.error(e.getMessage());
        }
    }
}
