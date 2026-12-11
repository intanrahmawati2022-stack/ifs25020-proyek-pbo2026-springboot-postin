package org.delcom.ifs25020springbootpostin.domain.entity;

import org.delcom.ifs25020springbootpostin.domain.exception.ValidationException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** Satu versi caption LinkedIn untuk sebuah cerita. */
public final class Caption {

    /** Perkiraan jumlah karakter yang terlihat di LinkedIn sebelum "lihat selengkapnya". */
    public static final int BATAS_LIHAT_SELENGKAPNYA = 210;

    private static final int MAX_LABEL = 40;
    private static final int MAX_ISI = 3000;
    private static final int MIN_HASHTAG = 3;
    private static final int MAX_HASHTAG = 5;
    private static final int MAX_HOOK = 140;
    private static final int MIN_PANJANG = 200;
    private static final int MAX_PANJANG = 1300;
    private static final int MAX_EMOJI = 2;

    private static final Pattern KLISE = Pattern.compile(
            "sangat bangga|bersyukur|thrilled|humbled|excited to announce|honored to",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    private final Long id;
    private final Long ceritaId;
    private final String label;
    private final String isi;
    private final String hashtag;
    private boolean favorit;

    private Caption(Long id, Long ceritaId, String label, String isi, String hashtag,
                    boolean favorit) {
        if (ceritaId == null) {
            throw new ValidationException("Caption harus punya cerita");
        }
        this.id = id;
        this.ceritaId = ceritaId;
        this.label = cleanLabel(label);
        this.isi = cleanIsi(isi);
        this.hashtag = normalizeHashtag(hashtag);
        this.favorit = favorit;
    }

    /** Caption baru (belum punya id, belum difavoritkan). */
    public static Caption create(Long ceritaId, String label, String isi, String hashtag) {
        return new Caption(null, ceritaId, label, isi, hashtag, false);
    }

    /** Membentuk Caption dari baris database. */
    public static Caption restore(Long id, Long ceritaId, String label, String isi,
                                  String hashtag, boolean favorit) {
        if (id == null) {
            throw new ValidationException("Id caption tidak boleh kosong");
        }
        return new Caption(id, ceritaId, label, isi, hashtag, favorit);
    }

    /** Salinan caption yang sama, tapi dengan id dari database. */
    public Caption withId(Long newId) {
        return new Caption(newId, ceritaId, label, isi, hashtag, favorit);
    }

    public void setFavorit(boolean favorit) {
        this.favorit = favorit;
    }

    /** Salinan dengan isi baru (id, cerita, dan status favorit tetap). */
    public Caption ubah(String labelBaru, String isiBaru, String hashtagBaru) {
        return new Caption(id, ceritaId, labelBaru, isiBaru, hashtagBaru, favorit);
    }

    // ---------------------------------------------------------------- aturan caption

    /** Baris pertama caption. Inilah yang paling menentukan orang lanjut membaca atau tidak. */
    public String getHook() {
        // isi sudah dirapikan (trim) dan tidak kosong, jadi baris pertamanya pasti berisi.
        return isi.lines().findFirst().orElse(isi).trim();
    }

    /** Bagian caption yang terlihat sebelum "lihat selengkapnya". */
    public String bagianTerlihat() {
        return pisah()[0];
    }

    /** Bagian caption yang tersembunyi di balik "lihat selengkapnya" (kosong kalau tidak terpotong). */
    public String bagianTersembunyi() {
        return pisah()[1];
    }

    public boolean isTerpotong() {
        return isi.length() > BATAS_LIHAT_SELENGKAPNYA;
    }

    private String[] pisah() {
        if (!isTerpotong()) {
            return new String[] {isi, ""};
        }
        int potong = Math.max(isi.lastIndexOf(' ', BATAS_LIHAT_SELENGKAPNYA),
                isi.lastIndexOf('\n', BATAS_LIHAT_SELENGKAPNYA));
        if (potong < BATAS_LIHAT_SELENGKAPNYA / 2) {
            potong = BATAS_LIHAT_SELENGKAPNYA;
        }
        return new String[] {isi.substring(0, potong), isi.substring(potong)};
    }

    public List<String> getDaftarHashtag() {
        if (hashtag.isEmpty()) {
            return List.of();
        }
        return List.of(hashtag.split(" "));
    }

    /** Memeriksa caption dengan aturan sederhana (tanpa AI): hook, panjang, hashtag, emoji, klise, ajakan. */
    public List<CatatanKualitas> periksa() {
        List<CatatanKualitas> hasil = new ArrayList<>();

        int hook = getHook().length();
        hasil.add(hook <= MAX_HOOK
                ? new CatatanKualitas("Hook", true, "Baris pertama ringkas (" + hook + " karakter).")
                : new CatatanKualitas("Hook", false, "Baris pertama " + hook
                        + " karakter. Persingkat sampai " + MAX_HOOK
                        + " supaya terbaca sebelum terpotong."));

        int panjang = isi.length();
        if (panjang < MIN_PANJANG) {
            hasil.add(new CatatanKualitas("Panjang", false, "Terlalu singkat (" + panjang
                    + " karakter). Tambahkan apa yang dikerjakan dan satu hal yang dipelajari."));
        } else if (panjang > MAX_PANJANG) {
            hasil.add(new CatatanKualitas("Panjang", false, "Terlalu panjang (" + panjang
                    + " karakter). Pangkas jadi poin inti."));
        } else {
            hasil.add(new CatatanKualitas("Panjang", true, "Panjangnya nyaman dibaca."));
        }

        int jumlahTag = getDaftarHashtag().size();
        hasil.add(jumlahTag >= MIN_HASHTAG
                ? new CatatanKualitas("Hashtag", true, "Jumlah hashtag pas.")
                : new CatatanKualitas("Hashtag", false, "Pakai 3 sampai " + MAX_HASHTAG
                        + " hashtag yang relevan."));

        int emoji = hitungEmoji(isi);
        hasil.add(emoji <= MAX_EMOJI
                ? new CatatanKualitas("Emoji", true, "Emoji secukupnya.")
                : new CatatanKualitas("Emoji", false, "Terlalu banyak emoji. Maksimal "
                        + MAX_EMOJI + " supaya tetap profesional."));

        hasil.add(KLISE.matcher(isi).find()
                ? new CatatanKualitas("Klise", false,
                        "Ada ungkapan klise. Ganti dengan detail konkret tentang apa yang kamu kerjakan.")
                : new CatatanKualitas("Klise", true, "Tidak ada ungkapan klise yang mencolok."));

        hasil.add(isi.stripTrailing().endsWith("?")
                ? new CatatanKualitas("Ajakan", true, "Ditutup dengan pertanyaan.")
                : new CatatanKualitas("Ajakan", false,
                        "Akhiri dengan pertanyaan singkat supaya orang mudah merespons."));
        return hasil;
    }

    /** Skor 0 sampai 100: persentase pemeriksaan yang lolos. */
    public int skor() {
        List<CatatanKualitas> catatan = periksa();
        long baik = catatan.stream().filter(CatatanKualitas::baik).count();
        return (int) Math.round(baik * 100.0 / catatan.size());
    }

    private static int hitungEmoji(String text) {
        int jumlah = 0;
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            if (Character.isEmojiPresentation(cp) || (cp >= 0x2600 && cp <= 0x27BF)) {
                jumlah++;
            }
            i += Character.charCount(cp);
        }
        return jumlah;
    }

