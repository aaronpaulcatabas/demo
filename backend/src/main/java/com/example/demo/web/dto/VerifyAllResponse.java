package com.example.demo.web.dto;

import java.time.Instant;
import java.util.List;

public class VerifyAllResponse {
  private String overallStatus;
  private Instant timestamp;
  private List<ServiceCheckResult> checks;

  public VerifyAllResponse() {}

  public VerifyAllResponse(String overallStatus, Instant timestamp, List<ServiceCheckResult> checks) {
    this.overallStatus = overallStatus;
    this.timestamp = timestamp;
    this.checks = checks;
  }

  public String getOverallStatus() { return overallStatus; }
  public Instant getTimestamp() { return timestamp; }
  public List<ServiceCheckResult> getChecks() { return checks; }

  public void setOverallStatus(String overallStatus) { this.overallStatus = overallStatus; }
  public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
  public void setChecks(List<ServiceCheckResult> checks) { this.checks = checks; }
}
