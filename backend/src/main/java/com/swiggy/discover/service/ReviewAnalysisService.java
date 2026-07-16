package com.swiggy.discover.service;

import com.swiggy.discover.ai.ThemeExtractionAgent;
import com.swiggy.discover.dto.ThemeResult;
import com.swiggy.discover.model.AnalysisReport;
import com.swiggy.discover.model.Review;
import com.swiggy.discover.model.ReviewInsight;
import com.swiggy.discover.repository.AnalysisReportRepository;
import com.swiggy.discover.repository.ReviewInsightRepository;
import com.swiggy.discover.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReviewAnalysisService {

    private final ReviewRepository reviewRepository;
    private final AnalysisReportRepository reportRepository;
    private final ReviewInsightRepository insightRepository;
    private final ThemeExtractionAgent themeAgent;
    private final QuoteValidationService quoteValidationService;
    private final ReviewIngestionService ingestionService;

    public ReviewAnalysisService(ReviewRepository reviewRepository,
                                 AnalysisReportRepository reportRepository,
                                 ReviewInsightRepository insightRepository,
                                 ThemeExtractionAgent themeAgent,
                                 QuoteValidationService quoteValidationService,
                                 ReviewIngestionService ingestionService) {
        this.reviewRepository = reviewRepository;
        this.reportRepository = reportRepository;
        this.insightRepository = insightRepository;
        this.themeAgent = themeAgent;
        this.quoteValidationService = quoteValidationService;
        this.ingestionService = ingestionService;
    }

    @Transactional
    public AnalysisReport runFullAnalysis(String reportTitle) {
        // Step 1: Real-time Ingestion
        List<Review> unprocessed = ingestionService.ingestRealTimeData();
        if (unprocessed.isEmpty()) {
            throw new RuntimeException("No reviews were found on Reddit or App Store.");
        }

        AnalysisReport report = new AnalysisReport();
        report.setTitle(reportTitle);
        report.setGeneratedAt(LocalDateTime.now());
        report.setStatus("PROCESSING");
        report.setTotalReviewsAnalyzed(unprocessed.size());
        report = reportRepository.save(report);

        try {
            // Extract themes via AI Agent
            List<ThemeResult> themes = themeAgent.extractThemes(unprocessed);

            // Process, validate quotes and save insights
            for (ThemeResult tr : themes) {
                ReviewInsight insight = new ReviewInsight();
                insight.setReportId(report.getId());
                insight.setTheme(tr.getTheme_name());
                insight.setInsightText(tr.getDescription());
                insight.setSentiment(tr.getSentiment());
                insight.setConfidence(tr.getConfidence());
                
                // Validate quotes
                List<String> validQuotes = new ArrayList<>();
                for (String q : tr.getSupporting_quotes()) {
                    if (quoteValidationService.validateQuote(q, unprocessed) == QuoteValidationResult.VERIFIED) {
                        validQuotes.add(q);
                    }
                }
                insight.setSupportingQuotes(String.join("||", validQuotes));
                insightRepository.save(insight);
            }

            // Mark reviews as processed
            for (Review r : unprocessed) {
                r.setIsProcessed(true);
                reviewRepository.save(r);
            }

            report.setStatus("COMPLETED");
            report.setSummary("Extracted " + themes.size() + " themes from " + unprocessed.size() + " reviews.");
        } catch (Exception e) {
            report.setStatus("FAILED");
            report.setSummary(e.getMessage());
        }
        
        return reportRepository.save(report);
    }
}
