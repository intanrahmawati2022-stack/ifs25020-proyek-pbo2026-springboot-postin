package org.delcom.ifs25020springbootpostin.adapter.ai;

import static org.junit.jupiter.api.Assertions.*;

import com.sun.net.httpserver.HttpServer;
import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import org.delcom.ifs25020springbootpostin.domain.exception.AiCaptionException;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class OpenAiCaptionServiceTest {

    private static final String ARRAY = "[{\"label\":\"Cerita\",\"caption\":\"Hook pertama.\n\nIsi caption.\","
            + "\"hashtags\":[\"#MahasiswaIT\",\"SpringBoot\"]},"
            + "{\"label\":\"Singkat\",\"caption\":\"Versi pendek.\",\"hashtags\":\"#IT, #Belajar\"}]";

    private HttpServer server;

    @AfterEach
    void tutup() {
        if (server != null) {
            server.stop(0);
        }
    }

    private String mulaiServer(int status, String body, AtomicReference<String> permintaan,
                               AtomicReference<String> auth) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/chat/completions", ex -> {
            if (permintaan != null) {
                permintaan.set(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
                auth.set(ex.getRequestHeaders().getFirst("Authorization"));
            }
            byte[] out = body.getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(status, out.length);
            ex.getResponseBody().write(out);
            ex.close();
        });
        server.start();
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/v1";
    }

    private static Cerita cerita() {
        return Cerita.create(1L, "Lomba", "Santai", "English", "Ikut lomba \"coding\" kampus", null).withId(7L);
    }

    private static String balasan(String content) {
        return "{\"choices\":[{\"message\":{\"role\":\"assistant\",\"content\":" + MiniJson.quote(content) + "}}]}";
    }

    // ------------------------------------------------------------ konfigurasi

    @Test
    void tersedia_hanyaKalauSemuaTerisi() {
        assertTrue(new OpenAiCaptionService("https://x.id/v1/", "k", "m", 5).tersedia());
        assertFalse(new OpenAiCaptionService("", "k", "m", 5).tersedia());
        assertFalse(new OpenAiCaptionService("https://x.id", " ", "m", 5).tersedia());
        assertFalse(new OpenAiCaptionService("https://x.id", "k", "", 5).tersedia());
        assertFalse(new OpenAiCaptionService(null, null, null, 5).tersedia());
    }

    @Test
    void endpointLengkap_tidakDitambahLagi() {
        assertTrue(new OpenAiCaptionService("https://x.id/v1/chat/completions//", "k", "m", 5).tersedia());
    }

    @Test
    void generate_belumDiatur_gagal() {
        OpenAiCaptionService ai = new OpenAiCaptionService("", "", "", 5);
        AiCaptionException e = assertThrows(AiCaptionException.class, () -> ai.generate(cerita(), List.of(), ""));
        assertTrue(e.getMessage().contains("OPENAI_"));
    }

    // ------------------------------------------------------------ HTTP (server tiruan, bukan API nyata)

    @Test
    void generate_berhasil_membacaChatCompletions() throws IOException {
        AtomicReference<String> req = new AtomicReference<>();
        AtomicReference<String> auth = new AtomicReference<>();
        String base = mulaiServer(200, balasan(ARRAY), req, auth);
        OpenAiCaptionService ai = new OpenAiCaptionService(base, "kunci-rahasia", "model-x", 10);

        List<Caption> hasil = ai.generate(cerita(), List.of(), "tekankan CI/CD");

        assertEquals(2, hasil.size());
        assertEquals(7L, hasil.get(0).getCeritaId());
        assertEquals("Bearer kunci-rahasia", auth.get());
        assertTrue(req.get().contains("\"model\":\"model-x\""));
        assertTrue(req.get().contains("tekankan CI/CD"));
    }

    @Test
    void generate_httpError_gagal() throws IOException {
        String base = mulaiServer(500, "x".repeat(300), null, null);
        OpenAiCaptionService ai = new OpenAiCaptionService(base, "k", "m", 10);

        AiCaptionException e = assertThrows(AiCaptionException.class, () -> ai.generate(cerita(), List.of(), ""));
        assertTrue(e.getMessage().contains("HTTP 500"));
    }

    @Test
    void generate_httpErrorBodyPendek_gagal() throws IOException {
        String base = mulaiServer(401, "unauthorized", null, null);
        assertThrows(AiCaptionException.class,
                () -> new OpenAiCaptionService(base, "k", "m", 10).generate(cerita(), List.of(), ""));
    }

    @Test
    void generate_jawabanBukanJson_gagal() throws IOException {
        String base = mulaiServer(200, balasan("maaf saya tidak bisa"), null, null);
        assertThrows(AiCaptionException.class,
                () -> new OpenAiCaptionService(base, "k", "m", 10).generate(cerita(), List.of(), ""));
    }

    @Test
    void generate_alamatTidakValid_gagal() {
        OpenAiCaptionService ai = new OpenAiCaptionService("bukan uri %%", "k", "m", 5);
        AiCaptionException e = assertThrows(AiCaptionException.class, () -> ai.generate(cerita(), List.of(), ""));
        assertTrue(e.getMessage().contains("OPENAI_ENDPOINT"));
    }

    @Test
    void generate_tidakBisaTerhubung_gagal() throws IOException {
        String base = mulaiServer(200, "{}", null, null);
        server.stop(0);
        OpenAiCaptionService ai = new OpenAiCaptionService(base, "k", "m", 2);
        AiCaptionException e = assertThrows(AiCaptionException.class, () -> ai.generate(cerita(), List.of(), ""));
        assertTrue(e.getMessage().startsWith("Tidak bisa menghubungi AI"));
    }

    @Test
    void generate_terinterupsi_gagalDanFlagDipulihkan() throws IOException {
        String base = mulaiServer(200, balasan(ARRAY), null, null);
        OpenAiCaptionService ai = new OpenAiCaptionService(base, "k", "m", 10);
        Thread.currentThread().interrupt();
        try {
            assertThrows(AiCaptionException.class, () -> ai.generate(cerita(), List.of(), ""));
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    // ------------------------------------------------------------ prompt

    @Test
    void buildRequestBody_berisiModelCeritaCaptionLamaDanArahan() {
        OpenAiCaptionService g = new OpenAiCaptionService("https://contoh.id/v1/", "kunci", "model-x", 30);
        Caption lama = Caption.create(1L, "Cerita", "Hook lama saya\n\nisi", "");

        String body = g.buildRequestBody(cerita(), List.of(lama), "buat singkat");

        assertTrue(body.contains("\"model\":\"model-x\""));
        assertTrue(body.contains("Ikut lomba \\\"coding\\\" kampus"));
        assertTrue(body.contains("bahasa Inggris"));
        assertTrue(body.contains("Hook lama saya"));
        assertTrue(body.contains("buat singkat"));
        assertNotNull(MiniJson.parse(body));
    }

    @Test
    void userPrompt_tanpaArahanDanTanpaCaptionLama() {
        Cerita c = Cerita.create(1L, "Proyek", "Santai", "Indonesia", "Cerita pendek saya ya", null);

        String tanpa = OpenAiCaptionService.userPrompt(c, null, null);
        assertTrue(tanpa.contains("bahasa Indonesia"));
        assertFalse(tanpa.contains("Arahan tambahan"));
        assertFalse(tanpa.contains("sudah ada"));

        assertFalse(OpenAiCaptionService.userPrompt(c, List.of(), "  ").contains("Arahan tambahan"));
    }

    @Test
    void systemPrompt_menyebutPostIn() {
        assertTrue(OpenAiCaptionService.systemPrompt().contains("PostIn"));
    }

    // ------------------------------------------------------------ parsing jawaban

    @Test
    void parseCaption_arrayBiasa() {
        List<Caption> hasil = OpenAiCaptionService.parseCaption(ARRAY, 7L);

        assertEquals(2, hasil.size());
        assertEquals("Cerita", hasil.get(0).getLabel());
        assertEquals("Hook pertama.\n\nIsi caption.", hasil.get(0).getIsi());
        assertEquals("#MahasiswaIT #SpringBoot", hasil.get(0).getHashtag());
        assertEquals("#IT #Belajar", hasil.get(1).getHashtag());
    }

    @Test
    void parseCaption_dibungkusMarkdownDanTeks() {
        String content = "Ini captionnya:\n```json\n" + ARRAY + "\n```\nSemoga membantu!";
        assertEquals(2, OpenAiCaptionService.parseCaption(content, 1L).size());
    }

    @Test
    void parseCaption_objekBerisiArray() {
        assertEquals(2, OpenAiCaptionService.parseCaption("{\"variants\":" + ARRAY + "}", 1L).size());
    }

    @Test
    void parseCaption_objekTanpaArray_gagal() {
        assertThrows(AiCaptionException.class, () -> OpenAiCaptionService.parseCaption("{\"a\":1}", 1L));
    }

    @Test
    void parseCaption_captionRusakDilewati_hashtagHilang() {
        String content = "[{\"caption\":\"\"},{\"caption\":\"Caption benar\"},5,{\"label\":\"tanpa isi\"}]";
        List<Caption> hasil = OpenAiCaptionService.parseCaption(content, 1L);
        assertEquals(1, hasil.size());
        assertEquals("Versi", hasil.get(0).getLabel());
        assertEquals("", hasil.get(0).getHashtag());
    }

    @Test
    void parseCaption_maksimalLima() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < 7; i++) {
            sb.append(i == 0 ? "" : ",").append("{\"label\":\"L\",\"caption\":\"isi ").append(i).append("\"}");
        }
        assertEquals(5, OpenAiCaptionService.parseCaption(sb.append("]").toString(), 1L).size());
    }

    @Test
    void parseCaption_bukanJson_atauKosong_gagal() {
        assertThrows(AiCaptionException.class, () -> OpenAiCaptionService.parseCaption("maaf saya tidak bisa", 1L));
        assertThrows(AiCaptionException.class, () -> OpenAiCaptionService.parseCaption("[]", 1L));
        assertThrows(AiCaptionException.class, () -> OpenAiCaptionService.parseCaption("[ rusak", 1L));
    }

    @Test
    void ambilBagianJson_variasiPosisi() {
        assertEquals("[1]", OpenAiCaptionService.ambilBagianJson(" [1] "));
        assertEquals("{\"a\":[1]}", OpenAiCaptionService.ambilBagianJson("x {\"a\":[1]} y"));
        assertEquals("[{\"a\":1}]", OpenAiCaptionService.ambilBagianJson("x [{\"a\":1}] y"));
        assertThrows(IllegalArgumentException.class, () -> OpenAiCaptionService.ambilBagianJson("tanpa json"));
        assertThrows(IllegalArgumentException.class, () -> OpenAiCaptionService.ambilBagianJson("]["));
    }

    @Test
    void ambilIsiJawaban_membacaFormatChatCompletions() {
        String body = "{\"choices\":[{\"message\":{\"role\":\"assistant\",\"content\":\"halo \\\"dunia\\\"\"}}]}";
        assertEquals("halo \"dunia\"", OpenAiCaptionService.ambilIsiJawaban(body));
    }

    @Test
    void ambilIsiJawaban_formatLainAtauKosong_gagal() {
        assertThrows(AiCaptionException.class, () -> OpenAiCaptionService.ambilIsiJawaban("{\"candidates\":[]}"));
        assertThrows(AiCaptionException.class, () -> OpenAiCaptionService.ambilIsiJawaban("bukan json"));
        assertThrows(AiCaptionException.class,
                () -> OpenAiCaptionService.ambilIsiJawaban("{\"choices\":[{\"message\":{\"content\":\" \"}}]}"));
        assertThrows(AiCaptionException.class,
                () -> OpenAiCaptionService.ambilIsiJawaban("{\"choices\":[{\"message\":{\"content\":5}}]}"));
    }
}
