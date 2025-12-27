package com.resumeanalyzer.service;

import org.apache.commons.math3.linear.ArrayRealVector;
import org.apache.commons.math3.linear.RealVector;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ScoringService {

    public Map<String, Object> calculateMatchScore(String resumeText, String jobDescription) {
        // Normalize texts
        String normalizedResume = resumeText.toLowerCase();
        String normalizedJobDesc = jobDescription.toLowerCase();
        
        // Extract keywords from both
        Set<String> resumeKeywords = extractKeywords(normalizedResume);
        Set<String> jobKeywords = extractKeywords(normalizedJobDesc);
        
        // Calculate TF-IDF vectors
        Map<String, Double> resumeTfIdf = calculateTfIdf(normalizedResume, resumeKeywords);
        Map<String, Double> jobTfIdf = calculateTfIdf(normalizedJobDesc, jobKeywords);
        
        // Calculate cosine similarity
        double cosineSimilarity = calculateCosineSimilarity(resumeTfIdf, jobTfIdf, resumeKeywords, jobKeywords);
        
        // Calculate keyword match percentage
        Set<String> commonKeywords = new HashSet<>(resumeKeywords);
        commonKeywords.retainAll(jobKeywords);
        double keywordMatch = jobKeywords.isEmpty() ? 0 : 
            (double) commonKeywords.size() / jobKeywords.size() * 100;
        
        // Calculate skill match
        double skillMatch = calculateSkillMatch(normalizedResume, normalizedJobDesc);
        
        // Overall score (weighted average)
        double overallScore = (cosineSimilarity * 40 + keywordMatch * 30 + skillMatch * 30);
        
        Map<String, Object> result = new HashMap<>();
        result.put("overallScore", Math.round(overallScore * 100.0) / 100.0);
        result.put("cosineSimilarity", Math.round(cosineSimilarity * 100.0) / 100.0);
        result.put("keywordMatch", Math.round(keywordMatch * 100.0) / 100.0);
        result.put("skillMatch", Math.round(skillMatch * 100.0) / 100.0);
        result.put("matchedKeywords", new ArrayList<>(commonKeywords));
        result.put("missingKeywords", new ArrayList<>(jobKeywords.stream()
                .filter(k -> !resumeKeywords.contains(k))
                .collect(Collectors.toList())));
        
        return result;
    }

    private Set<String> extractKeywords(String text) {
        // Remove punctuation and split into words
        String[] words = text.replaceAll("[^a-zA-Z0-9\\s]", " ").split("\\s+");
        
        // Filter out common stop words
        Set<String> stopWords = Set.of("the", "a", "an", "and", "or", "but", "in", "on", 
                                       "at", "to", "for", "of", "with", "by", "is", "are", 
                                       "was", "were", "be", "been", "have", "has", "had");
        
        return Arrays.stream(words)
                .filter(word -> word.length() > 2)
                .filter(word -> !stopWords.contains(word.toLowerCase()))
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
    }

    private Map<String, Double> calculateTfIdf(String text, Set<String> keywords) {
        Map<String, Double> tfIdf = new HashMap<>();
        String[] words = text.split("\\s+");
        int totalWords = words.length;
        
        for (String keyword : keywords) {
            // Term Frequency
            long termCount = Arrays.stream(words)
                    .map(String::toLowerCase)
                    .filter(word -> word.contains(keyword.toLowerCase()))
                    .count();
            
            double tf = totalWords > 0 ? (double) termCount / totalWords : 0;
            
            // Simple IDF (inverse document frequency)
            // In a real implementation, you'd use a corpus of documents
            double idf = Math.log(2.0 / (1.0 + (termCount > 0 ? 1 : 0)));
            
            tfIdf.put(keyword, tf * idf);
        }
        
        return tfIdf;
    }

    private double calculateCosineSimilarity(Map<String, Double> vector1, 
                                             Map<String, Double> vector2,
                                             Set<String> keywords1, 
                                             Set<String> keywords2) {
        Set<String> allKeywords = new HashSet<>(keywords1);
        allKeywords.addAll(keywords2);
        
        if (allKeywords.isEmpty()) {
            return 0.0;
        }
        
        double[] v1 = new double[allKeywords.size()];
        double[] v2 = new double[allKeywords.size()];
        
        int index = 0;
        for (String keyword : allKeywords) {
            v1[index] = vector1.getOrDefault(keyword, 0.0);
            v2[index] = vector2.getOrDefault(keyword, 0.0);
            index++;
        }
        
        RealVector vec1 = new ArrayRealVector(v1);
        RealVector vec2 = new ArrayRealVector(v2);
        
        double dotProduct = vec1.dotProduct(vec2);
        double norm1 = vec1.getNorm();
        double norm2 = vec2.getNorm();
        
        if (norm1 == 0 || norm2 == 0) {
            return 0.0;
        }
        
        return dotProduct / (norm1 * norm2);
    }

    private double calculateSkillMatch(String resumeText, String jobDescription) {
        // Extract skills from both texts
        Set<String> resumeSkills = extractSkills(resumeText);
        Set<String> jobSkills = extractSkills(jobDescription);
        
        if (jobSkills.isEmpty()) {
            return 0.0;
        }
        
        Set<String> commonSkills = new HashSet<>(resumeSkills);
        commonSkills.retainAll(jobSkills);
        
        return (double) commonSkills.size() / jobSkills.size() * 100.0;
    }

    private Set<String> extractSkills(String text) {
        Set<String> commonSkills = Set.of(
            "java", "python", "javascript", "react", "angular", "vue", "node.js",
            "spring", "spring boot", "hibernate", "sql", "mysql", "postgresql",
            "mongodb", "aws", "azure", "docker", "kubernetes", "git", "jenkins",
            "agile", "scrum", "machine learning", "ai", "data science", "tensorflow",
            "pytorch", "html", "css", "bootstrap", "rest api", "microservices",
            "ci/cd", "devops", "linux", "windows", "excel", "powerpoint", "word",
            "c++", "c#", ".net", "php", "ruby", "go", "rust", "swift", "kotlin"
        );
        
        return commonSkills.stream()
                .filter(text::contains)
                .collect(Collectors.toSet());
    }
}

