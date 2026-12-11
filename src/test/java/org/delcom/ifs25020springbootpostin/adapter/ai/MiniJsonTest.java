package org.delcom.ifs25020springbootpostin.adapter.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MiniJsonTest {

    @Test
    void parse_objekBersarang() {
        Object o = MiniJson.parse(" {\"a\": [1, 2.5, \"x\", true, null], \"b\": {\"c\": \"d\"}} ");

        Map<?, ?> map = (Map<?, ?>) o;
        List<?> list = (List<?>) map.get("a");
        assertEquals(5, list.size());
        assertEquals(1.0, list.get(0));
        assertEquals("x", list.get(2));
        assertEquals("d", ((Map<?, ?>) map.get("b")).get("c"));
    }

    @Test
    void parse_escapeDanUnicode() {
        assertEquals("a\"b\\c\ndé", MiniJson.parse("\"a\\\"b\\\\c\\nd\\u00e9\""));
    }

    @Test
    void parse_rusak_melemparIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MiniJson.parse("{\"a\":"));
        assertThrows(IllegalArgumentException.class, () -> MiniJson.parse("[1 2]"));
        assertThrows(IllegalArgumentException.class, () -> MiniJson.parse("[1] sisa"));
    }

    @Test
    void quote_lalu_parse_kembaliKeAsal() {
        String asli = "Baris 1\n\"kutip\" dan \\ garis\ttab";

        assertEquals(asli, MiniJson.parse(MiniJson.quote(asli)));
    }
}
