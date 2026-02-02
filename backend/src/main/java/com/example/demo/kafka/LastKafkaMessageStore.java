package com.example.demo.kafka;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class LastKafkaMessageStore {

  public static class LastMessage {
    private final String topic;
    private final String correlationId;
    private final String payload;
    private final Instant consumedAt;

    public LastMessage(String topic, String correlationId, String payload, Instant consumedAt) {
      this.topic = topic;
      this.correlationId = correlationId;
      this.payload = payload;
      this.consumedAt = consumedAt;
    }

    public String getTopic() { return topic; }
    public String getCorrelationId() { return correlationId; }
    public String getPayload() { return payload; }
    public Instant getConsumedAt() { return consumedAt; }
  }

  private final AtomicReference<LastMessage> last = new AtomicReference<>();

  public void set(String topic, String correlationId, String payload) {
    last.set(new LastMessage(topic, correlationId, payload, Instant.now()));
  }

  public LastMessage get() {
    return last.get();
  }
}
