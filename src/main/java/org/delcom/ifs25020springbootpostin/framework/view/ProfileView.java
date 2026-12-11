package org.delcom.ifs25020springbootpostin.framework.view;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.UploadHandler;
import org.delcom.ifs25020springbootpostin.domain.entity.User;
import org.delcom.ifs25020springbootpostin.domain.exception.DomainException;
import org.delcom.ifs25020springbootpostin.domain.service.IFileStorage;
import org.delcom.ifs25020springbootpostin.framework.auth.AuthSession;
import org.delcom.ifs25020springbootpostin.usecase.AuthUseCase;

/** Profil: ubah nama, password (opsional), dan foto. */
@Route(value = "profile", layout = MainLayout.class)
@PageTitle("PostIn - Profil")
public class ProfileView extends Div {

    private final AuthUseCase authUseCase;
    private final IFileStorage storage;

    private final TextField nama = new TextField("Nama lengkap");
    private final PasswordField passwordBaru = new PasswordField("Password baru (kosongkan kalau tidak diganti)");
    private final Div areaFoto = new Div();
    private final Span infoUnggah = new Span();

    private byte[] fotoBaru;
    private String namaFotoBaru;
    private boolean dibangun;

    public ProfileView(AuthUseCase authUseCase, IFileStorage storage) {
        this.authUseCase = authUseCase;
        this.storage = storage;
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        if (dibangun) {
            return;
        }
        dibangun = true;
        addClassName("ck-page");
        UI ui = UI.getCurrent();
        User user = authUseCase.getById(AuthSession.userId());

        nama.setValue(user.getNamaLengkap());
        nama.setWidthFull();
        nama.setId("profil-nama");
        passwordBaru.setWidthFull();
        passwordBaru.setHelperText("Minimal " + User.MIN_PASSWORD + " karakter bila diisi");
        passwordBaru.setId("profil-password");
        gambarFoto(user);

        Upload unggah = new Upload(UploadHandler.inMemory((metadata, data) -> {
            fotoBaru = data;
            namaFotoBaru = metadata.fileName();
            ui.access(() -> infoUnggah.setText("Siap diunggah: " + namaFotoBaru));
        }));
        unggah.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        unggah.setMaxFiles(1);
        unggah.setMaxFileSize(LimitUnggah.MAKS_BYTE);
        unggah.setId("profil-upload");

        Button simpan = new Button("Simpan profil", e -> simpan());
        simpan.setId("profil-simpan");
        simpan.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Div form = new Div(nama, passwordBaru, new Span("Foto profil (maks 2 MB)"), areaFoto,
                unggah, infoUnggah, simpan);
        form.addClassName("ck-form");
        Div kartu = new Div(new H2("Profil"), form);
        kartu.addClassName("ck-card");
        kartu.addClassName("ck-narrow");
        add(kartu);
    }

    private void gambarFoto(User user) {
        areaFoto.removeAll();
        if (user.getFotoPath() != null) {
            Image foto = new Image(user.getFotoPath(), "Foto profil");
            foto.addClassName("ck-thumb-besar");
            areaFoto.add(foto);
        }
    }

    private void simpan() {
        String alamatBaru = null;
        try {
            if (fotoBaru != null) {
                alamatBaru = storage.save(namaFotoBaru, fotoBaru);
            }
            User lama = authUseCase.getById(AuthSession.userId());
            User hasil = authUseCase.ubahProfil(lama.getId(), nama.getValue(),
                    passwordBaru.getValue(), alamatBaru);
            if (alamatBaru != null) {
                storage.delete(lama.getFotoPath());
            }
            passwordBaru.clear();
            fotoBaru = null;
            infoUnggah.setText("");
            gambarFoto(hasil);
            Tampilan.sukses("Profil diperbarui");
        } catch (DomainException e) {
            if (alamatBaru != null) {
                storage.delete(alamatBaru);
            }
            Tampilan.error(e.getMessage());
        }
    }
}
