# AI-Powered Resume Analyzer

A Java-based web application that analyzes resumes (PDF/DOCX) and matches them against job descriptions to calculate a job match score using AI and NLP techniques.

## Features

- **Resume Text Extraction**: Extracts text from PDF and DOCX files using Apache POI and PDFBox
- **Keyword & Skill Matching**: Identifies and matches keywords and skills between resume and job description
- **Scoring Algorithm**: Uses TF-IDF and cosine similarity to calculate match scores
- **HR Recruiter Dashboard**: Beautiful, modern web interface for recruiters
- **PDF Report Export**: Generates detailed analysis reports in PDF format

## Technology Stack

- **Backend**: Spring Boot 3.1.5 (Java 17)
- **Frontend**: HTML5, CSS3, JavaScript
- **PDF Processing**: Apache PDFBox 3.0.0
- **DOCX Processing**: Apache POI 5.2.4
- **NLP/ML**: Apache Commons Math for cosine similarity, custom TF-IDF implementation
- **PDF Generation**: iText 7

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

## Installation

### Quick Start (Recommended)

**Single command to run the application:**

**Windows (Command Prompt):**
```bash
run.bat
```

**Windows (PowerShell):**
```powershell
.\run.ps1
```

This script will:
- Automatically find and configure Java
- Build the project if needed
- Start the server on http://localhost:8080

### Manual Installation

1. **Navigate to the project directory**:
   ```bash
   cd resume-analyzer
   ```

2. **Build the project**:
   ```bash
   mvn clean install
   ```
   Or using Maven wrapper:
   ```bash
   .\mvnw.cmd clean package
   ```

3. **Run the application**:
   ```bash
   mvn spring-boot:run
   ```
   Or directly:
   ```bash
   java -jar target\resume-analyzer-1.0.0.jar
   ```

4. **Open your browser** and navigate to:
   ```
   http://localhost:8080
   ```

## Usage

### Analyzing a Resume

1. **Upload Resume**: 
   - Click on the upload area or drag and drop a PDF or DOCX file
   - Supported formats: `.pdf`, `.docx`, `.doc`

2. **Enter Job Description**:
   - Paste the job description in the text area
   - Include key requirements, skills, and qualifications

3. **Analyze**:
   - Click the "Analyze Resume" button
   - Wait for the analysis to complete

4. **View Results**:
   - Overall match score (0-100%)
   - Cosine similarity score
   - Keyword match percentage
   - Skill match percentage
   - Matched keywords list
   - Missing keywords list
   - Extracted resume information

5. **Export Report**:
   - Click "Export PDF Report" to download a detailed analysis report

## API Endpoints

### POST `/api/analyze`
Analyzes a resume against a job description.

**Request:**
- `resume`: MultipartFile (PDF or DOCX)
- `jobDescription`: String

**Response:**
```json
{
  "overallScore": 75.5,
  "cosineSimilarity": 0.82,
  "keywordMatch": 70.0,
  "skillMatch": 80.0,
  "matchedKeywords": ["java", "spring", "aws"],
  "missingKeywords": ["docker", "kubernetes"],
  "resumeKeywords": {
    "skills": ["java", "spring", "sql"],
    "education": ["bachelor", "degree"],
    "yearsOfExperience": 5,
    "certifications": ["aws certified"]
  }
}
```

### POST `/api/generate-report`
Generates a PDF report from analysis results.

**Request:** JSON body with analysis results

**Response:** PDF file download

### GET `/api/health`
Health check endpoint.

## Project Structure

```
resume-analyzer/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── resumeanalyzer/
│   │   │           ├── ResumeAnalyzerApplication.java
│   │   │           ├── controller/
│   │   │           │   └── ResumeAnalyzerController.java
│   │   │           └── service/
│   │   │               ├── ResumeExtractorService.java
│   │   │               ├── KeywordExtractorService.java
│   │   │               ├── ScoringService.java
│   │   │               └── ReportService.java
│   │   ├── resources/
│   │       ├── templates/
│   │       │   └── index.html
│   │       ├── static/
│   │       │   ├── css/
│   │       │   │   └── style.css
│   │       │   └── js/
│   │       │       └── script.js
│   │       └── application.properties
│   └── test/
└── pom.xml
```

## How It Works

### 1. Text Extraction
- **PDF**: Uses Apache PDFBox to extract text from PDF files
- **DOCX**: Uses Apache POI to extract text from Word documents

### 2. Keyword Extraction
- Extracts skills, education keywords, experience indicators
- Identifies contact information (email, phone)
- Detects years of experience
- Finds certifications

### 3. Scoring Algorithm
- **TF-IDF**: Calculates term frequency-inverse document frequency for both resume and job description
- **Cosine Similarity**: Measures the similarity between resume and job description vectors
- **Keyword Match**: Percentage of job description keywords found in resume
- **Skill Match**: Percentage of required skills found in resume
- **Overall Score**: Weighted combination of all metrics (40% cosine, 30% keyword, 30% skill)

### 4. Report Generation
- Uses iText 7 to generate professional PDF reports
- Includes all analysis metrics and recommendations

## Customization

### Adding More Skills
Edit the `COMMON_SKILLS` set in `KeywordExtractorService.java` and `ScoringService.java`.

### Adjusting Score Weights
Modify the weights in the `calculateMatchScore` method in `ScoringService.java`:
```java
double overallScore = (cosineSimilarity * 40 + keywordMatch * 30 + skillMatch * 30);
```

### File Size Limits
Adjust in `application.properties`:
```properties
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
```

## Limitations

- Text extraction quality depends on the resume format
- Some complex PDF layouts may not extract perfectly
- The scoring algorithm uses a simplified TF-IDF implementation
- For production use, consider using a larger skill database and more sophisticated NLP models

## Future Enhancements

- Integration with job boards and ATS systems
- Machine learning model training on historical hiring data
- Support for more file formats (RTF, TXT)
- Multi-language support
- Batch processing for multiple resumes
- Integration with LinkedIn API
- Advanced NLP using BERT or similar models

## License

This project is open source and available for educational purposes.

## Contributing

Contributions are welcome! Feel free to submit issues or pull requests.

