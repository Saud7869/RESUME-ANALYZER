package com.resumeanalyzer.service;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class KeywordExtractorService {

    private static final Set<String> COMMON_SKILLS = Set.of(
        "java", "python", "javascript", "react", "angular", "vue", "node.js",
        "spring", "spring boot", "hibernate", "sql", "mysql", "postgresql",
        "mongodb", "aws", "azure", "docker", "kubernetes", "git", "jenkins",
        "agile", "scrum", "machine learning", "ai", "data science", "tensorflow",
        "pytorch", "html", "css", "bootstrap", "rest api", "microservices",
        "ci/cd", "devops", "linux", "windows", "excel", "powerpoint", "word"
    );

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}"
    );

    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "\\+?[0-9]{1,3}[-.\\s]?\\(?[0-9]{1,4}\\)?[-.\\s]?[0-9]{1,4}[-.\\s]?[0-9]{1,9}"
    );

    public Map<String, Object> extractKeywords(String text) {
        String normalizedText = text.toLowerCase();
        
        Map<String, Object> result = new HashMap<>();
        
        // Extract skills
        List<String> skills = extractSkills(normalizedText);
        result.put("skills", skills);
        
        // Extract education keywords
        List<String> education = extractEducation(normalizedText);
        result.put("education", education);
        
        // Extract experience keywords
        List<String> experience = extractExperience(normalizedText);
        result.put("experience", experience);
        
        // Extract contact info
        Map<String, String> contactInfo = extractContactInfo(text);
        result.put("contactInfo", contactInfo);
        
        // Extract years of experience
        int yearsOfExperience = extractYearsOfExperience(normalizedText);
        result.put("yearsOfExperience", yearsOfExperience);
        
        // Extract certifications
        List<String> certifications = extractCertifications(normalizedText);
        result.put("certifications", certifications);
        
        return result;
    }

    private List<String> extractSkills(String text) {
        return COMMON_SKILLS.stream()
                .filter(text::contains)
                .collect(Collectors.toList());
    }

    private List<String> extractEducation(String text) {
        List<String> education = new ArrayList<>();
        String[] educationKeywords = {"bachelor", "master", "phd", "doctorate", "degree", 
                                      "university", "college", "diploma", "certification"};
        
        for (String keyword : educationKeywords) {
            if (text.contains(keyword)) {
                education.add(keyword);
            }
        }
        return education;
    }

    private List<String> extractExperience(String text) {
        List<String> experience = new ArrayList<>();
        String[] experienceKeywords = {"years", "experience", "worked", "developed", 
                                       "managed", "led", "implemented", "designed"};
        
        for (String keyword : experienceKeywords) {
            if (text.contains(keyword)) {
                experience.add(keyword);
            }
        }
        return experience;
    }

    private Map<String, String> extractContactInfo(String text) {
        Map<String, String> contactInfo = new HashMap<>();
        
        // Extract email
        var emailMatcher = EMAIL_PATTERN.matcher(text);
        if (emailMatcher.find()) {
            contactInfo.put("email", emailMatcher.group());
        }
        
        // Extract phone
        var phoneMatcher = PHONE_PATTERN.matcher(text);
        if (phoneMatcher.find()) {
            contactInfo.put("phone", phoneMatcher.group());
        }
        
        return contactInfo;
    }

    private int extractYearsOfExperience(String text) {
        Pattern yearsPattern = Pattern.compile("(\\d+)\\s*(?:years?|yrs?)\\s*(?:of\\s*)?experience", 
                                               Pattern.CASE_INSENSITIVE);
        var matcher = yearsPattern.matcher(text);
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        return 0;
    }

    private List<String> extractCertifications(String text) {
        List<String> certifications = new ArrayList<>();
        String[] certKeywords = {"certified", "certification", "certificate", "pmp", 
                                 "aws certified", "google cloud", "microsoft certified"};
        
        for (String keyword : certKeywords) {
            if (text.contains(keyword)) {
                certifications.add(keyword);
            }
        }
        return certifications;
    }
}
