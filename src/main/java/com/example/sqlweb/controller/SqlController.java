package com.example.sqlweb.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/sql")
public class SqlController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PostMapping("/execute")
    public ResponseEntity<?> executeQuery(@RequestBody SqlRequest request) {
        String sql = request.getQuery();

        if (sql == null || sql.trim().isEmpty()) {
            return buildErrorResponse("Câu lệnh SQL không được để trống.", HttpStatus.BAD_REQUEST);
        }

        String upperSql = sql.trim().toUpperCase();

        if (!upperSql.startsWith("SELECT")) {
            return buildErrorResponse("Chỉ cho phép thực thi câu lệnh SELECT.", HttpStatus.FORBIDDEN);
        }

        if (upperSql.contains("DROP") || upperSql.contains("DELETE") ||
            upperSql.contains("UPDATE") || upperSql.contains("INSERT")) {
            return buildErrorResponse("Phát hiện từ khóa nguy hiểm. Truy vấn bị từ chối.", HttpStatus.FORBIDDEN);
        }

        try {
            List<Map<String, Object>> result = jdbcTemplate.queryForList(sql);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return buildErrorResponse("Lỗi thực thi SQL: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private ResponseEntity<Map<String, String>> buildErrorResponse(String message, HttpStatus status) {
        Map<String, String> error = new HashMap<>();
        error.put("error", message);
        return ResponseEntity.status(status).body(error);
    }
}

class SqlRequest {
    private String query;

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }
}