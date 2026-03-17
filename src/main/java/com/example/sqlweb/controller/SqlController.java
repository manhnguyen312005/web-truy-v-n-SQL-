package com.example.sqlweb.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

class SqlRequest {

    private String query;

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

}

@RestController
@RequestMapping("/api/sql")
public class SqlController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PostMapping("/execute")
    public ResponseEntity<?> executeQuery(@RequestBody SqlRequest request) {
        String query = request.getQuery();
        
        if (query == null || query.isBlank()) {
            return buildErrorResponse("Câu lệnh SQL không được để trống.", HttpStatus.BAD_REQUEST);
        }

        // Không cho phép thực thi hơn 1 câu lệnh
        String[] parts = query.split(";", 2);
        query = parts[0].trim();

        if (!query.toUpperCase().startsWith("SELECT")) {
            return buildErrorResponse("Chỉ cho phép thực thi câu lệnh SELECT.", HttpStatus.FORBIDDEN);
        }

        try {
            List<Map<String, Object>> result = jdbcTemplate.queryForList(query);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return buildErrorResponse(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private ResponseEntity<Map<String, String>> buildErrorResponse(String message, HttpStatus status) {
        Map<String, String> error = Map.of("error", message);
        return ResponseEntity.status(status).body(error);
    }
}
