package com.swiggy.discover.controller;

import com.swiggy.discover.service.ResearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/research")
public class ResearchController {

    private final ResearchService researchService;

    public ResearchController(ResearchService researchService) {
        this.researchService = researchService;
    }

    @GetMapping("/interviews")
    public ResponseEntity<?> getInterviews() {
        return ResponseEntity.ok(researchService.getAllInterviews());
    }

    @GetMapping("/interviews/{id}")
    public ResponseEntity<?> getInterview(@PathVariable Long id) {
        return ResponseEntity.ok(researchService.getInterviewDetails(id));
    }

    @GetMapping("/validation-matrix")
    public ResponseEntity<?> getValidationMatrix() {
        // In a real app, this would dynamically correlate AI ReviewInsights with human InterviewInsights.
        // For the MVP, we just return the raw insights from the qualitative research to display on the matrix.
        return ResponseEntity.ok(researchService.getAllInsights());
    }
}
