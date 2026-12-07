package org.example.fiskeexperten;

import org.example.fiskeexperten.service.BildTyp;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

/** BildTyp ska känna igen riktiga bilder på innehållet och neka allt annat. */
class BildTypTest {

    private static byte[] bytes(int... v) {
        byte[] b = new byte[v.length];
        for (int i = 0; i < v.length; i++) b[i] = (byte) v[i];
        return b;
    }

    private static byte[] text(String s) {
        return s.getBytes(StandardCharsets.US_ASCII);
    }

    @Test
    void kannerIgenVanligaBildformat() {
        assertThat(BildTyp.identifiera(bytes(0xFF, 0xD8, 0xFF, 0xE0, 0, 0x10, 'J', 'F', 'I', 'F', 0, 1))).hasValue("image/jpeg");
        assertThat(BildTyp.identifiera(bytes(0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0x0D))).hasValue("image/png");
        assertThat(BildTyp.identifiera(text("GIF89a......"))).hasValue("image/gif");
        assertThat(BildTyp.identifiera(text("RIFF\0\0\0\0WEBP"))).hasValue("image/webp");
        assertThat(BildTyp.identifiera(text("\0\0\0\u0018ftypheic"))).hasValue("image/heic");
        assertThat(BildTyp.identifiera(text("\0\0\0\u0018ftypmif1"))).hasValue("image/heif");
    }

    @Test
    void textfilMarktSomBildNekas() {
        assertThat(BildTyp.identifiera(text("hej, jag är ingen bild"))).isEmpty();
    }

    @Test
    void svgNekas() {
        assertThat(BildTyp.identifiera(text("<svg xmlns=\"http://www.w3.org/2000/svg\"><script>"))).isEmpty();
    }

    @Test
    void forKortFilNekas() {
        assertThat(BildTyp.identifiera(bytes(0x89, 'P'))).isEmpty();
        assertThat(BildTyp.identifiera(new byte[0])).isEmpty();
    }
}
