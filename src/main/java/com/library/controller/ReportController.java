
package com.library.controller;

import java.sql.SQLException;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.library.service.LibraryService;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final LibraryService libraryService;

    // Constructor injection
    public ReportController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    // Generate and retrieve the library report
    @GetMapping
    public ResponseEntity<Map<String, Integer>> generateLibraryReport()
            throws SQLException {

        Map<String, Integer> report = libraryService.generateLibraryReport();

        return ResponseEntity.ok(report);
    }
}
