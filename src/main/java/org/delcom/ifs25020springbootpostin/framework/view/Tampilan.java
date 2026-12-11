package org.delcom.ifs25020springbootpostin.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.dom.Element;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Alat kecil yang dipakai banyak view: CSS, notifikasi, dan ID elemen untuk pengujian. */
final class Tampilan {

    private Tampilan() {
    }

    /** Menempelkan postin.css ke elemen. Kalau gagal dibaca, aplikasi tetap jalan dengan gaya bawaan. */
    static void pasangCss(HasElement pemilik) {
        try (InputStream in = Tampilan.class.getResourceAsStream("/postin.css")) {
            if (in != null) {
                String css = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                pemilik.getElement().appendChild(new Element("style").setText(css));
            }
        } catch (IOException e) {
            // abaikan: tampilan bawaan Vaadin sudah cukup
        }
    }

    static void sukses(String pesan) {
        Notification n = Notification.show(pesan, 3000, Notification.Position.BOTTOM_CENTER);
        n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    static void peringatan(String pesan) {
        Notification n = Notification.show(pesan, 5000, Notification.Position.BOTTOM_CENTER);
        n.addThemeVariants(NotificationVariant.LUMO_WARNING);
    }

    static void error(String pesan) {
        Notification n = Notification.show(pesan, 5000, Notification.Position.BOTTOM_CENTER);
        n.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    /** Memberi id pada elemen &lt;input slot="input"&gt; native di dalam field Vaadin (untuk uji otomatis). */
    static void idInputNative(Component field, String id) {
        field.getElement().executeJs(
                "const el = this;"
                        + "customElements.whenDefined(el.localName).then(() => {"
                        + "  const i = el.querySelector('input[slot=\"input\"], textarea[slot=\"textarea\"]');"
                        + "  if (i) { i.id = $0; }"
                        + "});", id);
    }

    static String inisial(String nama) {
        String bersih = nama == null ? "" : nama.trim();
        return bersih.isEmpty() ? "?" : bersih.substring(0, 1).toUpperCase();
    }
}
