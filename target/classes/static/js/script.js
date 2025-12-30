let analysisData = null;

// File upload handling
const fileUploadArea = document.getElementById('file-upload-area');
const resumeFileInput = document.getElementById('resume-file');
const fileNameDiv = document.getElementById('file-name');
const analyzeBtn = document.getElementById('analyze-btn');
const jobDescriptionTextarea = document.getElementById('job-description');

fileUploadArea.addEventListener('click', () => {
    resumeFileInput.click();
});

fileUploadArea.addEventListener('dragover', (e) => {
    e.preventDefault();
    fileUploadArea.style.borderColor = 'var(--primary-color)';
    fileUploadArea.style.background = 'rgba(99, 102, 241, 0.1)';
});

fileUploadArea.addEventListener('dragleave', () => {
    fileUploadArea.style.borderColor = 'var(--border-color)';
    fileUploadArea.style.background = 'var(--bg-secondary)';
});

fileUploadArea.addEventListener('drop', (e) => {
    e.preventDefault();
    fileUploadArea.style.borderColor = 'var(--border-color)';
    fileUploadArea.style.background = 'var(--bg-secondary)';
    
    const files = e.dataTransfer.files;
    if (files.length > 0) {
        handleFileSelect(files[0]);
    }
});

resumeFileInput.addEventListener('change', (e) => {
    if (e.target.files.length > 0) {
        handleFileSelect(e.target.files[0]);
    }
});

jobDescriptionTextarea.addEventListener('input', checkFormValidity);

function handleFileSelect(file) {
    const allowedTypes = ['application/pdf', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', 
                          'application/msword'];
    
    if (!allowedTypes.includes(file.type)) {
        showError('Please upload a PDF or DOCX file');
        return;
    }
    
    fileNameDiv.innerHTML = `
        <i class="fas fa-file-alt"></i>
        <span>${file.name}</span>
    `;
    fileNameDiv.classList.remove('hidden');
    
    checkFormValidity();
}

function checkFormValidity() {
    const hasFile = resumeFileInput.files.length > 0;
    const hasJobDesc = jobDescriptionTextarea.value.trim().length > 0;
    
    analyzeBtn.disabled = !(hasFile && hasJobDesc);
}

// Analyze button
analyzeBtn.addEventListener('click', async () => {
    const formData = new FormData();
    formData.append('resume', resumeFileInput.files[0]);
    formData.append('jobDescription', jobDescriptionTextarea.value);
    
    clearResults();
    showLoading();
    hideError();
    
    try {
        const response = await fetch('/api/analyze', {
            method: 'POST',
            body: formData
        });
        
        const result = await response.json();
        
        if (!response.ok) {
            throw new Error(result.error || 'Analysis failed');
        }
        
        analysisData = result;
        displayResults(result);
    } catch (error) {
        showError(error.message);
    } finally {
        hideLoading();
    }
});

// Export PDF
document.getElementById('export-btn').addEventListener('click', async () => {
    if (!analysisData) {
        showError('No analysis data to export');
        return;
    }
    
    try {
        const response = await fetch('/api/generate-report', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(analysisData)
        });
        
        if (!response.ok) {
            // Try to get error message from response
            let errorMessage = 'Failed to generate report';
            const contentType = response.headers.get('content-type');
            if (contentType && contentType.includes('application/json')) {
                try {
                    const errorData = await response.json();
                    errorMessage = errorData.error || errorMessage;
                } catch (e) {
                    // If JSON parsing fails, use default message
                }
            }
            throw new Error(errorMessage);
        }
        
        // Check if response is actually a PDF
        const contentType = response.headers.get('content-type');
        if (!contentType || !contentType.includes('application/pdf')) {
            // Might be an error response
            try {
                const errorData = await response.json();
                throw new Error(errorData.error || 'Invalid response from server');
            } catch (e) {
                throw new Error('Server returned non-PDF response');
            }
        }
        
        const blob = await response.blob();
        
        // Verify blob is not empty
        if (blob.size === 0) {
            throw new Error('Generated PDF is empty');
        }
        
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'resume_analysis_report.pdf';
        document.body.appendChild(a);
        a.click();
        window.URL.revokeObjectURL(url);
        document.body.removeChild(a);
    } catch (error) {
        showError('Failed to export PDF: ' + error.message);
        console.error('PDF export error:', error);
    }
});

