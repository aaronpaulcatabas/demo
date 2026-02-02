package com.example.demo.web;

import com.example.demo.kafka.LastKafkaMessageStore;
import com.example.demo.web.dto.VerifyAllResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class VerifyController {

  private final VerifyService service;
  private final LastKafkaMessageStore lastStore;

  @Value("${APP_IMAGE_POSTGRES:postgres:17 (Docker Official Image)}")
  private String imgPostgres;

  @Value("${APP_IMAGE_REDIS:redis:latest (Docker Official Image)}")
  private String imgRedis;

  @Value("${APP_IMAGE_KAFKA:apache/kafka:latest (ASF official image)}")
  private String imgKafka;

  @Value("${APP_IMAGE_BACKEND_BASE:eclipse-temurin:17-jre (Docker Official Image)}")
  private String imgBackend;

  public VerifyController(VerifyService service, LastKafkaMessageStore lastStore) {
    this.service = service;
    this.lastStore = lastStore;
  }

  @GetMapping("/")
  public Map<String, Object> home() {
    return Map.of(
        "message", "Demo Backend is running.",
        "endpoints", Map.of(
            "verifyAll", "/api/verify/all",
            "demoTransaction", "/api/demo/transaction",
            "buildInfo", "/api/build-info",
            "actuatorInfo", "/actuator/info"
        )
    );
  }

  @GetMapping("/api/health")
  public Map<String, Object> health() {
    return Map.of("status", "UP");
  }

  @GetMapping("/api/verify/all")
  public VerifyAllResponse verifyAll() {
    return service.verifyAll();
  }

  @PostMapping("/api/demo/transaction")
  public Map<String, Object> demoTransaction() {
    return service.runDemoTransaction();
  }

  @GetMapping("/api/kafka/last")
  public Object kafkaLast() {
    var last = lastStore.get();
    return (last == null)
        ? Map.of("status", "EMPTY", "details", "No message consumed yet.")
        : Map.of(
            "status", "OK",
            "topic", last.getTopic(),
            "correlationId", last.getCorrelationId(),
            "payload", last.getPayload(),
            "consumedAt", last.getConsumedAt().toString()
        );
  }

  @GetMapping("/api/images")
  public Map<String, Object> images() {
    return Map.of(
        "backendBase", imgBackend,
        "postgres", imgPostgres,
        "redis", imgRedis,
        "kafka", imgKafka
    );
  }
}
