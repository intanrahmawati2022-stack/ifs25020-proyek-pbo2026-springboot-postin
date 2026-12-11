package org.delcom.ifs25020springbootpostin.adapter.ai;

import org.delcom.ifs25020springbootpostin.domain.entity.Bahasa;
import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import org.delcom.ifs25020springbootpostin.domain.exception.AiCaptionException;
import org.delcom.ifs25020springbootpostin.domain.exception.DomainException;
import org.delcom.ifs25020springbootpostin.domain.service.ICaptionAiService;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Meminta caption ke API yang kompatibel dengan OpenAI ("chat completions").
 * Alamat, key, dan model diatur lewat OPENAI_ENDPOINT, OPENAI_KEY, dan OPENAI_MODEL di .env.
 */
public class OpenAiCaptionService implements ICaptionAiService {

    private static final int MAX_CAPTION = 5;

    private final String endpoint;
    private final String apiKey;
    private final String model;
    private final Duration timeout;
    private final HttpClient client;

    public OpenAiCaptionService(String baseUrl, String apiKey, String model, int timeoutSeconds) {
        String base = baseUrl == null ? "" : baseUrl.trim();
        while (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        this.endpoint = base.isEmpty() || base.endsWith("/chat/completions")
                ? base : base + "/chat/completions";
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.model = model == null ? "" : model.trim();
        this.timeout = Duration.ofSeconds(timeoutSeconds);
        this.client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    @Override
    public boolean tersedia() {
        return !endpoint.isEmpty() && !apiKey.isEmpty() && !model.isEmpty();
    }

    @Override
    public List<Caption> generate(Cerita cerita, List<Caption> yangSudahAda, String arahan)
            throws AiCaptionException {
        if (!tersedia()) {
            throw new AiCaptionException(
                    "AI belum diatur. Isi OPENAI_ENDPOINT, OPENAI_KEY, dan OPENAI_MODEL di .env");
        }
        String body = buildRequestBody(cerita, yangSudahAda, arahan);
        HttpRequest request;
        try {
            request = HttpRequest.newBuilder(URI.create(endpoint))
                    .timeout(timeout)
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
        } catch (IllegalArgumentException e) {
            throw new AiCaptionException("Alamat API (OPENAI_ENDPOINT) tidak valid", e);
        }

        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AiCaptionException("Permintaan ke AI dibatalkan", e);
        } catch (IOException e) {
            String alasan = Objects.toString(e.getMessage(), e.getClass().getSimpleName());
            throw new AiCaptionException("Tidak bisa menghubungi AI: " + alasan, e);
        }

        if (response.statusCode() / 100 != 2) {
            throw new AiCaptionException("AI membalas HTTP " + response.statusCode()
                    + " " + potong(response.body(), 120));
        }
        return parseCaption(ambilIsiJawaban(response.body()), cerita.getId());
    }

    /** Membuat isi request (JSON) yang dikirim ke AI. */
    String buildRequestBody(Cerita cerita, List<Caption> yangSudahAda, String arahan) {
        return "{\"model\":" + MiniJson.quote(model)
                + ",\"temperature\":0.8"
                + ",\"messages\":["
                + "{\"role\":\"system\",\"content\":" + MiniJson.quote(systemPrompt()) + "},"
                + "{\"role\":\"user\",\"content\":" + MiniJson.quote(userPrompt(cerita, yangSudahAda, arahan)) + "}"
                + "]}";
    }

    static String systemPrompt() {
        return "Kamu adalah asisten di aplikasi PostIn, aplikasi pembuat caption LinkedIn untuk "
                + "mahasiswa teknik informatika di Indonesia yang sedang membangun profil untuk magang. "
                + "Tulis caption yang jujur, spesifik, dan tidak berlebihan. "
                + "Hindari klise seperti \"sangat bangga dan bersyukur\", dan jangan mengarang fakta "
                + "yang tidak ada di cerita pengguna. "
                + "Baris pertama (hook) harus menarik dan kurang dari 140 karakter karena LinkedIn "
                + "memotong teks setelah beberapa baris. "
                + "Pisahkan paragraf dengan baris kosong, pakai maksimal 2 emoji, dan akhiri dengan "
                + "pertanyaan singkat yang mengajak diskusi. "
                + "Balas HANYA dengan JSON array, tanpa teks lain dan tanpa markdown. "
                + "Setiap elemen berbentuk "
                + "{\"label\": nama pendekatan singkat (misalnya Cerita, Pelajaran, Singkat), "
                + "\"caption\": isi caption TANPA hashtag, "
                + "\"hashtags\": array berisi 3 sampai 5 hashtag yang relevan}. "
                + "Buat tepat 3 elemen dengan pendekatan yang berbeda.";
    }

    static String userPrompt(Cerita c, List<Caption> yangSudahAda, String arahan) {
        StringBuilder sb = new StringBuilder();
        sb.append("Jenis postingan: ").append(c.getJenis()).append('\n');
        sb.append("Nada: ").append(c.getNada()).append('\n');
        sb.append("Bahasa caption: ")
                .append(Bahasa.isInggris(c.getBahasa()) ? "bahasa Inggris" : "bahasa Indonesia")
                .append('\n');
        sb.append("Cerita pengguna:\n").append(c.getIsi()).append('\n');
        if (arahan != null && !arahan.isBlank()) {
            sb.append("\nArahan tambahan dari pengguna: ").append(arahan.trim()).append('\n');
        }
        if (yangSudahAda != null && !yangSudahAda.isEmpty()) {
            sb.append("\nCaption yang sudah ada (jangan diulang, buat pendekatan dan kalimat pembuka yang berbeda):\n");
            for (Caption ada : yangSudahAda) {
                sb.append("- ").append(potong(ada.getHook(), 100)).append('\n');
            }
        }
        return sb.toString();
    }

    /** Mengambil teks jawaban dari balasan API: choices[0].message.content. */
    @SuppressWarnings("unchecked")
    static String ambilIsiJawaban(String responseBody) throws AiCaptionException {
        try {
            Object root = MiniJson.parse(responseBody);
            Map<String, Object> obj = (Map<String, Object>) root;
            List<Object> choices = (List<Object>) obj.get("choices");
            Map<String, Object> first = (Map<String, Object>) choices.get(0);
            Map<String, Object> message = (Map<String, Object>) first.get("message");
            Object content = message.get("content");
            if (!(content instanceof String text) || text.isBlank()) {
                throw new AiCaptionException("AI membalas dengan isi kosong");
            }
            return text;
        } catch (AiCaptionException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new AiCaptionException(
                    "Format balasan API tidak dikenali (cek OPENAI_ENDPOINT dan OPENAI_MODEL)", e);
        }
    }

    /** Mengubah teks jawaban AI (JSON array) menjadi daftar caption. Caption yang rusak dilewati. */
    @SuppressWarnings("unchecked")
    static List<Caption> parseCaption(String content, Long ceritaId) throws AiCaptionException {
        List<Object> daftar;
        try {
            daftar = cariArray(MiniJson.parse(ambilBagianJson(content)));
        } catch (IllegalArgumentException e) {
            throw new AiCaptionException("Jawaban AI bukan JSON yang valid", e);
        }

        List<Caption> hasil = new ArrayList<>();
        for (Object element : daftar) {
            if (!(element instanceof Map<?, ?>) || hasil.size() >= MAX_CAPTION) {
                continue;
            }
            Map<String, Object> m = (Map<String, Object>) element;
            try {
                hasil.add(Caption.create(
                        ceritaId,
                        teks(m.get("label")),
                        teks(m.get("caption")),
                        gabungHashtag(m.get("hashtags"))));
            } catch (DomainException e) {
                // Satu caption yang tidak valid tidak boleh menggagalkan semuanya.
            }
        }
        if (hasil.isEmpty()) {
            throw new AiCaptionException("AI tidak memberi caption yang bisa dipakai");
        }
        return hasil;
    }

    /** AI kadang membungkus jawaban dengan teks atau tanda tiga backtick. Ambil bagian JSON-nya saja. */
    static String ambilBagianJson(String content) {
        String text = content.trim();
        int arrStart = text.indexOf('[');
        int objStart = text.indexOf('{');
        boolean pakaiArray = arrStart >= 0 && (objStart < 0 || arrStart < objStart);
        int start = pakaiArray ? arrStart : objStart;
        int end = pakaiArray ? text.lastIndexOf(']') : text.lastIndexOf('}');
        if (start < 0 || end <= start) {
            throw new IllegalArgumentException("Tidak ada JSON di jawaban");
        }
        return text.substring(start, end + 1);
    }

    /** Jawaban boleh berupa array langsung, atau objek yang berisi array (misal {"variants":[...]}). */
    @SuppressWarnings("unchecked")
    private static List<Object> cariArray(Object parsed) {
        if (parsed instanceof List<?> list) {
            return (List<Object>) list;
        }
        // ambilBagianJson menjamin hasil parse berupa array atau objek, jadi sisanya pasti objek.
        for (Object value : ((Map<?, ?>) parsed).values()) {
            if (value instanceof List<?> list) {
                return (List<Object>) list;
            }
        }
        throw new IllegalArgumentException("Jawaban tidak berisi daftar caption");
    }

    /** Hashtag dari AI bisa berupa array atau satu teks. Keduanya digabung dengan spasi. */
    private static String gabungHashtag(Object value) {
        if (value instanceof List<?> list) {
            StringBuilder sb = new StringBuilder();
            for (Object o : list) {
                sb.append(teks(o)).append(' ');
            }
            return sb.toString().trim();
        }
        return teks(value);
    }

    private static String teks(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private static String potong(String text, int max) {
        String t = text.replaceAll("\\s+", " ").trim();
        return t.length() <= max ? t : t.substring(0, max) + "…";
    }
}
