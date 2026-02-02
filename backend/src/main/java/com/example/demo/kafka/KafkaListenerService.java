package com.example.demo.kafka;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaListenerService {

  private final KafkaRoundTripTracker tracker;
  private final LastKafkaMessageStore store;

  @Value("${app.topic:demo-topic}")
  private String topic;

  public KafkaListenerService(KafkaRoundTripTracker tracker, LastKafkaMessageStore store) {
    this.tracker = tracker;
    this.store = store;
  }

  // Message format: correlationId|payload
  @KafkaListener(topics = "${app.topic}")
  public void onMessage(String message) {
    if (message == null) return;
    int idx = message.indexOf('|');
    if (idx <= 0) return;

    String correlationId = message.substring(0, idx);
    String payload = message.substring(idx + 1);

    store.set(topic, correlationId, payload);
    tracker.completeIfPresent(correlationId, payload);
  }
}