function displayResults(result) {
    const resultsDiv = document.getElementById('results');
    resultsDiv.classList.remove('hidden');
    
    // Overall score
    const overallScore = Math.round(result.overallScore);
    document.getElementById('overall-score').textContent = overallScore;
    
    // Update score circle
    const scoreFill = document.getElementById('score-fill');
    const circumference = 2 * Math.PI * 85;
    const offset = circumference - (overallScore / 100) * circumference;
    scoreFill.style.strokeDashoffset = offset;
    
    // Update score label
    const scoreLabel = document.getElementById('score-label-text');
    const scoreDesc = document.getElementById('score-description');
    
    if (overallScore >= 70) {
        scoreFill.style.stroke = 'var(--success-color)';
        scoreLabel.textContent = 'Excellent Match';
        scoreDesc.textContent = 'This candidate is highly qualified for the position.';
    } else if (overallScore >= 50) {
        scoreFill.style.stroke = 'var(--warning-color)';
        scoreLabel.textContent = 'Moderate Match';
        scoreDesc.textContent = 'This candidate has some relevant qualifications.';
    } else {
        scoreFill.style.stroke = 'var(--danger-color)';
        scoreLabel.textContent = 'Low Match';
        scoreDesc.textContent = 'This candidate may not be the best fit for the position.';
    }
    
    // Detailed scores
    const cosineScore = Math.round(result.cosineSimilarity * 100);
    document.getElementById('cosine-score').textContent = cosineScore + '%';
    document.getElementById('cosine-progress').style.width = cosineScore + '%';
    
    const keywordScore = Math.round(result.keywordMatch);
    document.getElementById('keyword-score').textContent = keywordScore + '%';
    document.getElementById('keyword-progress').style.width = keywordScore + '%';
    
    const skillScore = Math.round(result.skillMatch);
    document.getElementById('skill-score').textContent = skillScore + '%';
    document.getElementById('skill-progress').style.width = skillScore + '%';
    
    // Matched keywords
    const matchedKeywordsDiv = document.getElementById('matched-keywords');
    if (result.matchedKeywords && result.matchedKeywords.length > 0) {
        matchedKeywordsDiv.innerHTML = result.matchedKeywords.map(keyword => 
            `<span class="keyword-tag">${keyword}</span>`
        ).join('');
    } else {
        matchedKeywordsDiv.innerHTML = '<span class="keyword-tag">No matched keywords</span>';
    }
    
    // Missing keywords
    const missingKeywordsDiv = document.getElementById('missing-keywords');
    if (result.missingKeywords && result.missingKeywords.length > 0) {
        missingKeywordsDiv.innerHTML = result.missingKeywords.map(keyword => 
            `<span class="keyword-tag missing">${keyword}</span>`
        ).join('');
    } else {
        missingKeywordsDiv.innerHTML = '<span class="keyword-tag">All keywords matched!</span>';
    }
    
    // Resume analysis
    const resumeAnalysisDiv = document.getElementById('resume-analysis');
    if (result.resumeKeywords) {
        let html = '';
        
        if (result.resumeKeywords.skills && result.resumeKeywords.skills.length > 0) {
            html += `<div class="resume-detail-item">
                <strong>Skills:</strong> ${result.resumeKeywords.skills.join(', ')}
            </div>`;
        }
        
        if (result.resumeKeywords.education && result.resumeKeywords.education.length > 0) {
            html += `<div class="resume-detail-item">
                <strong>Education Keywords:</strong> ${result.resumeKeywords.education.join(', ')}
            </div>`;
        }
        
        if (result.resumeKeywords.yearsOfExperience > 0) {
            html += `<div class="resume-detail-item">
                <strong>Years of Experience:</strong> ${result.resumeKeywords.yearsOfExperience}
            </div>`;
        }
        
        if (result.resumeKeywords.certifications && result.resumeKeywords.certifications.length > 0) {
            html += `<div class="resume-detail-item">
                <strong>Certifications:</strong> ${result.resumeKeywords.certifications.join(', ')}
            </div>`;
        }
        
        if (result.resumeKeywords.contactInfo) {
            if (result.resumeKeywords.contactInfo.email) {
                html += `<div class="resume-detail-item">
                    <strong>Email:</strong> ${result.resumeKeywords.contactInfo.email}
                </div>`;
            }
            if (result.resumeKeywords.contactInfo.phone) {
                html += `<div class="resume-detail-item">
                    <strong>Phone:</strong> ${result.resumeKeywords.contactInfo.phone}
                </div>`;
            }
        }
        
        resumeAnalysisDiv.innerHTML = html || '<p>No additional information extracted.</p>';
    }
}

function showLoading() {
    document.getElementById('loading').classList.remove('hidden');
}

function hideLoading() {
    document.getElementById('loading').classList.add('hidden');
}

function showError(message) {
    const errorDiv = document.getElementById('error');
    errorDiv.textContent = message;
    errorDiv.classList.remove('hidden');
}

function hideError() {
    document.getElementById('error').classList.add('hidden');
}

function clearResults() {
    document.getElementById('results').classList.add('hidden');
    hideError();
}

