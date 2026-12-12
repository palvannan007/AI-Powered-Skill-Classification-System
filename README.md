# AI-Powered Skill Classification and Matching System

A portfolio-scale Java application that analyzes resume/job skill coverage and predicts a resume's occupation category using a locally trained machine-learning model.

**Stack**: Java 25, Spring Boot 3.5, Weka, SQLite, static HTML/JavaScript

## Problem Statement

Students need a transparent way to compare their experience with target roles, identify missing skills, and explore practical learning steps. This project combines deterministic skill-gap analysis with a separately evaluated occupation classifier.

## Objectives

- Extract canonical skills from resume and job-description text using a maintainable taxonomy.
- Calculate explainable skill coverage and prioritize gaps.
- Train and evaluate an actual supervised classifier from labeled resume text.
- Keep the REST API, ML pipeline, persistence, and browser interface separated by responsibility.

## Key Features

- Taxonomy-based skill and alias extraction with boundary-aware matching.
- Exact canonical skill coverage, categorized gaps, and learning-roadmap suggestions.
- Weka TF-IDF + Multinomial Naive Bayes occupation prediction, confidence, and holdout metrics.
- SQLite evaluation history and recent score visualization.
- Optional classifier dataset: the rest of the application remains available without it.

## Project Structure

```text
src/main/java/com/example/skillgap/
  controller/       REST endpoints and error handling
  dto/              Request, response, prediction, and metric types
  matcher/          Canonical skill coverage
  ml/               Weka training, evaluation, and inference
  model/            JPA entities
  nlp/              Text preprocessing, taxonomy loading, extraction
  recommender/      Gap priorities and curated learning roadmap
  repository/       Spring Data repositories
  service/          Analysis orchestration
src/main/resources/
  data/              Checked-in skill taxonomy and sample job description
  static/            Single-page browser interface
  application.properties
src/test/java/       Unit tests for extraction, matching, ML, validation, and errors
pom.xml              Maven build and dependencies
```

---

## 🚀 Quick Start

### Prerequisites
- **Java 25 LTS** (Microsoft Build of OpenJDK or Eclipse Temurin)
- **Maven 3.9+** (the workspace includes Maven under `../apache-maven-3.9.9` on Windows)
- A labeled resume corpus to enable occupation classification (optional for the rest of the app)

### Run Immediately
```bash
# From the JavaSkillGap directory; the classifier reads the sibling Code corpus by default.
java -jar target/skillgap-1.0.0.jar

# Or build from source
mvn clean package
java -jar target/skillgap-1.0.0.jar
```

### Run in VS Code

Open the `JavaSkillGap` folder in VS Code and use its integrated terminal. With Java 25 and Maven 3.9+ installed:

```powershell
mvn clean test
mvn spring-boot:run
```

From the original workspace, the bundled Maven can be used instead: `..\apache-maven-3.9.9\bin\mvn.cmd spring-boot:run`. The web UI is served at `http://localhost:8080`.

From the VS Code PowerShell terminal in `JavaSkillGap`, build with the workspace Maven distribution using `..\apache-maven-3.9.9\bin\mvn.cmd clean package`.

### Test the API
```bash
# Sample request
curl -X POST http://localhost:8080/api/skill-gap/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "resumeText": "Java Spring Boot REST APIs backend development SQL Docker Git software engineering",
    "jobDescription": "Backend engineer required Java Spring Boot REST APIs SQL Docker and Git"
  }'

# Sample output from the current local corpus; model results vary by dataset.
{
  "overallMatchScore": 100.0,
  "matchedSkills": [
    {"skill":"Docker", "similarity":1.0, "status":"Matched"},
    {"skill":"Git", "similarity":1.0, "status":"Matched"},
    {"skill":"Java", "similarity":1.0, "status":"Matched"},
    {"skill":"PostgreSQL", "similarity":1.0, "status":"Matched"}
  ],
  "criticalGaps": [],
  "occupationPrediction": {"category":"ENGINEERING", "confidence":0.9132},
  "mlModelMetrics": {
    "status":"ready",
    "algorithm":"TF-IDF + Multinomial Naive Bayes",
    "trainingExamples":2483,
    "categories":24,
    "validationExamples":496,
    "accuracy":0.5343,
    "macroF1":0.4935
  }
}
```

The occupation prediction is an educational model output, not a guaranteed career assessment. Its Naive Bayes confidence is uncalibrated; use the measured holdout scores as a better quality signal.