    // ---------------------------------------------------------------- pembersihan data

    private static String cleanLabel(String raw) {
        if (raw == null || raw.isBlank()) {
            return "Versi";
        }
        String text = raw.trim();
        return text.length() > MAX_LABEL ? text.substring(0, MAX_LABEL - 1).trim() + "…" : text;
    }

    private static String cleanIsi(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ValidationException("Isi caption tidak boleh kosong");
        }
        String text = raw.trim();
        if (text.length() > MAX_ISI) {
            throw new ValidationException("Isi caption maksimal " + MAX_ISI + " karakter");
        }
        return text;
    }

    /** Hashtag dirapikan: diawali #, tanpa tanda baca, tanpa duplikat, maksimal 5. */
    private static String normalizeHashtag(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        Set<String> sudah = new LinkedHashSet<>();
        Set<String> hasil = new LinkedHashSet<>();
        for (String token : raw.split("[\\s,]+")) {
            String bersih = token.replaceAll("[^\\p{L}\\p{N}_]", "");
            if (bersih.isEmpty() || !sudah.add(bersih.toLowerCase(Locale.ROOT))) {
                continue;
            }
            hasil.add("#" + bersih);
            if (hasil.size() >= MAX_HASHTAG) {
                break;
            }
        }
        return String.join(" ", hasil);
    }

    public Long getId() {
        return id;
    }

    public Long getCeritaId() {
        return ceritaId;
    }

    public String getLabel() {
        return label;
    }

    public String getIsi() {
        return isi;
    }

    public String getHashtag() {
        return hashtag;
    }

    public boolean isFavorit() {
        return favorit;
    }
}
