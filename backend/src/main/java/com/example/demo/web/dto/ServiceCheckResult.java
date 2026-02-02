package com.example.demo.web.dto;

import java.time.Instant;
import java.util.Map;

public class ServiceCheckResult {
  private String name;
  private String status;
  private long latencyMs;
  private String details;
  private Instant checkedAt;
  private Map<String, Object> meta;

  public ServiceCheckResult() {}

  public ServiceCheckResult(String name, String status, long latencyMs, String details, Instant checkedAt, Map<String, Object> meta) {
    this.name = name;
    this.status = status;
    this.latencyMs = latencyMs;
    this.details = details;
    this.checkedAt = checkedAt;
    this.meta = meta;
  }

  public String getName() { return name; }
  public String getStatus() { return status; }
  public long getLatencyMs() { return latencyMs; }
  public String getDetails() { return details; }
  public Instant getCheckedAt() { return checkedAt; }
  public Map<String, Object> getMeta() { return meta; }

  public void setName(String name) { this.name = name; }
  public void setStatus(String status) { this.status = status; }
  public void setLatencyMs(long latencyMs) { this.latencyMs = latencyMs; }
  public void setDetails(String details) { this.details = details; }
  public void setCheckedAt(Instant checkedAt) { this.checkedAt = checkedAt; }
  public void setMeta(Map<String, Object> meta) { this.meta = meta; }
}