The classifier fields in the response are dataset-dependent. The raw resume corpus is not copied into this project or stored in SQLite.

---

## 📚 API Documentation

### Base URL
```
http://localhost:8080
```

### Endpoints

#### 1. Analyze Skill Gap ⭐
**POST** `/api/skill-gap/analyze`

Submit a resume and job description to get a skill gap analysis.

**Request Body**:
```json
{
  "resumeText": "string (required) - Resume or student profile content",
  "jobDescription": "string (required) - Job posting or target role requirements"
}
```

**Response**:
```json
{
  "overallMatchScore": 67.5,
  "matchedSkills": [
    {
      "skill": "Python",
      "category": "Programming Languages",
      "best_match": "Python",
      "similarity": 1.0,
      "status": "Matched"
    }
  ],
  "criticalGaps": [
    {
      "skill": "Kubernetes",
      "category": "Cloud & DevOps",
      "best_match": "Docker",
      "similarity": 0.1,
      "status": "Critical Gap"
    }
  ],
  "secondaryGaps": [],
  "roadmap": [
    {
      "priority": "Critical",
      "skill": "Kubernetes",
      "similarity_score": "0.10",
      "resource": "CKA Certification Prep Course & Kubernetes Basics Guide",
      "recommended_project": "Deploy microservices on Minikube with Helm",
      "timeframe": "3-4 weeks"
    }
  ],
  "skillScores": { ... },
  "summary": "Overall match score: 67.5% | Matched skills: 10 | Critical gaps: 3 | Secondary gaps: 1"
}
```

---

#### 2. Retrieve All Evaluations
**GET** `/api/evaluations`

Fetch all saved skill gap analyses.

**Response**:
```json
[
  {
    "id": 1,
    "timestamp": "2026-10-06T21:42:15",
    "matchScore": 67.5,
    "criticalGaps": 2,
    "secondaryGaps": 1,
    "matchedSkills": 8,
    "jdHash": "a1b2c3d4e5f6",
    "reportSummary": "Overall match score: 67.5% | Matched: 8 | Critical: 2 | Secondary: 1"
  }
]
```

---

#### 3. Get Evaluation by ID
**GET** `/api/evaluations/{id}`

Retrieve a specific evaluation record.

**Response**:
```json
{
  "id": 1,
  "timestamp": "2026-10-06T21:42:15",
  "matchScore": 67.5,
  "criticalGaps": 2,
  "secondaryGaps": 1,
  "matchedSkills": 8,
  "jdHash": "a1b2c3d4e5f6",
  "reportSummary": "..."
}
```

#### 4. Get ML Model Status
**GET** `/api/ml/status`

Returns the classifier's training state, algorithm, dataset counts, holdout accuracy, and macro F1. If no valid dataset is configured, this endpoint reports `unavailable`; skill-gap analysis continues to work.

---

## 🛠️ Architecture

### Layered Design
```
REST Controller Layer (HTTP handling)
    ↓
Service Layer (Business logic orchestration)
    ↓
Feature Services (Skill extraction, matching, recommendations)
    ↓
Data Access Layer (JPA repositories, SQLite)
```

  The occupation classifier is an additional service path: it loads a local labeled corpus, trains/evaluates a TF-IDF + Naive Bayes model, and adds a resume category prediction to the analysis response.

### Core Components

