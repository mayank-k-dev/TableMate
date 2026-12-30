package com.restaurant.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.sql.DataSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

  private final DataSource dataSource;

  public HealthController(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  @GetMapping("/api/health")
  public Map<String, String> health() {
    return Map.of("status", "UP", "application", "Restaurant Management System");
  }

  @GetMapping("/api/health/db")
  public ResponseEntity<Map<String, Object>> databaseHealth() {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("application", "Restaurant Management System");
    try (Connection conn = dataSource.getConnection();
         PreparedStatement stmt = conn.prepareStatement("SELECT 1");
         ResultSet rs = stmt.executeQuery()) {
      boolean ok = rs.next() && rs.getInt(1) == 1;
      body.put("status", ok ? "UP" : "DOWN");
      body.put("database", ok ? "UP" : "DOWN");
      return ResponseEntity.status(ok ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE).body(body);
    } catch (Exception ex) {
      body.put("status", "DOWN");
      body.put("database", "DOWN");
      return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }
  }
}
