package org.example.fiskeexperten;

import com.sun.net.httpserver.HttpServer;
import org.example.fiskeexperten.service.ArtforslagService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ArtforslagTest {
    private MockMultipartFile bild() throws Exception {
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB), "png", bytes);
        return new MockMultipartFile("bild", "fisk.png", "image/png", bytes.toByteArray());
    }

    @Test
    void validerarBildOchKonfiguration() throws Exception {
        var service = new ArtforslagService("", "modell", "http://localhost");
        assertThatThrownBy(() -> service.foresla(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.foresla(new MockMultipartFile("bild", "x.png", "image/png", "inte en bild".getBytes(StandardCharsets.UTF_8))))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.foresla(bild())).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("konfigurerat");
    }

    @Test
    void skickarBildOchLaserSvar() throws Exception {
        var request = new AtomicReference<String>();
        var auth = new AtomicReference<String>();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            auth.set(exchange.getRequestHeaders().getFirst("Authorization"));
            request.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] svar = "{\"choices\":[{\"message\":{\"content\":\" Abborre \"}}]}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, svar.length);
            exchange.getResponseBody().write(svar);
            exchange.close();
        });
        server.start();
        try {
            var service = new ArtforslagService("testnyckel", "testmodell", "http://127.0.0.1:" + server.getAddress().getPort() + "/");
            assertThat(service.foresla(bild())).isEqualTo("Abborre");
            assertThat(auth.get()).isEqualTo("Bearer testnyckel");
            assertThat(request.get()).contains("testmodell", "data:image/png;base64,", "image_url");
        } finally {
            server.stop(0);
        }
    }
}