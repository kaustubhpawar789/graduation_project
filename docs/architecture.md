# System Architecture: SwiggyDiscover — AI-Powered Category Discovery Engine

## 1. Architecture Overview

SwiggyDiscover is a **single deployable application** comprising a **Java Spring Boot backend** serving a **React SPA frontend**, backed by **H2 embedded database** and **Groq AI** for intelligent analysis and recommendations. It is deployed as one Railway service.

The system delivers two main capabilities:
1. **Review Analysis Workflow** — AI-powered discovery engine analyzing user feedback at scale (Part 1)
2. **Category Discovery MVP** — AI-native recommendation engine helping users explore new categories (Part 4)

```mermaid
flowchart TB
    subgraph "Client Layer — React 18 SPA"
        A1["Review Analysis Dashboard<br/>/workflow, /dashboard"]
        A2["Category Discovery MVP<br/>/discover, /chat, /explore"]
        A3["Research & Metrics<br/>/research, /metrics"]
        A4["Presentation Viewer<br/>/slides"]
    end

    subgraph "API Gateway — Spring Boot 3.x REST"
        B1[ReviewAnalysisController]
        B2[CategoryDiscoveryController]
        B3[UserController]
        B4[MetricsController]
        B5[ResearchController]
        B6[HealthController]
    end

    subgraph "Service Layer"
        C1[ReviewIngestionService]
        C2[ReviewAnalysisService]
        C3[GroqAIService]
        C4[CategoryRecommendationService]
        C5[UserBehaviorService]
        C6[QuoteValidationService]
        C7[MetricsService]
        C8[ResearchSynthesisService]
    end

    subgraph "AI Agent Layer — Groq API"
        D1[ThemeExtractionAgent]
        D2[SentimentAnalysisAgent]
        D3[CategoryRecommendationAgent]
        D4[ConversationAgent]
        D5[InsightSynthesisAgent]
    end

    subgraph "Data Layer — H2 Embedded"
        E1[(reviews)]
        E2[(users)]
        E3[(orders + order_items)]
        E4[(categories + products)]
        E5[(recommendations)]
        E6[(analysis_reports + review_insights)]
        E7[(interviews + interview_insights)]
    end

    subgraph "External"
        F1["Groq API<br/>api.groq.com"]
        F2["Review Sources<br/>Play Store, Reddit, App Store"]
    end

    A1 & A2 & A3 & A4 --> B1 & B2 & B3 & B4 & B5 & B6
    B1 --> C1 & C2
    B2 --> C4 & C5
    B3 --> C5
    B4 --> C7
    B5 --> C8
    C2 --> C3
    C4 --> C3
    C8 --> C3
    C3 --> D1 & D2 & D3 & D4 & D5
    C2 --> C6
    D1 & D2 & D3 & D4 & D5 --> F1
    C1 --> F2
    C1 & C2 & C4 & C5 & C7 & C8 --> E1 & E2 & E3 & E4 & E5 & E6 & E7
```

---

## 2. Module Architecture

### 2.1 Review Analysis Workflow (Part 1)

```mermaid
flowchart LR
    subgraph "Data Ingestion"
        I1["Play Store Scraper"] --> N[Normalizer]
        I2["App Store Scraper"] --> N
        I3["Reddit Scraper"] --> N
        I4["Manual Upload<br/>CSV / JSON"] --> N
    end

    subgraph "Processing Pipeline"
        N --> P1[PII Scrubber]
        P1 --> P2[Language Detection]
        P2 --> P3[Spam / Short Filter]
        P3 --> P4[Deduplication]
        P4 --> P5[Batch Formation<br/>~100 reviews per batch]
    end

    subgraph "AI Analysis — Groq"
        P5 --> A1[Theme Extraction]
        P5 --> A2[Sentiment Analysis]
        A1 & A2 --> A3[Quote Validation]
        A3 --> A4[Insight Synthesis]
    end

    subgraph "Output"
        A4 --> O1[Analysis Report]
        A4 --> O2[Theme Dashboard]
        A4 --> O3[Actionable Insights<br/>mapped to 8 project questions]
    end
```

**Design Decisions:**
- **Batch Processing:** Reviews processed in batches of ~100 to stay within Groq's token window
- **Multi-Pass Analysis:** Pass 1 extracts themes → Pass 2 validates quotes → Pass 3 synthesizes insights
- **Quote Validation:** Every AI-generated quote is verified via substring/fuzzy match against raw review text
- **Discovery Focus:** Prompts explicitly target category discovery, exploration behavior, and shopping habits

### 2.2 Category Discovery MVP (Part 4)

