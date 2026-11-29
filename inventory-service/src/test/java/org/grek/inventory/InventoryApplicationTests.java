package org.grek.inventory;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import java.util.HashMap;
import java.util.List;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.TimeUnit;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.grek.inventory.infrastructure.messaging.OrderPlacedEvent;
import org.grek.inventory.infrastructure.messaging.EventType;
import tools.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest(classes = InventoryApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"spring.datasource.url=jdbc:h2:mem:inventory-test", "spring.jpa.hibernate.ddl-auto=create-drop"})
@ActiveProfiles("test")
@EmbeddedKafka(partitions = 3, topics = {"inventory.events.v1", "orders.events.v1", "orders.events.v1.DLT",
        "orders.cancelled.v1", "orders.cancelled.v1.DLT"})
@DirtiesContext
class InventoryApplicationTests {
    @Value("${local.server.port}")
    int port;
    @Autowired
    JsonMapper json;
    @Autowired
    KafkaTemplate<String, String> kafka;
    @Autowired
    EmbeddedKafkaBroker broker;

    @Test
    void exposesSwaggerUiAndTheStockSetupContractWithUsableExamples() throws Exception {
        var response = request("GET", "/v3/api-docs", null);
        assertThat(response.statusCode()).isEqualTo(200);
        var document = json.readTree(response.body());
        assertThat(document.get("info").get("title").asString()).isEqualTo("API magazynu");
        assertThat(document.get("paths").get("/inventory/{productId}").has("put")).isTrue();
        assertThat(document.get("paths").has("/actuator/shutdown")).isFalse();
        var properties = document.get("components").get("schemas").get("UpdateStockRequest").get("properties");
        assertThat(properties.get("availableQuantity").get("example").asInt()).isEqualTo(10);
        var ui = request("GET", "/swagger-ui/index.html", null);
        assertThat(ui.statusCode()).isEqualTo(200);
        assertThat(ui.body()).contains("swagger-ui-bundle.js");
    }

    @Test
    void storesAndReadsInventoryInItsOwnDatabase() throws Exception {
        String product = "PRODUCT-" + UUID.randomUUID();
        assertThat(request("PUT", "/inventory/" + product, "{\"availableQuantity\":7}").statusCode()).isEqualTo(200);
        var response = request("GET", "/inventory/" + product, null);
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(json.readTree(response.body()).get("availableQuantity").asInt()).isEqualTo(7);
        assertThat(request("PUT", "/inventory/" + product, "{\"availableQuantity\":0}").statusCode()).isEqualTo(200);
        assertThat(json.readTree(request("GET", "/inventory/" + product, null).body())
                .get("availableQuantity").asInt()).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"availableQuantity\":-1}", "{}", "{\"availableQuantity\":null}"})
    void rejectsInvalidStock(String body) throws Exception {
        assertThat(request("PUT", "/inventory/INVALID", body).statusCode()).isEqualTo(400);
    }

    @Test
    void returns404ForAnUnknownProduct() throws Exception {
        assertThat(request("GET", "/inventory/UNKNOWN-" + UUID.randomUUID(), null).statusCode()).isEqualTo(404);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 10})
    void reactsToAnOrderAndPublishesTheReservationResult(int available) throws Exception {
        String product = "KAFKA-" + UUID.randomUUID();
        request("PUT", "/inventory/" + product, "{\"availableQuantity\":" + available + "}");
        var order = new OrderPlacedEvent(UUID.randomUUID(), EventType.ORDER_PLACED, 1, Instant.now(), UUID.randomUUID(), product, 2);
        try (var consumer = new KafkaConsumer<String, String>(consumerConfiguration())) {
            consumer.subscribe(List.of("inventory.events.v1"));
            kafka.send("orders.events.v1", order.orderId().toString(), json.writeValueAsString(order)).get(10, TimeUnit.SECONDS);
            JsonNode result = null;
            long deadline = System.nanoTime() + Duration.ofSeconds(15).toNanos();
            while (result == null && System.nanoTime() < deadline) {
                for (var record : consumer.poll(Duration.ofMillis(500))) {
                    var candidate = json.readTree(record.value());
                    if (candidate.get("orderId").asString().equals(order.orderId().toString())) { result = candidate; }
                }
            }
            assertThat(result).isNotNull();
            assertThat(result.get("eventType").asString()).isEqualTo(available >= 2 ? "StockReserved" : "StockRejected");
            int expectedStock = available >= 2 ? available - 2 : available;
            assertThat(json.readTree(request("GET", "/inventory/" + product, null).body())
                    .get("availableQuantity").asInt()).isEqualTo(expectedStock);
        }
    }

    @Test
    void malformedInputGoesToTheDeadLetterTopic() throws Exception {
        try (var consumer = new KafkaConsumer<String, String>(consumerConfiguration())) {
            consumer.subscribe(List.of("orders.events.v1.DLT"));
            kafka.send("orders.events.v1", "invalid", "not-json").get(10, TimeUnit.SECONDS);
            var failed = KafkaTestUtils.getSingleRecord(consumer, "orders.events.v1.DLT", Duration.ofSeconds(15));
            assertThat(failed.value()).isEqualTo("not-json");
        }
    }

    private HashMap<String, Object> consumerConfiguration() {
        var configuration = new HashMap<String, Object>();
        configuration.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, broker.getBrokersAsString());
        configuration.put(ConsumerConfig.GROUP_ID_CONFIG, "verification-" + UUID.randomUUID());
        configuration.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        configuration.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        configuration.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        configuration.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        return configuration;
    }

    private HttpResponse<String> request(String method, String path, String body) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
        if (body == null) {
            builder.GET();
        } else {
            builder.header("Content-Type", "application/json").method(method, HttpRequest.BodyPublishers.ofString(body));
        }
        try (var client = HttpClient.newHttpClient()) {
            return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        }
    }
}
