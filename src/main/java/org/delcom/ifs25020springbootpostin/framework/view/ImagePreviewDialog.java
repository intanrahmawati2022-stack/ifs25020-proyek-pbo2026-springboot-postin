package org.delcom.ifs25020springbootpostin.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;

/** Modal zoom gambar: klik gambar untuk berpindah antara 1.0x dan 1.8x. */
public class ImagePreviewDialog extends Dialog {

    private boolean diperbesar;

    public ImagePreviewDialog(String alamat, String teksAlternatif) {
        setHeaderTitle("Pratinjau gambar");
        Image gambar = new Image(alamat, teksAlternatif);
        gambar.addClassName("ck-zoom-img");
        gambar.getElement().setAttribute("title", "Klik untuk memperbesar atau memperkecil");
        gambar.addClickListener(e -> {
            diperbesar = !diperbesar;
            gambar.getStyle().set("transform", diperbesar ? "scale(1.8)" : "scale(1)");
        });
        Div bungkus = new Div(gambar);
        bungkus.addClassName("ck-zoom-wrap");
        add(bungkus);
        Button tutup = new Button("Tutup", e -> close());
        getFooter().add(tutup);
    }

    public boolean isDiperbesar() {
        return diperbesar;
    }
}
