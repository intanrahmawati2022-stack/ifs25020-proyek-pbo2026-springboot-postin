package org.delcom.ifs25020springbootpostin.framework.auth;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinSession;
import org.delcom.ifs25020springbootpostin.domain.entity.User;

/**
 * Menyimpan siapa yang sedang login di sesi Vaadin (HTTP session). Sesi tetap ada walau halaman
 * di-refresh, dan hilang saat logout.
 */
public final class AuthSession {

    private static final String KEY_ID = "postin.user-id";
    private static final String KEY_ADMIN = "postin.is-admin";

    private AuthSession() {
    }

    public static void login(User user) {
        VaadinSession session = VaadinSession.getCurrent();
        session.setAttribute(KEY_ID, user.getId());
        session.setAttribute(KEY_ADMIN, user.isAdmin());
    }

    public static boolean isLoggedIn() {
        return userId() != null;
    }

    public static Long userId() {
        VaadinSession session = VaadinSession.getCurrent();
        return session == null ? null : (Long) session.getAttribute(KEY_ID);
    }

    public static boolean isAdmin() {
        VaadinSession session = VaadinSession.getCurrent();
        return session != null && Boolean.TRUE.equals(session.getAttribute(KEY_ADMIN));
    }

    /** Menghapus status login lalu mengarahkan browser ke halaman login. */
    public static void logout() {
        VaadinSession session = VaadinSession.getCurrent();
        UI ui = UI.getCurrent();
        session.setAttribute(KEY_ID, null);
        session.setAttribute(KEY_ADMIN, null);
        ui.getPage().executeJs("window.location.assign('/login')");
        session.getSession().invalidate();
    }
}
