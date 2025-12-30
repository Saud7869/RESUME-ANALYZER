package com.resumeanalyzer.controller;

import com.resumeanalyzer.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@Controller
public class ResumeAnalyzerController {

    @Autowired
    private ResumeExtractorService resumeExtractorService;

    @Autowired
    private KeywordExtractorService keywordExtractorService;

    @Autowired
    private ScoringService scoringService;

    @Autowired
    private ReportService reportService;

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @PostMapping("/api/analyze")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> analyzeResume(
            @RequestParam("resume") MultipartFile resumeFile,
            @RequestParam("jobDescription") String jobDescription) {
        
        try {
            // Extract text from resume
            String resumeText = resumeExtractorService.extractText(resumeFile);
            
            // Extract keywords from resume
            Map<String, Object> resumeKeywords = keywordExtractorService.extractKeywords(resumeText);
            
            // Calculate match score
            Map<String, Object> matchScore = scoringService.calculateMatchScore(resumeText, jobDescription);
            
            // Combine results
            Map<String, Object> result = new HashMap<>();
            result.put("resumeText", resumeText);
            result.put("resumeKeywords", resumeKeywords);
            result.putAll(matchScore);
            result.put("fileName", resumeFile.getOriginalFilename());
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/api/generate-report")
    @ResponseBody
    public ResponseEntity<?> generateReport(@RequestBody Map<String, Object> analysisResult) {
        try {
            if (analysisResult == null || analysisResult.isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("error", "No analysis data provided");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            byte[] pdfBytes = reportService.generatePDFReport(analysisResult);
            
            if (pdfBytes == null || pdfBytes.length == 0) {
                Map<String, Object> error = new HashMap<>();
                error.put("error", "Failed to generate PDF report");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
            }
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "resume_analysis_report.pdf");
            headers.setContentLength(pdfBytes.length);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);
                    
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Error generating PDF report: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/api/health")
    @ResponseBody
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "healthy");
        return ResponseEntity.ok(response);
    }
}

