package com.ib.smurf_desk_2.client;

import com.ib.smurf_desk_2.smurf.SaveSmurfRequest;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.HttpClientErrorException;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class SmurfDeskClientTest {
    private HttpServer server;
    private SmurfDeskClient client;
    private final AtomicReference<String> requestBody = new AtomicReference<>();
    private final AtomicReference<String> requestMethod = new AtomicReference<>();
    private final UUID id = UUID.fromString("a9b75284-8564-49e1-b05e-a2e4a95c4920");

    @BeforeEach
    void startServer() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/v1/smurfs", exchange -> {
            requestMethod.set(exchange.getRequestMethod());
            requestBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            String json = "{\"id\":\"" + id + "\",\"name\":\"Smurf\",\"login\":\"smurf\","
                + "\"dateOfHire\":\"2024-01-15\",\"personnelNumber\":\"000001\"}";
            if (exchange.getRequestURI().getPath().endsWith("/missing")) {
                exchange.sendResponseHeaders(404, -1);
            } else {
                if (exchange.getRequestMethod().equals("GET")) {
                    json = "[" + json + "]";
                }
                byte[] body = json.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, body.length);
                exchange.getResponseBody().write(body);
            }
            exchange.close();
        });
        server.start();
        client = new SmurfDeskClient("http://127.0.0.1:" + server.getAddress().getPort());
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void serializesRequestAndReadsResponse() {
        var response = client.createSmurf(new SaveSmurfRequest("Smurf", "smurf", LocalDate.of(2024, 1, 15), null, null));
        assertEquals("POST", requestMethod.get());
        assertTrue(requestBody.get().contains("2024-01-15"));
        assertEquals(id, response.getId());
        assertEquals(LocalDate.of(2024, 1, 15), response.getDateOfHire());
    }

    @Test
    void readsListsAndPropagatesHttpErrors() {
        assertEquals(id, client.listSmurfs().get(0).getId());
        server.createContext("/api/v1/departments", exchange -> {
            exchange.sendResponseHeaders(404, -1);
            exchange.close();
        });
        assertThrows(HttpClientErrorException.NotFound.class, () -> client.getDepartment(id));
    }
}
