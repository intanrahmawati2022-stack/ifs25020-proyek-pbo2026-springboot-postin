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
import org.delcom.ifs25020springbootpostin.framework.auth.AuthSession;
import org.delcom.ifs25020springbootpostin.usecase.AuthUseCase;

@Route("login")
@PageTitle("PostIn - Masuk")
public class LoginView extends Div {

    private final AuthUseCase authUseCase;
    private final TextField username = new TextField("Username");
    private final PasswordField password = new PasswordField("Password");
    private final Button submit = new Button("Masuk");
    private final ProgressBar progress = new ProgressBar();
    private boolean dibangun;

    public LoginView(AuthUseCase authUseCase) {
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
        username.setAutofocus(true);
        password.setWidthFull();
        Tampilan.idInputNative(username, "login-username");
        Tampilan.idInputNative(password, "login-password");

        progress.setIndeterminate(true);
        progress.setVisible(false);

        submit.setId("login-submit");
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.setWidthFull();
        submit.addClickShortcut(com.vaadin.flow.component.Key.ENTER);
        submit.addClickListener(e -> masuk());

        Paragraph daftar = new Paragraph("Belum punya akun? ");
        daftar.add(new RouterLink("Daftar di sini", RegisterView.class));

        Div kartu = new Div(new H1("✍️ PostIn"),
                new Paragraph("Masuk untuk membuat caption LinkedIn-mu."),
                username, password, progress, submit, daftar);
        kartu.addClassName("ck-auth-card");
        add(kartu);
    }

    private void masuk() {
        UI ui = UI.getCurrent();
        progress.setVisible(true);
        submit.setEnabled(false);
        try {
            User user = authUseCase.login(username.getValue(), password.getValue());
            AuthSession.login(user);
            ui.navigate(HomeView.class);
        } catch (DomainException e) {
            Tampilan.error(e.getMessage());
        } finally {
            progress.setVisible(false);
            submit.setEnabled(true);
        }
    }
}
