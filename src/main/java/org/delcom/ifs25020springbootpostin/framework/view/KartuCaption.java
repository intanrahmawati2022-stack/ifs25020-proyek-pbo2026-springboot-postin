package org.delcom.ifs25020springbootpostin.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import org.delcom.ifs25020springbootpostin.adapter.presenter.CeritaPresenter;
import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.entity.CatatanKualitas;

/** Menggambar satu caption sebagai pratinjau postingan LinkedIn lengkap dengan skor dan catatan. */
final class KartuCaption {

    private KartuCaption() {
    }

    /**
     * @param namaPengguna nama yang tampil di kepala postingan
     * @param aksi         tombol-tombol di bawah kartu, boleh null (untuk tampilan baca-saja)
     */
    static Div buat(Caption c, CeritaPresenter presenter, String namaPengguna, Component aksi) {
        Div kartu = new Div();
        kartu.addClassName("ck-caption");
        if (c.isFavorit()) {
            kartu.addClassName("ck-fav");
        }

        int skor = c.skor();
        Span label = new Span((c.isFavorit() ? "⭐ " : "") + c.getLabel());
        label.addClassName("ck-caption-label");
        Span panjang = new Span(c.getIsi().length() + " karakter");
        panjang.addClassName("ck-caption-meta");
        Span badgeSkor = new Span("Skor " + skor);
        badgeSkor.addClassNames("ck-skor", presenter.kelasSkor(skor));
        Div kepala = new Div(new Div(label, panjang), badgeSkor);
        kepala.addClassName("ck-caption-head");
        kartu.add(kepala);

        Span avatar = new Span(Tampilan.inisial(namaPengguna));
        avatar.addClassName("ck-avatar");
        Div nama = new Div(new Span(namaPengguna));
        nama.addClassName("ck-post-name");
        Div sebagai = new Div(new Span("Mahasiswa Teknik Informatika"));
        sebagai.addClassName("ck-post-sub");
        Div kepalaPost = new Div(avatar, new Div(nama, sebagai));
        kepalaPost.addClassName("ck-post-head");

        Div isi = new Div();
        isi.addClassName("ck-post-body");
        isi.add(new Span(c.bagianTerlihat()));
        if (c.isTerpotong()) {
            Span lihat = new Span("\u2026lihat selengkapnya");
            lihat.addClassName("ck-fold");
            lihat.getStyle().set("cursor", "pointer");
            Span sisa = new Span(c.bagianTersembunyi());
            sisa.addClassName("ck-rest");
            sisa.getStyle().set("display", "none");
            Span kurang = new Span(" lihat lebih sedikit");
            kurang.addClassName("ck-fold");
            kurang.getStyle().set("cursor", "pointer");
            kurang.getStyle().set("display", "none");
            lihat.addClickListener(e -> {
                lihat.getStyle().set("display", "none");
                sisa.getStyle().remove("display");
                kurang.getStyle().remove("display");
            });
            kurang.addClickListener(e -> {
                kurang.getStyle().set("display", "none");
                sisa.getStyle().set("display", "none");
                lihat.getStyle().remove("display");
            });
            isi.add(lihat, sisa, kurang);
        }
        Div post = new Div(kepalaPost, isi);
        if (!c.getHashtag().isBlank()) {
            Div tag = new Div(new Span(c.getHashtag()));
            tag.addClassName("ck-tags");
            post.add(tag);
        }
        post.addClassName("ck-post");
        kartu.add(post);

        if (c.isTerpotong()) {
            Div info = new Div(new Span("Yang terlihat sebelum \"lihat selengkapnya\": "
                    + c.bagianTerlihat().length() + " karakter"));
            info.addClassName("ck-fold-info");
            kartu.add(info);
        }

        Div catatan = new Div();
        catatan.addClassName("ck-notes");
        for (CatatanKualitas n : c.periksa()) {
            Div baris = new Div(new Span(presenter.barisCatatan(n)));
            baris.addClassNames("ck-note", n.baik() ? "ck-note-ok" : "ck-note-warn");
            catatan.add(baris);
        }
        kartu.add(catatan);

        if (aksi != null) {
            kartu.add(aksi);
        }
        return kartu;
    }
}
