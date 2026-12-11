package org.delcom.ifs25020springbootpostin.framework.auth;

import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.delcom.ifs25020springbootpostin.framework.view.HomeView;
import org.delcom.ifs25020springbootpostin.framework.view.LoginView;
import org.delcom.ifs25020springbootpostin.framework.view.RegisterView;
import org.delcom.ifs25020springbootpostin.framework.view.UserPostsView;
import org.delcom.ifs25020springbootpostin.framework.view.UsersView;
import org.springframework.stereotype.Component;

/**
 * Penjaga rute. Anonim hanya boleh ke /login dan /register (yang sudah login dialihkan ke /).
 * Halaman admin (/users, /user-posts) hanya untuk ADMIN, USER biasa dialihkan ke /.
 */
@Component
public class AuthGuard implements VaadinServiceInitListener {

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(
                uiEvent -> uiEvent.getUI().addBeforeEnterListener(this::beforeEnter));
    }

    private void beforeEnter(BeforeEnterEvent event) {
        Class<?> target = event.getNavigationTarget();
        boolean login = AuthSession.isLoggedIn();
        if (target == LoginView.class || target == RegisterView.class) {
            if (login) {
                event.forwardTo(HomeView.class);
            }
            return;
        }
        if (!login) {
            event.forwardTo(LoginView.class);
            return;
        }
        boolean halamanAdmin = target == UsersView.class || target == UserPostsView.class;
        if (halamanAdmin && !AuthSession.isAdmin()) {
            event.forwardTo(HomeView.class);
        }
    }
}