**1. Skill Extraction** (`SkillExtractorService`)
- Loads 29 canonical entries from the JSON taxonomy (the count is kept in sync with the data)
- Uses boundary-aware alias matching and tokenization fallback
- Handles edge cases (C++, C#, R, Go symbols)
- Canonicalizes taxonomy aliases before matching

**2. Skill Matching** (`SkillMatchingService`)
- Compares normalized canonical skill names; known synonyms are normalized during extraction
- Returns exact coverage scores (1.0 matched, 0.0 not matched) instead of treating edit distance as semantic similarity
- Aggregates overall match percentage (0-100%)

**3. Gap Categorization** (`RecommendationService`)
- **Critical Gaps**: similarity < 0.4
- **Secondary Gaps**: 0.4 ≤ similarity < 0.6 (or nice-to-have skills)
- **Matched Skills**: similarity ≥ 0.6
- Parses JD to identify must-have vs nice-to-have

**4. Learning Roadmaps** (`RecommendationService`)
- Pre-built resource maps for 17+ tech skills
- Includes learning resources, project ideas, timeframes
- Fallback default resources for unrecognized skills
- Prioritized by critical vs secondary gaps

**5. Occupation Classification** (`OccupationClassifierService`)
- Trains Weka Multinomial Naive Bayes over TF-IDF word features from labeled resume text
- Uses a reproducible, category-stratified 80/20 holdout split (seed 42) to report accuracy and macro F1
- Predicts a resume category and returns its uncalibrated model confidence
- Loads data from a configurable local path; no resume text is saved to the database

### ML Data and Preprocessing

The default workspace corpus is `../Code/data/raw/resumes_corpus.csv`, with columns separated by `:::` and the header `id ::: occupations ::: resume_text`. The loader ignores the ID, uses `occupations` as the class label, uses `resume_text` as the feature text, and skips malformed or empty rows. Weka lowercases/tokenizes the text and applies TF and IDF transforms. A deterministic per-category 80/20 split (seed 42) is used for holdout metrics; the final predictor is then refit on all valid rows. Raw resumes remain outside this project and are never persisted by the application.

No provenance or license note was found for the local resume corpus. Verify its usage and redistribution rights before sharing the data or publishing a trained artifact. A clone without a compatible dataset reports the classifier as unavailable while keeping skill-gap analysis operational.

### Database Schema (SQLite)

**evaluations** table
```sql
CREATE TABLE evaluations (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  timestamp TIMESTAMP NOT NULL,
  match_score DOUBLE NOT NULL,
  critical_gaps INT NOT NULL,
  secondary_gaps INT NOT NULL,
  matched_skills INT NOT NULL,
  jd_hash VARCHAR(12) NOT NULL,    -- MD5 hash for deduplication
  report_summary VARCHAR(2000),
  predicted_occupation VARCHAR(255),
  occupation_confidence DOUBLE
);
```

SQLite schema changes are applied by the existing Hibernate `ddl-auto=update` setting. Evaluation history stores aggregate scores and classifier output, not raw resume or job-description text.

---

## 📊 Example Workflows

### Workflow 1: Identify Top Skill Gaps
```bash
curl -X POST http://localhost:8080/api/skill-gap/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "resumeText": "5 years Python, Django, React, PostgreSQL, Docker",
    "jobDescription": "Senior Full-Stack: Python, React, Kubernetes, Redis, AWS, TensorFlow, LLMs"
  }' | jq '.criticalGaps[] | {skill, timeframe}'
```

Output shows:
- Kubernetes (3-4 weeks)
- TensorFlow (2-3 weeks)
- LLMs/LangChain (3-4 weeks)
- Redis (1 week)

### Workflow 2: Track Progress Over Time
```bash
# Analysis 1: March 2026
curl -X POST .../api/skill-gap/analyze -d '{"resumeText":"Python, Docker", ...}'

# Analysis 2: October 2026 (after learning)
curl -X POST .../api/skill-gap/analyze -d '{"resumeText":"Python, Docker, Kubernetes, AWS", ...}'

# Retrieve all evaluations
curl http://localhost:8080/api/evaluations | jq '.[] | {timestamp, matchScore}'
```

---

## 🔧 Configuration

**File**: `src/main/resources/application.properties`

```properties
# Server
spring.application.name=skill-gap-intelligence-platform
server.port=8080

# Database (SQLite)
spring.datasource.url=jdbc:sqlite:./skillgap.db
spring.datasource.driver-class-name=org.sqlite.JDBC
spring.jpa.database-platform=org.hibernate.community.dialect.SQLiteDialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# App-specific
app.taxonomy.path=classpath:data/skills_taxonomy.json
app.sample.jd.path=classpath:data/sample_jd.txt
app.ml.dataset-path=${APP_ML_DATASET_PATH:../Code/data/raw/resumes_corpus.csv}
```

The default path expects the workspace's sibling `Code/data/raw/resumes_corpus.csv`, with columns delimited as `id ::: occupations ::: resume_text`. This dataset is not part of this repository. For another compatible file, set `APP_ML_DATASET_PATH` or pass `--app.ml.dataset-path=/absolute/path/to/resumes_corpus.csv`. Missing or malformed training data disables only the classifier.

### Change Port
```bash
java -jar skillgap-1.0.0.jar --server.port=9090
```

### Use External Database
```bash
java -jar skillgap-1.0.0.jar \
  --spring.datasource.url=jdbc:postgresql://localhost:5432/skillgap
```

Provide any database credentials through environment variables or a local, ignored configuration file. Never commit credentials.

---

## 🧪 Testing

### Run Unit/Integration Tests
```bash
mvn clean test
```

### Manual API Testing
```bash
# Test 1: Basic extraction
curl -X POST http://localhost:8080/api/skill-gap/analyze \
  -H "Content-Type: application/json" \
  -d '{"resumeText":"Python, Java", "jobDescription":"Python, Kotlin"}'

# Test 2: Complex multi-skill analysis
curl -X POST http://localhost:8080/api/skill-gap/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "resumeText":"Python, JavaScript, React, Node.js, MongoDB, AWS, Docker, Git",
    "jobDescription":"Python, React, TypeScript, Express, PostgreSQL, AWS, Kubernetes, Docker, Agile"
  }'

# Test 3: Verify persistence
curl http://localhost:8080/api/evaluations | jq 'length'
```

---

## 🐳 Docker Deployment (Optional)

### Create Dockerfile
```dockerfile
FROM openjdk:25-slim
COPY target/skillgap-1.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Build and Run
```bash
docker build -t skillgap:1.0 .
docker run -p 8080:8080 -v skillgap-db:/data skillgap:1.0
```

---

## 📈 Local Model Evaluation

On the workspace corpus used during implementation: 2,483 labeled resumes, 24 categories, 496 held-out examples, 53.4% accuracy, and 49.4% macro F1. These are one seeded split on a dataset whose provenance/license is not documented in this workspace; they are not a guarantee of generalization. The classifier currently tends to overpredict `ENGINEERING` for some technical profiles, so predictions should be treated as an educational baseline.

---

## 🔄 Skill Matching Algorithm

```
For each job-description skill:
  1. Normalize recognized aliases to the taxonomy's canonical skill name.
  2. Compare canonical names case-insensitively.
  3. Assign 1.0 for an exact match and 0.0 otherwise.

Overall Score Calculation:
  → average(all_similarity_scores) * 100
  → Rounded to 1 decimal place
```

### Example
```
JD Skill: "Kubernetes"
Student Skills: ["Docker", "Python"]

Result: similarity = 0.0, best student match = "None"
```

---

## 🚨 Error Handling

API returns appropriate HTTP status codes:

| Code | Meaning | Example |
|------|---------|---------|
| 200 | Analysis successful | `{"overallMatchScore": 75.3, ...}` |
| 400 | Bad request (validation error) | Missing `resumeText` or `jobDescription` |
| 404 | Evaluation not found | `/api/evaluations/999` (doesn't exist) |
| 500 | Server error | Taxonomy file not found, DB connection failed |

**Error Response**:
```json
{
  "status": 400,
  "error": "Validation failed",
  "details": {"resumeText": "Resume text is required"}
}
```

Unexpected server errors return a generic `500` message; details are logged server-side. Both input fields are limited to 50,000 characters.

---

## 📝 Request/Response Examples

### Example 1: High Match (Senior Developer ↔ ML Engineer)
```bash
Request:
{
  "resumeText": "10 years Python, PyTorch, TensorFlow, Sklearn, AWS, Linux, Git, Jupyter",
  "jobDescription": "ML Engineer: Python, PyTorch, TensorFlow, AWS, Linux, GPU programming, CUDA"
}

Response (abbreviated):
{
  "overallMatchScore": 80.0,
  "matchedSkills": [
    {"skill":"Python", "similarity":1.0},
    {"skill":"PyTorch", "similarity":1.0},
    {"skill":"TensorFlow", "similarity":1.0},
    {"skill":"AWS", "similarity":1.0}
  ],
  "criticalGaps": [
    {"skill":"Machine Learning", "similarity":0.0, "status":"Critical Gap"}
  ],
  "occupationPrediction": {"category":"ENGINEERING", "confidence":0.9852}
}
```

### Example 2: Low Match (Jr. Backend ↔ Full-Stack)
```bash
Request:
{
  "resumeText": "1 year Python, Django, PostgreSQL",
  "jobDescription": "Full-Stack: React, TypeScript, Python, FastAPI, PostgreSQL, Docker, Kubernetes, AWS, CI/CD"
}

Response (abbreviated):
{
  "overallMatchScore": 25.0,
  "matchedSkills": [
    {"skill":"Python", "similarity":1.0},
    {"skill":"PostgreSQL", "similarity":1.0}
  ],
  "criticalGaps": [
    {"skill":"React", "similarity":0.0, "status":"Critical Gap"},
    {"skill":"TypeScript", "similarity":0.0, "status":"Critical Gap"},
    {"skill":"FastAPI", "similarity":0.0, "status":"Critical Gap"},
    {"skill":"Docker", "similarity":0.0, "status":"Critical Gap"},
    {"skill":"Kubernetes", "similarity":0.0, "status":"Critical Gap"},
    {"skill":"AWS", "similarity":0.0, "status":"Critical Gap"}
  ],
  "occupationPrediction": {"category":"INFORMATION-TECHNOLOGY", "confidence":0.8276}
}
```

---

## 🔐 Security Notes

- **No Authentication**: Current version has no auth (add Spring Security as needed)
- **Input Validation**: All inputs validated via Jakarta Bean Validation
- **CORS**: Not enabled by default (add if frontend is on different domain)
- **SQL Injection**: Protected via JPA/Hibernat ORM (parameterized queries)
- **Large Requests**: Max 1 MB content size

### To Add OAuth2:
```java
// Add Spring Security dependency
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
</dependency>

// Add @EnableWebSecurity and configure
```

---

## 🐛 Troubleshooting

### Issue: "Port 8080 already in use"
```bash
# Change port
java -jar skillgap-1.0.0.jar --server.port=8090
```

### Issue: "Taxonomy file not found"
- Verify `data/skills_taxonomy.json` exists in JAR or classpath
- Check application startup logs for path resolution attempt

### Issue: "Unsupported class file major version 69"
- Java 25 bytecode detected but JRE is older
- Install Java 25: `winget install Microsoft.OpenJDK.25`

### Issue: "SQLite JDBC driver not found"
```bash
# Check dependencies are included
mvn dependency:tree | grep sqlite

# If missing, rebuild without -DskipTests
mvn clean package
```

---

## 📞 Support & Contributing

## Limitations and Future Enhancements

- The local resume corpus has no provenance/license note in the workspace. Its source, consent, and redistribution terms must be verified before reuse; it is excluded from this repository.
- The current holdout result is a baseline from one seeded split, and technical resumes are sometimes over-predicted as `ENGINEERING`.
- Naive Bayes confidence is not calibrated. Predictions are educational suggestions, not employment or career decisions.
- Skill matching recognizes only the checked-in 29-skill taxonomy and uses exact canonical matches; unknown skills are not included in the coverage denominator.
- The learning roadmap uses curated rules and resources rather than a learned recommendation model.

Potential next steps: expand and license the taxonomy, add cross-validation and per-class precision/recall, calibrate classifier probabilities, detect near-duplicate resumes before splitting, and make evaluation trends cohort-aware.

### Getting Help
1. Check API documentation above
2. Review example workflows
3. Check application logs for error messages
4. Verify prerequisites (Java 25, Maven 3.9+)

### Reporting Issues
Include:
- Java version: `java -version`
- Maven version: `mvn -v`
- Request body and response
- Full error stack trace from logs

---

## 📜 License & Attribution

No `LICENSE` file is included yet. Confirm that you have the right to publish this source, then choose a license before inviting reuse. The local resume dataset is not included and must be licensed and obtained separately.

---

## 🎯 Key Metrics Tracked

Each evaluation saves:
- ✅ Overall match score (0-100%)
- ✅ Exact skill matches count
- ✅ Critical gap count
- ✅ Secondary gap count
- ✅ Job description hash (for analytics)
- ✅ Timestamp (for trend analysis)
- ✅ Summary text (human-readable)

### Analyze Trends
```bash
# List all evaluations with scores
curl http://localhost:8080/api/evaluations | jq '.[] | {timestamp, matchScore, criticalGaps}'

# Find highest match
curl http://localhost:8080/api/evaluations | jq 'max_by(.matchScore)'

# Find most critical gaps
curl http://localhost:8080/api/evaluations | jq 'max_by(.criticalGaps)'
```

---

## 🚀 Next Steps

1. **Immediate Use**: Run JAR and start analyzing profiles
2. **Integrate**: Call API from your application/website
3. **Enhance**: Add frontend (React/Vue), authentication, advanced analytics
4. **Scale**: Move to PostgreSQL, add caching (Redis), deploy to cloud
5. **Improve**: Integrate Sentence Transformers for semantic matching

---

**Built with ❤️ on Java 25 LTS + Spring Boot 3.5.0**
