package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.ApiVersionInserter;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT, properties = "server.port=9999")
class HelloControllerTest {

    private static final String BASE_URL = "http://localhost:9999";
    private final RestClient restClient = RestClient.builder().baseUrl(BASE_URL).apiVersionInserter(ApiVersionInserter.useHeader("API-Version")).build();

    @Test
    void testHelloEndpointVersion1() {
        String response = restClient.get()
                .uri("/hello")
                .apiVersion("1.0.0")
                .retrieve()
                .body(String.class);

        assertEquals("hello SpringBoot 1.0.0", response);
    }

    @Test
    void testHelloEndpointVersion2() {
        String response = restClient.get()
                .uri("/hello")
                .apiVersion("2.0.0").retrieve()
                .body(String.class);

        assertEquals("hello SpringBoot 2.0.0", response);
    }

    @Test
    void testHelloEndpointWithoutVersion() {
        try {
            ResponseEntity<String> response = restClient.get()
                    .uri("/hello")
                    .retrieve()
                    .toEntity(String.class);
        }catch (Exception e) {
            assertTrue(e.getMessage().contains("400"));
            return;
        }
        fail("Expected exception was not thrown");;
    }
}
