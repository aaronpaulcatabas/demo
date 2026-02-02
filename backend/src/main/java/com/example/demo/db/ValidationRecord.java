package com.example.demo.db;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "validation_records")
public class ValidationRecord {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String checkName;

  @Column(nullable = false)
  private String status;

  @Column(nullable = false, length = 1000)
  private String details;

  @Column(nullable = false)
  private Instant createdAt = Instant.now();

  public ValidationRecord() {}

  public ValidationRecord(String checkName, String status, String details) {
    this.checkName = checkName;
    this.status = status;
    this.details = details;
    this.createdAt = Instant.now();
  }

  public Long getId() { return id; }
  public String getCheckName() { return checkName; }
  public String getStatus() { return status; }
  public String getDetails() { return details; }
  public Instant getCreatedAt() { return createdAt; }

  public void setId(Long id) { this.id = id; }
  public void setCheckName(String checkName) { this.checkName = checkName; }
  public void setStatus(String status) { this.status = status; }
  public void setDetails(String details) { this.details = details; }
  public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
