package com.swiggy.discover.controller;

import com.swiggy.discover.service.ResearchService;
import com.swiggy.discover.dto.InterviewRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
        return ResponseEntity.ok(researchService.getAllInsights());
    }

    @PostMapping("/interviews")
    public ResponseEntity<?> addInterview(@RequestBody InterviewRequest request) {
        return ResponseEntity.ok(researchService.addInterview(request));
    }
}
