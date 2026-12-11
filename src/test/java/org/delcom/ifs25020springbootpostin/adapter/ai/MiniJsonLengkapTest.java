package org.delcom.ifs25020springbootpostin.adapter.ai;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MiniJsonLengkapTest {

    private static void rusak(String json) {
        assertThrows(IllegalArgumentException.class, () -> MiniJson.parse(json), json);
    }

    @Test
    void quote_semuaKarakterKhusus() {
        assertEquals("\"a\\\"b\\\\c\\n\\r\\t\\u0001z\"", MiniJson.quote("a\"b\\c\n\r\t\u0001z"));
    }

    @Test
    void parse_literalDanAngka() {
        assertEquals(Boolean.TRUE, MiniJson.parse("true"));
        assertEquals(Boolean.FALSE, MiniJson.parse("false"));
        assertNull(MiniJson.parse("null"));
        assertEquals(-12.5, MiniJson.parse(" -12.5 "));
        assertEquals(1.0E3, MiniJson.parse("1e3"));
    }

    @Test
    void parse_wadahKosong() {
        assertEquals(Map.of(), MiniJson.parse("{ }"));
        assertEquals(List.of(), MiniJson.parse("[ ]"));
    }

    @Test
    void parse_semuaEscape() {
        assertEquals("/\"\\\b\f\n\r\tA", MiniJson.parse("\"\\/\\\"\\\\\\b\\f\\n\\r\\t\\u0041\""));
    }

    @Test
    void parse_rusak() {
        rusak("");
        rusak("   ");
        rusak("@");
        rusak("-");
        rusak("{\"a\":1 \"b\":2}");
        rusak("{\"a\" 1}");
        rusak("{1:2}");
        rusak("{\"a\":1");
        rusak("{");
        rusak("[1,");
        rusak("[1 2]");
        rusak("\"belum ditutup");
        rusak("\"\\x\"");
        rusak("\"\\u12\"");
        rusak("\"\\u12");
        rusak("[1] sisa");
    }
}