```mermaid
flowchart TB
    subgraph "User Interface"
        U1["Discovery Feed<br/>Personalized category cards"]
        U2["Chat Interface<br/>Conversational AI assistant"]
        U3["Category Explorer<br/>Visual category grid"]
        U4["Metrics Dashboard<br/>Expansion analytics"]
    end

    subgraph "Recommendation Engine"
        R1[Purchase History Analyzer]
        R2[Category Affinity Calculator]
        R3["Context Detector<br/>Time / Season / Segment"]
        R4[Social Proof Generator]
        R1 & R2 & R3 & R4 --> R5["Ranking & Personalization<br/>via Groq AI"]
    end

    subgraph "Data Sources"
        D1[(User Order History)]
        D2[(Category Catalog)]
        D3[(Trending Products)]
        D4[(User Segments)]
    end

    U1 & U2 & U3 --> R5
    R5 --> D1 & D2 & D3 & D4
```

---

## 3. Data Model (H2 Database)

### Entity Relationship Diagram

```mermaid
erDiagram
    USER ||--o{ ORDER_ : places
    USER ||--o{ RECOMMENDATION : receives
    ORDER_ ||--|{ ORDER_ITEM : contains
    ORDER_ITEM }|--|| PRODUCT : references
    PRODUCT }|--|| CATEGORY : belongs_to
    CATEGORY ||--o{ CATEGORY : parent_of
    REVIEW ||--|| REVIEW_SOURCE : from
    REVIEW ||--o{ REVIEW_INSIGHT : generates
    ANALYSIS_REPORT ||--|{ REVIEW_INSIGHT : contains
    INTERVIEW ||--|{ INTERVIEW_INSIGHT : generates

    USER {
        bigint id PK
        varchar name
        varchar email
        varchar segment
        varchar city
        int order_count
        date joined_date
        varchar purchase_pattern
    }

    CATEGORY {
        bigint id PK
        varchar name
        varchar slug
        varchar icon_emoji
        varchar description
        bigint parent_id FK
        boolean is_active
    }

    PRODUCT {
        bigint id PK
        varchar name
        varchar brand
        bigint category_id FK
        decimal price
        varchar image_url
        float avg_rating
        varchar unit_size
    }

    ORDER_ {
        bigint id PK
        bigint user_id FK
        timestamp order_date
        decimal total_amount
        varchar status
    }

    ORDER_ITEM {
        bigint id PK
        bigint order_id FK
        bigint product_id FK
        int quantity
        decimal price
    }

    REVIEW {
        bigint id PK
        varchar source
        text raw_text
        text cleaned_text
        int rating
        timestamp review_date
        varchar language
        boolean is_processed
    }

    REVIEW_SOURCE {
        bigint id PK
        varchar name
        varchar url
        timestamp last_scraped
    }

    REVIEW_INSIGHT {
        bigint id PK
        bigint report_id FK
        varchar theme
        text insight_text
        text supporting_quotes
        varchar sentiment
        float confidence
        varchar category_relevance
    }

    ANALYSIS_REPORT {
        bigint id PK
        varchar title
        timestamp generated_at
        int total_reviews_analyzed
        text summary
        varchar status
    }

    RECOMMENDATION {
        bigint id PK
        bigint user_id FK
        bigint category_id FK
        text reasoning
        float confidence_score
        text social_proof_text
        boolean was_accepted
        timestamp created_at
    }

    INTERVIEW {
        bigint id PK
        varchar respondent_alias
        varchar segment
        date interview_date
        text key_findings
        text transcript_summary
    }

    INTERVIEW_INSIGHT {
        bigint id PK
        bigint interview_id FK
        varchar theme
        text insight
        boolean validates_ai_finding
        varchar ai_finding_reference
    }
```

---

## 4. API Design

### 4.1 Review Analysis APIs

| Endpoint | Method | Description | Request Body | Response |
|---|---|---|---|---|
| `/api/reviews/ingest` | POST | Upload reviews or trigger seed data load | `{source, reviews[]}` or `{action: "load-seed"}` | `{count, status}` |
| `/api/reviews/analyze` | POST | Run AI analysis pipeline on stored reviews | `{batchSize?, reportTitle?}` | `{reportId, status}` |
| `/api/reviews/reports` | GET | List all completed analysis reports | — | `[{id, title, date, reviewCount, status}]` |
| `/api/reviews/reports/{id}` | GET | Full report with themes, quotes, insights | — | `{report, themes[], insights[]}` |
| `/api/reviews/themes` | GET | Aggregated themes across all reports | — | `[{theme, count, avgConfidence, sentiment}]` |
| `/api/reviews/sources` | GET | List review sources with status | — | `[{name, url, lastScraped, reviewCount}]` |
| `/api/reviews/workflow/demo` | POST | One-click end-to-end demo run | — | SSE stream of pipeline events |
| `/api/reviews/workflow/status` | GET | Current pipeline status | — | `{stage, progress, message}` |

### 4.2 Category Discovery APIs

