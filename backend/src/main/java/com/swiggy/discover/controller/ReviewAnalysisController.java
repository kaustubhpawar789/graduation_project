package com.swiggy.discover.controller;

import com.swiggy.discover.model.AnalysisReport;
import com.swiggy.discover.model.ReviewInsight;
import com.swiggy.discover.repository.AnalysisReportRepository;
import com.swiggy.discover.repository.ReviewInsightRepository;
import com.swiggy.discover.service.ReviewAnalysisService;
import com.swiggy.discover.service.ReviewIngestionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
public class ReviewAnalysisController {

    private final ReviewIngestionService ingestionService;
    private final ReviewAnalysisService analysisService;
    private final AnalysisReportRepository reportRepository;
    private final ReviewInsightRepository insightRepository;

    public ReviewAnalysisController(ReviewIngestionService ingestionService,
                                    ReviewAnalysisService analysisService,
                                    AnalysisReportRepository reportRepository,
                                    ReviewInsightRepository insightRepository) {
        this.ingestionService = ingestionService;
        this.analysisService = analysisService;
        this.reportRepository = reportRepository;
        this.insightRepository = insightRepository;
    }

    @PostMapping("/workflow/demo")
    public ResponseEntity<?> runDemoWorkflow() {
        int ingested = ingestionService.ingestFromSeedData();
        
        // In a real app this would be async, but for demo we run it sync or return a job ID.
        // Returning sync for immediate demo results
        AnalysisReport report = analysisService.runFullAnalysis("Demo Analysis " + System.currentTimeMillis());
        
        List<ReviewInsight> insights = insightRepository.findByReportId(report.getId());
        
        Map<String, Object> response = new HashMap<>();
        response.put("report", report);
        response.put("insights", insights);
        response.put("ingestedCount", ingested);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/reports")
    public ResponseEntity<?> getReports() {
        return ResponseEntity.ok(reportRepository.findAll());
    }

    @GetMapping("/reports/{id}")
    public ResponseEntity<?> getReport(@PathVariable Long id) {
        AnalysisReport report = reportRepository.findById(id).orElse(null);
        if (report == null) return ResponseEntity.notFound().build();
        
        List<ReviewInsight> insights = insightRepository.findByReportId(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("report", report);
        response.put("insights", insights);
        
        return ResponseEntity.ok(response);
    }
}
