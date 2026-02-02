package com.example.demo.kafka;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.*;

@Component
public class KafkaRoundTripTracker {
  private final Map<String, CompletableFuture<String>> pending = new ConcurrentHashMap<>();

  public CompletableFuture<String> register(String correlationId) {
    CompletableFuture<String> f = new CompletableFuture<>();
    pending.put(correlationId, f);
    return f;
  }

  public void completeIfPresent(String correlationId, String payload) {
    CompletableFuture<String> f = pending.remove(correlationId);
    if (f != null) f.complete(payload);
  }

  public void failIfPresent(String correlationId, Throwable t) {
    CompletableFuture<String> f = pending.remove(correlationId);
    if (f != null) f.completeExceptionally(t);
  }
}