| Endpoint | Method | Description | Request Body | Response |
|---|---|---|---|---|
| `/api/discover/recommendations/{userId}` | GET | Personalized category recommendations | — | `[{category, reasoning, socialProof, confidence, products[]}]` |
| `/api/discover/chat` | POST | Conversational discovery message | `{userId, message, sessionId}` | `{reply, suggestions[], products[]}` |
| `/api/discover/explore/{categoryId}` | GET | Category details with social proof | — | `{category, products[], socialProof, stats}` |
| `/api/discover/trending` | GET | Trending categories | — | `[{category, trendScore, newUsers}]` |
| `/api/discover/accept/{recId}` | POST | Track recommendation acceptance | — | `{status}` |
| `/api/discover/dismiss/{recId}` | POST | Track recommendation dismissal | `{reason?}` | `{status}` |

### 4.3 User & Data APIs

| Endpoint | Method | Description |
|---|---|---|
| `/api/users` | GET | List all users (filterable by segment, city) |
| `/api/users/{id}` | GET | User profile with order history summary |
| `/api/users/{id}/categories` | GET | Purchased vs unexplored categories for user |
| `/api/categories` | GET | List all 25 categories |
| `/api/categories/{id}/products` | GET | Products in a category |

### 4.4 Metrics & Research APIs

| Endpoint | Method | Description |
|---|---|---|
| `/api/metrics/dashboard` | GET | Category expansion metrics, funnel data, segment breakdown |
| `/api/metrics/recommendations` | GET | Recommendation acceptance rates, conversion funnel |
| `/api/research/interviews` | GET | List all interview records |
| `/api/research/interviews/{id}` | GET | Interview details with insights |
| `/api/research/validation-matrix` | GET | AI insights vs interview findings comparison |
| `/api/research/synthesis` | GET | AI-synthesized research findings |
| `/api/health` | GET | Application health check for Railway |

---

## 5. Groq AI Integration Architecture

### 5.1 Central AI Gateway

```java
@Service
public class GroqAIService {

    // Core chat method — all agents use this
    CompletableFuture<String> chat(String systemPrompt, String userMessage, double temperature);

    // Features built into this service:
    // 1. HTTP Client to Groq API (WebClient / OkHttp)
    // 2. Token bucket rate limiter (30 RPM, 6000 TPM)
    // 3. Caffeine response cache (1hr TTL for identical prompts)
    // 4. Exponential backoff retry (3 attempts: 1s → 2s → 4s)
    // 5. Circuit breaker (3 failures in 60s → circuit open for 120s)
    // 6. Request timeout: 30s
    // 7. Token estimation before sending (1 token ≈ 4 chars)
}
```

### 5.2 Specialized AI Agents

| Agent | Purpose | System Prompt Focus | Temperature |
|---|---|---|---|
| `ThemeExtractionAgent` | Extract recurring themes from reviews | "Identify themes related to category discovery, product exploration, shopping habits, cross-category behavior" | 0.3 |
| `SentimentAnalysisAgent` | Classify sentiment per theme | "Classify sentiment and extract emotion drivers specific to product discovery and category trial" | 0.2 |
| `InsightSynthesisAgent` | Synthesize themes into actionable insights | "Map themes to the 8 research questions; generate actionable product recommendations" | 0.4 |
| `CategoryRecommendationAgent` | Recommend new categories for a user | "Given purchase history + all categories, recommend 3-5 unexplored categories with reasoning and social proof" | 0.7 |
| `ConversationAgent` | Chat assistant for category discovery | "You are SwiggyDiscover, a friendly Instamart shopping assistant. Help users discover new categories based on their habits." | 0.8 |

### 5.3 Rate Limit & Resilience Architecture

```mermaid
flowchart LR
    A[API Request] --> B{Token Bucket<br/>Rate Limiter}
    B -->|Under Limit| C[Check Cache]
    B -->|Over Limit| D[Queue with<br/>Exponential Backoff]
    D -->|Retry| C
    C -->|Cache Hit| G[Return Cached Response]
    C -->|Cache Miss| E{Circuit Breaker}
    E -->|Closed| F[Groq API Call]
    E -->|Open| H[Fallback Response<br/>cached/static data]
    F -->|Success| I[Cache Response<br/>& Return]
    F -->|Failure| J{Retry Count}
    J -->|< 3| D
    J -->|>= 3| H
```

**Key resilience features:**
- **Request Pooling:** Batch small requests into single large prompts to save RPM
- **Response Caching:** Caffeine cache with 1hr TTL for identical inputs
- **Graceful Degradation:** If Groq is down, serve last cached analysis results
- **Token Estimation:** Pre-calculate tokens (1 token ≈ 4 chars) to avoid exceeding context window
- **Auto-Batching:** If reviews exceed 80K estimated tokens, auto-split into sub-batches and merge

