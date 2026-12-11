package org.delcom.ifs25020springbootpostin.framework.view;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import org.delcom.ifs25020springbootpostin.domain.entity.User;
import org.delcom.ifs25020springbootpostin.domain.exception.DomainException;
import org.delcom.ifs25020springbootpostin.usecase.AuthUseCase;

@Route("register")
@PageTitle("PostIn - Daftar")
public class RegisterView extends Div {

    private final AuthUseCase authUseCase;
    private final TextField username = new TextField("Username");
    private final TextField namaLengkap = new TextField("Nama lengkap");
    private final PasswordField password = new PasswordField("Password");
    private final Button submit = new Button("Daftar");
    private final ProgressBar progress = new ProgressBar();
    private boolean dibangun;

    public RegisterView(AuthUseCase authUseCase) {
        this.authUseCase = authUseCase;
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        if (dibangun) {
            return;
        }
        dibangun = true;
        Tampilan.pasangCss(this);
        addClassName("ck-auth-page");

        username.setWidthFull();
        username.setHelperText("Huruf kecil, angka, titik, garis bawah, atau strip");
        namaLengkap.setWidthFull();
        password.setWidthFull();
        password.setHelperText("Minimal " + User.MIN_PASSWORD + " karakter");
        Tampilan.idInputNative(username, "register-username");
        Tampilan.idInputNative(namaLengkap, "register-fullname");
        Tampilan.idInputNative(password, "register-password");

        progress.setIndeterminate(true);
        progress.setVisible(false);

        submit.setId("register-submit");
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.setWidthFull();
        submit.addClickListener(e -> daftar());

        Paragraph masuk = new Paragraph("Sudah punya akun? ");
        masuk.add(new RouterLink("Masuk", LoginView.class));

        Div kartu = new Div(new H1("✍️ Daftar PostIn"), username, namaLengkap, password,
                progress, submit, masuk);
        kartu.addClassName("ck-auth-card");
        add(kartu);
    }

    private void daftar() {
        UI ui = UI.getCurrent();
        progress.setVisible(true);
        submit.setEnabled(false);
        try {
            authUseCase.register(username.getValue(), namaLengkap.getValue(), password.getValue());
            Tampilan.sukses("Akun dibuat. Silakan masuk.");
            ui.navigate(LoginView.class);
        } catch (DomainException e) {
            Tampilan.error(e.getMessage());
        } finally {
            progress.setVisible(false);
            submit.setEnabled(true);
        }
    }
}
