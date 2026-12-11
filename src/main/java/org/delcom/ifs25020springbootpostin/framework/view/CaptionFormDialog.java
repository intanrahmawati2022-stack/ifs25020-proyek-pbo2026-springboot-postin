package org.delcom.ifs25020springbootpostin.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.exception.DomainException;
import org.delcom.ifs25020springbootpostin.usecase.CaptionUseCase;

/** Dialog tambah atau ubah caption secara manual. */
public class CaptionFormDialog extends Dialog {

    private final CaptionUseCase captionUseCase;
    private final Long userId;
    private final Long ceritaId;
    private final Caption diubah;
    private final Runnable setelahSimpan;

    private final TextField label = new TextField("Label (misalnya Cerita, Pelajaran)");
    private final TextArea isi = new TextArea("Isi caption");
    private final TextField hashtag = new TextField("Hashtag (pisahkan spasi, maks 5)");

    /** diubah null berarti caption baru. */
    public CaptionFormDialog(CaptionUseCase captionUseCase, Long userId, Long ceritaId,
                             Caption diubah, Runnable setelahSimpan) {
        this.captionUseCase = captionUseCase;
        this.userId = userId;
        this.ceritaId = ceritaId;
        this.diubah = diubah;
        this.setelahSimpan = setelahSimpan;

        setHeaderTitle(diubah == null ? "Tambah caption" : "Ubah caption");
        setWidth("520px");

        label.setWidthFull();
        label.setMaxLength(40);
        isi.setWidthFull();
        isi.setMinHeight("180px");
        isi.setMaxLength(3000);
        hashtag.setWidthFull();
        if (diubah != null) {
            label.setValue(diubah.getLabel());
            isi.setValue(diubah.getIsi());
            hashtag.setValue(diubah.getHashtag());
        }
        Div form = new Div(label, isi, hashtag);
        form.addClassName("ck-form");
        add(form);

        Button batal = new Button("Batal", e -> close());
        Button simpan = new Button("Simpan", e -> simpan());
        simpan.setId("caption-simpan");
        simpan.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        getFooter().add(batal, simpan);
    }

    private void simpan() {
        try {
            if (diubah == null) {
                captionUseCase.tambah(userId, ceritaId, label.getValue(), isi.getValue(),
                        hashtag.getValue());
            } else {
                captionUseCase.ubah(userId, diubah.getId(), label.getValue(), isi.getValue(),
                        hashtag.getValue());
            }
            close();
            Tampilan.sukses("Caption tersimpan");
            setelahSimpan.run();
        } catch (DomainException e) {
            Tampilan.error(e.getMessage());
        }
    }
}
