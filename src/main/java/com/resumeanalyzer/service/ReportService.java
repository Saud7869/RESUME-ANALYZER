package com.resumeanalyzer.service;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    public byte[] generatePDFReport(Map<String, Object> analysisResult) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        
        try (PdfWriter writer = new PdfWriter(baos);
             PdfDocument pdf = new PdfDocument(writer);
             Document document = new Document(pdf)) {
            
            // Title
            Paragraph title = new Paragraph("Resume Analysis Report")
                    .setFontSize(24)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20);
            document.add(title);
            
            // Overall Score
            double overallScore = (Double) analysisResult.get("overallScore");
            Paragraph scoreParagraph = new Paragraph(String.format("Overall Match Score: %.2f%%", overallScore))
                    .setFontSize(18)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20);
            
            if (overallScore >= 70) {
                scoreParagraph.setFontColor(ColorConstants.GREEN);
            } else if (overallScore >= 50) {
                scoreParagraph.setFontColor(ColorConstants.ORANGE);
            } else {
                scoreParagraph.setFontColor(ColorConstants.RED);
            }
            
            document.add(scoreParagraph);
            
            // Detailed Scores
            document.add(new Paragraph("Detailed Scores:").setBold().setMarginTop(20));
            
            Table scoreTable = new Table(UnitValue.createPercentArray(2)).useAllAvailableWidth();
            scoreTable.addHeaderCell("Metric");
            scoreTable.addHeaderCell("Score");
            
            scoreTable.addCell("Cosine Similarity");
            scoreTable.addCell(String.format("%.2f%%", (Double) analysisResult.get("cosineSimilarity") * 100));
            
            scoreTable.addCell("Keyword Match");
            scoreTable.addCell(String.format("%.2f%%", (Double) analysisResult.get("keywordMatch")));
            
            scoreTable.addCell("Skill Match");
            scoreTable.addCell(String.format("%.2f%%", (Double) analysisResult.get("skillMatch")));
            
            document.add(scoreTable);
            
            // Matched Keywords
            @SuppressWarnings("unchecked")
            List<String> matchedKeywords = (List<String>) analysisResult.get("matchedKeywords");
            if (matchedKeywords != null && !matchedKeywords.isEmpty()) {
                document.add(new Paragraph("Matched Keywords:").setBold().setMarginTop(20));
                Paragraph keywordsPara = new Paragraph(String.join(", ", matchedKeywords));
                document.add(keywordsPara);
            }
            
            // Missing Keywords
            @SuppressWarnings("unchecked")
            List<String> missingKeywords = (List<String>) analysisResult.get("missingKeywords");
            if (missingKeywords != null && !missingKeywords.isEmpty()) {
                document.add(new Paragraph("Missing Keywords:").setBold().setMarginTop(20));
                Paragraph missingPara = new Paragraph(String.join(", ", missingKeywords))
                        .setFontColor(ColorConstants.RED);
                document.add(missingPara);
            }
            
            // Resume Keywords
            @SuppressWarnings("unchecked")
            Map<String, Object> resumeKeywords = (Map<String, Object>) analysisResult.get("resumeKeywords");
            if (resumeKeywords != null) {
                document.add(new Paragraph("Resume Analysis:").setBold().setMarginTop(20));
                
                @SuppressWarnings("unchecked")
                List<String> skills = (List<String>) resumeKeywords.get("skills");
                if (skills != null && !skills.isEmpty()) {
                    document.add(new Paragraph("Skills: " + String.join(", ", skills)));
                }
                
                @SuppressWarnings("unchecked")
                List<String> education = (List<String>) resumeKeywords.get("education");
                if (education != null && !education.isEmpty()) {
                    document.add(new Paragraph("Education Keywords: " + String.join(", ", education)));
                }
                
                Integer yearsOfExp = (Integer) resumeKeywords.get("yearsOfExperience");
                if (yearsOfExp != null && yearsOfExp > 0) {
                    document.add(new Paragraph("Years of Experience: " + yearsOfExp));
                }
            }
            
        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF report", e);
        }
        
        return baos.toByteArray();
    }
}