---

## 6. Frontend Architecture (React 18 + Vite)

### Directory Structure

```
frontend/src/
├── main.jsx                    # Entry point
├── App.jsx                     # React Router with all routes
├── index.css                   # Design system (CSS variables, fonts, theme)
│
├── pages/
│   ├── Landing.jsx             # / — Project overview & navigation
│   ├── WorkflowDemo.jsx        # /workflow — Interactive review analysis pipeline
│   ├── ReviewDashboard.jsx     # /dashboard — Analysis results display
│   ├── DiscoverFeed.jsx        # /discover — Personalized category recommendations
│   ├── ChatDiscovery.jsx       # /chat — Conversational AI assistant
│   ├── CategoryExplorer.jsx    # /explore — Visual category grid
│   ├── MetricsDashboard.jsx    # /metrics — Analytics & KPIs
│   ├── ResearchHub.jsx         # /research — Interview insights & validation matrix
│   └── Presentation.jsx        # /slides — In-app slide viewer
│
├── components/
│   ├── common/                 # Shared: Navbar, Card, Button, Chart, LoadingSpinner, Badge
│   ├── review-analysis/        # PipelineStep, ThemeCard, QuoteCarousel, InsightCard
│   ├── discovery/              # RecommendationCard, CategoryRing, ChatBubble, SocialProofBadge
│   └── metrics/                # MetricCard, FunnelChart, SegmentBreakdown
│
├── services/
│   └── api.js                  # Axios client with baseURL and error handling
│
├── hooks/
│   ├── useReviewAnalysis.js    # Custom hook for review analysis state
│   └── useDiscovery.js         # Custom hook for discovery state
│
└── assets/                     # Static images, icons
```

### Design System

```css
:root {
  /* Swiggy Brand Colors */
  --primary: #FC8019;           /* Swiggy Orange */
  --primary-light: #FFA54C;
  --primary-dark: #E06B00;

  /* Dark Mode Palette */
  --bg-primary: #0F0F14;
  --bg-secondary: #1A1A24;
  --bg-card: #22222E;
  --bg-glass: rgba(34, 34, 46, 0.7);

  /* Text */
  --text-primary: #FFFFFF;
  --text-secondary: #A0A0B2;
  --text-muted: #6B6B80;

  /* Semantic */
  --success: #22C55E;
  --warning: #EAB308;
  --error: #EF4444;
  --info: #3B82F6;

  /* Typography */
  --font-primary: 'Inter', sans-serif;
  --font-display: 'Outfit', sans-serif;

  /* Spacing, radii, shadows */
  --radius-sm: 8px;
  --radius-md: 12px;
  --radius-lg: 16px;
  --shadow-glass: 0 8px 32px rgba(0, 0, 0, 0.3);
}
```

---

## 7. Deployment Architecture (Railway)

```mermaid
flowchart TB
    subgraph "Railway Platform"
        subgraph "Single Service"
            JAR["Spring Boot JAR<br/>(serves React SPA + REST APIs)"]
            JAR --> DB["H2 In-Memory Database<br/>(auto-seeded on startup)"]
        end
    end

    subgraph "External Services"
        GROQ["Groq API<br/>api.groq.com"]
    end

    subgraph "Users"
        EVAL["Evaluators / Users"]
    end

    EVAL -->|HTTPS| JAR
    JAR -->|API Calls| GROQ
```

### Deployment Strategy
- **Single Service:** React build is embedded into Spring Boot's `/static` resources
- **Build:** Multi-stage Dockerfile — Stage 1: npm build → Stage 2: Maven package → Stage 3: JRE runtime
- **Environment Variables:** `GROQ_API_KEY`, `SPRING_PROFILES_ACTIVE=prod`
- **Health Check:** `/api/health` endpoint for Railway uptime monitoring
- **Auto-Seed:** On startup, application detects empty DB and loads `data.sql` automatically
- **Memory:** Configured with `-Xmx512m` to stay within Railway's 1GB limit

---

## 8. Security Considerations

| Concern | Mitigation |
|---|---|
| Groq API Key Exposure | Stored as Railway environment variable; never committed to source code; `.gitignore` includes all env files |
| PII in Reviews | Regex-based scrubbing (emails, phone numbers, names) before storage and before Groq API calls |
| H2 Console Access | Enabled in dev profile only; disabled in production profile |
| CORS | Configured to allow only the Railway deployment domain in production |
| Input Validation | All API inputs validated via Spring Boot `@Valid` annotations |
| Rate Limiting | Server-side rate limiting on Groq calls to prevent quota exhaustion by concurrent users |
| Prompt Injection | Groq system prompts include guardrails: "Only discuss Swiggy Instamart categories and products" |
| SQL Injection | Parameterized queries via JPA; no raw SQL in controllers |
