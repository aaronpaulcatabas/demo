package com.example.demo.web;

import com.example.demo.db.ValidationRecord;
import com.example.demo.db.ValidationRecordRepository;
import com.example.demo.kafka.KafkaRoundTripTracker;
import com.example.demo.web.dto.ServiceCheckResult;
import com.example.demo.web.dto.VerifyAllResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
public class VerifyService {

  private final JdbcTemplate jdbcTemplate;
  private final StringRedisTemplate redis;
  private final KafkaTemplate<String, String> kafka;
  private final KafkaRoundTripTracker tracker;
  private final ValidationRecordRepository repo;

  @Value("${app.topic:demo-topic}")
  private String topic;

  public VerifyService(JdbcTemplate jdbcTemplate,
                       StringRedisTemplate redis,
                       KafkaTemplate<String, String> kafka,
                       KafkaRoundTripTracker tracker,
                       ValidationRecordRepository repo) {
    this.jdbcTemplate = jdbcTemplate;
    this.redis = redis;
    this.kafka = kafka;
    this.tracker = tracker;
    this.repo = repo;
  }

  public VerifyAllResponse verifyAll() {
    List<ServiceCheckResult> checks = new ArrayList<>();
    checks.add(verifyBackend());
    checks.add(verifyPostgres());
    checks.add(verifyRedis());
    checks.add(verifyKafkaRoundTrip());

    boolean allUp = checks.stream().allMatch(c -> "UP".equalsIgnoreCase(c.getStatus()));
    return new VerifyAllResponse(allUp ? "UP" : "DOWN", Instant.now(), checks);
  }

  private ServiceCheckResult verifyBackend() {
    return new ServiceCheckResult(
        "backend",
        "UP",
        1,
        "Spring Boot is responding",
        Instant.now(),
        Map.of("port", 8080)
    );
  }

  private ServiceCheckResult verifyPostgres() {
    long start = System.nanoTime();
    try {
      Integer one = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
      ValidationRecord rec = repo.save(new ValidationRecord("postgres", "UP", "SELECT 1 -> " + one));
      long ms = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
      return new ServiceCheckResult("postgres", "UP", ms,
          "SELECT 1 -> " + one + "; saved validation_records id=" + rec.getId(),
          Instant.now(),
          Map.of("database", "appdb", "table", "validation_records"));
    } catch (Exception e) {
      long ms = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
      return new ServiceCheckResult("postgres", "DOWN", ms,
          e.getClass().getSimpleName() + ": " + e.getMessage(),
          Instant.now(),
          Map.of("database", "appdb"));
    }
  }

  private ServiceCheckResult verifyRedis() {
    long start = System.nanoTime();
    try {
      String key = "demo:ping";
      String val = "pong@" + Instant.now();
      redis.opsForValue().set(key, val, java.time.Duration.ofSeconds(30));
      String got = redis.opsForValue().get(key);

      repo.save(new ValidationRecord("redis", "UP", "SET/GET ok; value=" + got));

      long ms = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
      return new ServiceCheckResult("redis", "UP", ms,
          "SET/GET ok; value=" + got + " (TTL ~30s)",
          Instant.now(),
          Map.of("key", key));
    } catch (Exception e) {
      long ms = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
      return new ServiceCheckResult("redis", "DOWN", ms,
          e.getClass().getSimpleName() + ": " + e.getMessage(),
          Instant.now(),
          Map.of());
    }
  }

  private ServiceCheckResult verifyKafkaRoundTrip() {
    long start = System.nanoTime();
    String correlationId = UUID.randomUUID().toString();
    String payload = "hello@" + Instant.now();
    String msg = correlationId + "|" + payload;

    try {
      var future = tracker.register(correlationId);
      kafka.send(topic, correlationId, msg);
      String received = future.get(10, TimeUnit.SECONDS);

      repo.save(new ValidationRecord("kafka", "UP", "Produced & consumed ok; payload=" + received));

      long ms = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
      return new ServiceCheckResult("kafka", "UP", ms,
          "Produced & consumed ok; payload=" + received,
          Instant.now(),
          Map.of("topic", topic, "correlationId", correlationId));
    } catch (Exception e) {
      tracker.failIfPresent(correlationId, e);
      long ms = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
      return new ServiceCheckResult("kafka", "DOWN", ms,
          e.getClass().getSimpleName() + ": " + e.getMessage(),
          Instant.now(),
          Map.of("topic", topic, "correlationId", correlationId));
    }
  }

  public Map<String, Object> runDemoTransaction() {
    VerifyAllResponse verify = verifyAll();
    return Map.of(
        "overallStatus", verify.getOverallStatus(),
        "timestamp", verify.getTimestamp().toString(),
        "checks", verify.getChecks(),
        "message", "Demo transaction completed (DB + Cache + Kafka round-trip)."
    );
  }
}
