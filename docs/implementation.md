# Implementation Guide: SwiggyDiscover

## Phase-Wise Implementation Summary

Here is the high-level phase-by-phase breakdown of the project execution.

### Phase 0: Project Skeleton (Day 1–2)
**Goal:** Create a compilable, runnable project with empty pages.
*   **Backend:** Set up the Maven project (`pom.xml`) with Spring Boot, H2, and WebClient dependencies. Create configuration files for Groq AI, CORS, and caching. Define the JPA entities (User, Category, Product, Review, etc.) and Spring Data repositories.
*   **Frontend:** Initialize a React + Vite project. Set up React Router, the design system (CSS variables with Swiggy colors), and create empty files for the main pages.
*   **Database:** Create the `schema.sql` (tables) and `data.sql` (seed data with users, categories, and reviews).

### Phase 1: Review Analysis Workflow (Day 3–7) — *Deliverable 2*
**Goal:** Build the AI Discovery Engine that analyzes user feedback.
*   **Backend:** Implement `ReviewIngestionService` to pull **Real-Time Data** using HTTP WebClient connectors for Reddit APIs and Apple App Store RSS feeds. Build the `GroqAIService` to handle rate-limiting and API calls to Groq. Create specific AI Agents (`ThemeExtractionAgent`) to process the live text and validate quotes.
*   **Frontend:** Build the `WorkflowDemo.jsx` page to visually show the 5-step pipeline (Ingestion → AI Analysis → Validation → Insights). Build the `ReviewDashboard.jsx` to display the extracted themes and charts.

### Phase 2: Category Discovery MVP (Day 8–12) — *Deliverable 3*
**Goal:** Build the AI-native prototype that recommends new categories.
*   **Backend:** Implement `CategoryRecommendationService` to analyze purchase history and suggest new categories. Build the `ConversationAgent` for the AI chat assistant. Create REST APIs to serve recommendations and handle chat messages.
*   **Frontend:** Build the `DiscoverFeed.jsx` page to show personalized recommendation cards with social proof. Build the `ChatDiscovery.jsx` page for the AI chat interface.

### Phase 3: User Research Integration (Day 8–13)
**Goal:** Incorporate primary research from user interviews dynamically.
*   **Action:** You will conduct real user interviews. No hardcoded seed data will be used.
*   **Implementation:** Build the `ResearchHub.jsx` page with a Live Form to input interview summaries and insights. Display a Validation Matrix (comparing AI insights vs. your live interview findings) that updates in real-time.

### Phase 4: Slide Deck & Presentation (Day 14–17) — *Deliverable 1*
**Goal:** Create the final 10-slide PDF presentation.
*   **Implementation:** Use the exact 10-slide structure provided in the implementation plan. Ensure each slide has a strong key message as its title and clearly defines the problem, target segment (Habitual Reorderers), root cause (Reorder button UX), and the solution (SwiggyDiscover).

### Phase 5: Deployment to Railway (Day 14–15)
**Goal:** Make the MVP and Workflow live on the internet.
*   **Implementation:** Create a multi-stage `Dockerfile` that builds the React app, copies it into the Spring Boot static resources folder, and packages a single JAR. Configure the `railway.toml` file, set your `GROQ_API_KEY` in Railway, and deploy.

---

## 1. Project Setup

### 1.1 Prerequisites

| Tool | Version | Purpose |
|---|---|---|
| Java JDK | 17+ | Backend runtime |
| Maven | 3.9+ | Backend build |
| Node.js | 18+ | Frontend build |
| npm | 9+ | Frontend package manager |
| Git | 2.40+ | Version control |
| Docker | 24+ | Containerization for Railway |
| Groq API Key | — | AI inference (get from console.groq.com) |

### 1.2 Initialize Backend (Spring Boot)

**Generate project using Spring Initializr or manually create `pom.xml`:**

Key dependencies in `pom.xml`:
```xml
<!-- Core -->
spring-boot-starter-web
spring-boot-starter-data-jpa
spring-boot-starter-validation
spring-boot-starter-cache

<!-- Database -->
h2 (runtime scope)

<!-- Utility -->
lombok
spring-boot-starter-webflux  (for WebClient → Groq API calls)
caffeine                      (for response caching)

<!-- Build Plugin -->
spring-boot-maven-plugin
```

**`application.yml` (dev profile):**
```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:h2:mem:swiggy_discover
    driver-class-name: org.h2.Driver
    username: sa
    password:
  jpa:
    hibernate:
      ddl-auto: none          # We use schema.sql
    show-sql: false
  h2:
    console:
      enabled: true           # Disabled in prod
      path: /h2-console
  sql:
    init:
      mode: always            # Run schema.sql + data.sql on startup

groq:
  api-key: ${GROQ_API_KEY:your-dev-key-here}
  base-url: https://api.groq.com/openai/v1
  model: llama-3.3-70b-versatile
  max-tokens: 4096
  timeout-seconds: 30
```

**`application-prod.yml`:**
```yaml
spring:
  h2:
    console:
      enabled: false
  jpa:
    show-sql: false

server:
  port: ${PORT:8080}
```

### 1.3 Initialize Frontend (React + Vite)

```bash
# From project root
cd frontend
npm create vite@latest . -- --template react
npm install
npm install react-router-dom axios
npm install -D @types/react
```

**`vite.config.js`:**
```javascript
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
  build: {
    outDir: 'dist',
  },
})
```

### 1.4 Create Dockerfile

```dockerfile
# Stage 1: Build React frontend
FROM node:18-alpine AS frontend-build
WORKDIR /app/frontend
COPY frontend/package*.json ./
RUN npm ci --production=false
COPY frontend/ ./
RUN npm run build

# Stage 2: Build Spring Boot backend with embedded frontend
FROM maven:3.9-eclipse-temurin-17 AS backend-build
WORKDIR /app
COPY backend/pom.xml ./
RUN mvn dependency:go-offline -B
COPY backend/src/ ./src/
# Copy React build into Spring Boot static resources
COPY --from=frontend-build /app/frontend/dist ./src/main/resources/static
RUN mvn clean package -DskipTests -B

# Stage 3: Minimal runtime
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=backend-build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-Xmx512m", "-jar", "app.jar", "--spring.profiles.active=prod"]
```

---

## 2. Backend Implementation — Step by Step

### Step 1: Create JPA Entities (model/ package)

Create all 11 entity classes with JPA annotations:

1. **`User.java`** — id, name, email, segment (HABITUAL_REORDERER / CURIOUS_CAUTIOUS / POWER_BROWSER), city, orderCount, joinedDate, purchasePattern
2. **`Category.java`** — id, name, slug, iconEmoji, description, parentId, isActive
3. **`Product.java`** — id, name, brand, categoryId, price, imageUrl, avgRating, unitSize
4. **`Order.java`** — id, userId, orderDate, totalAmount, status (use table name `order_` to avoid SQL reserved word)
5. **`OrderItem.java`** — id, orderId, productId, quantity, price
6. **`Review.java`** — id, source, rawText, cleanedText, rating, reviewDate, language, isProcessed
7. **`ReviewSource.java`** — id, name, url, lastScraped
8. **`ReviewInsight.java`** — id, reportId, theme, insightText, supportingQuotes (JSON string), sentiment, confidence, categoryRelevance
9. **`AnalysisReport.java`** — id, title, generatedAt, totalReviewsAnalyzed, summary, status (PENDING / PROCESSING / COMPLETED / FAILED)
10. **`Recommendation.java`** — id, userId, categoryId, reasoning, confidenceScore, socialProofText, wasAccepted, createdAt
11. **`Interview.java`** + **`InterviewInsight.java`** — research data entities

### Step 2: Create JPA Repositories (repository/ package)

One `JpaRepository` interface per entity. Key custom queries:

```java
// ReviewRepository
List<Review> findByIsProcessedFalse();
List<Review> findBySource(String source);
long countBySource(String source);

// OrderRepository (table = order_)
List<Order> findByUserId(Long userId);

// RecommendationRepository
List<Recommendation> findByUserId(Long userId);
List<Recommendation> findByUserIdAndWasAcceptedTrue(Long userId);

// ReviewInsightRepository
List<ReviewInsight> findByReportId(Long reportId);
```

### Step 3: Build GroqAIService (service/ package)

This is the **most critical backend class** — the central AI gateway.

```java
@Service
public class GroqAIService {

    private final WebClient webClient;
    private final Cache<String, String> responseCache;  // Caffeine
    private final RateLimiter rateLimiter;               // Custom token bucket

    // Core method: send chat completion to Groq
    public String chat(String systemPrompt, String userMessage, double temperature) {
        // 1. Check cache (key = hash of systemPrompt + userMessage)
        // 2. Acquire rate limit token (block if exhausted, with timeout)
        // 3. Build request body: model, messages[], temperature, max_tokens
        // 4. POST to {baseUrl}/chat/completions
        // 5. Parse response → extract content from choices[0].message.content
        // 6. Cache response
        // 7. Return content string
        // On error: retry with backoff (3 attempts), then throw
    }

    // Async variant
    public CompletableFuture<String> chatAsync(...) { ... }
}
```

**Groq API request format:**
```json
{
  "model": "llama-3.3-70b-versatile",
  "messages": [
    {"role": "system", "content": "...system prompt..."},
    {"role": "user", "content": "...user message..."}
  ],
  "temperature": 0.3,
  "max_tokens": 4096,
  "response_format": {"type": "json_object"}
}
```

### Step 4: Build AI Agents (ai/ package)

Each agent is a `@Component` that uses `GroqAIService` with a specific system prompt.

**`ThemeExtractionAgent.java`:**
```java
@Component
public class ThemeExtractionAgent {

    private final GroqAIService groqService;

    private static final String SYSTEM_PROMPT = """
        You are an expert product researcher analyzing user reviews for Swiggy Instamart,
        India's leading quick-commerce platform.

        Your task: Identify recurring THEMES from user reviews that relate to:
        1. Why users buy from the same categories repeatedly
        2. What prevents users from exploring new categories
        3. How users discover products on the platform
        4. What role habits play in shopping behavior
        5. What frustrations emerge about product discovery
        6. Trust and social proof needs

        For each theme, provide:
        - theme_name: Short descriptive name
        - description: 2-3 sentence explanation
        - frequency: How many reviews mention this (estimate)
        - sentiment: POSITIVE, NEGATIVE, NEUTRAL, or MIXED
        - supporting_quotes: 3-5 EXACT quotes from the reviews (must be verbatim)
        - confidence: 0.0 to 1.0

        Return JSON array of themes. Include 5-8 themes.
        CRITICAL: Quotes MUST be exact text from the reviews provided. Do not fabricate.
        """;

    public List<ThemeResult> extractThemes(List<Review> reviews) {
        String reviewText = reviews.stream()
            .map(r -> "[Rating:" + r.getRating() + "] " + r.getCleanedText())
            .collect(Collectors.joining("\n---\n"));

        String response = groqService.chat(SYSTEM_PROMPT, reviewText, 0.3);
        return parseThemeResults(response);
    }
}
```

Similar pattern for `SentimentAnalysisAgent`, `InsightSynthesisAgent`, `CategoryRecommendationAgent`, `ConversationAgent`.

### Step 5: Build Review Analysis Pipeline (service/ package)

**`ReviewIngestionService.java`:**
```java
// Methods:
ingestFromUpload(List<ReviewDTO> reviews)     // Manual upload
ingestFromSeedData()                          // Load from data.sql
cleanAndNormalize(Review review)              // PII scrub, language detect, dedupe
```

**`ReviewAnalysisService.java`:**
```java
// Main pipeline method:
public AnalysisReport runFullAnalysis(String reportTitle) {
    // 1. Fetch unprocessed reviews
    // 2. Form batches of ~100 reviews
    // 3. For each batch: extract themes + analyze sentiment
    // 4. Aggregate themes across all batches
    // 5. Validate all quotes against raw review text
    // 6. Synthesize insights (map to 8 project questions)
    // 7. Save AnalysisReport + ReviewInsights to DB
    // 8. Return completed report
}
```

**`QuoteValidationService.java`:**
```java
public QuoteValidationResult validateQuote(String quote, List<Review> allReviews) {
    // 1. Exact substring match
    for (Review r : allReviews) {
        if (r.getRawText().contains(quote)) return VERIFIED;
    }
    // 2. Fuzzy match (Levenshtein distance ≤ 5)
    // 3. If no match: return UNVERIFIED
}
```

### Step 6: Build Category Discovery Engine (service/ package)

**`UserBehaviorService.java`:**
```java
public UserProfile analyzeUser(Long userId) {
    // 1. Fetch all orders for user
    // 2. Extract distinct categories purchased
    // 3. Calculate category frequency distribution
    // 4. Identify unexplored categories
    // 5. Determine user segment
    // 6. Calculate discovery score (explored / total categories)
    // Return UserProfile DTO
}
```

**`CategoryRecommendationService.java`:**
```java
public List<RecommendationResponse> getRecommendations(Long userId) {
    // 1. Get user profile (purchased categories, segment, city)
    // 2. Calculate rule-based affinities (category co-occurrence matrix)
    // 3. Call CategoryRecommendationAgent with user context
    // 4. Merge rule-based + AI recommendations
    // 5. Rank by confidence score
    // 6. Attach social proof text and featured products
    // 7. Save recommendations to DB
    // 8. Return top 5
}
```

### Step 7: Build REST Controllers (controller/ package)

Standard Spring Boot `@RestController` classes. Key patterns:

```java
@RestController
@RequestMapping("/api/reviews")
public class ReviewAnalysisController {

    @PostMapping("/ingest")
    public ResponseEntity<?> ingestReviews(@RequestBody ReviewUploadRequest request) { ... }

    @PostMapping("/analyze")
    public ResponseEntity<?> runAnalysis(@RequestBody AnalysisRequest request) { ... }

    @GetMapping("/reports")
    public ResponseEntity<?> getReports() { ... }

    @GetMapping("/reports/{id}")
    public ResponseEntity<?> getReport(@PathVariable Long id) { ... }

    @PostMapping("/workflow/demo")
    public ResponseEntity<?> runDemoWorkflow() { ... }
}
```

### Step 8: Build SPA Routing Support

**`WebConfig.java`:**
```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String resourcePath, Resource location) throws IOException {
                        Resource resource = location.createRelative(resourcePath);
                        return resource.exists() && resource.isReadable()
                            ? resource
                            : new ClassPathResource("/static/index.html");
                    }
                });
    }
}
```

This ensures React Router works (any non-API path serves `index.html`).

---

## 3. Frontend Implementation — Step by Step

### Step 1: Design System (`index.css`)

Establish the complete CSS design system before building any components:
- CSS custom properties for all colors, typography, spacing
- Swiggy brand: primary orange `#FC8019`, dark backgrounds
- Google Fonts: Inter (body), Outfit (headings)
- Glass morphism card styles
- Animation keyframes (fade-in, slide-up, pulse, shimmer)
- Responsive breakpoints
- Loading skeleton styles

### Step 2: App Shell & Routing (`App.jsx`)

```jsx
import { BrowserRouter, Routes, Route } from 'react-router-dom';

function App() {
  return (
    <BrowserRouter>
      <Navbar />
      <Routes>
        <Route path="/" element={<Landing />} />
        <Route path="/workflow" element={<WorkflowDemo />} />
        <Route path="/dashboard" element={<ReviewDashboard />} />
        <Route path="/discover" element={<DiscoverFeed />} />
        <Route path="/chat" element={<ChatDiscovery />} />
        <Route path="/explore" element={<CategoryExplorer />} />
        <Route path="/metrics" element={<MetricsDashboard />} />
        <Route path="/research" element={<ResearchHub />} />
        <Route path="/slides" element={<Presentation />} />
      </Routes>
    </BrowserRouter>
  );
}
```

### Step 3: API Service (`services/api.js`)

```javascript
import axios from 'axios';

const api = axios.create({
  baseURL: '/api',
  timeout: 60000,  // 60s for AI operations
  headers: { 'Content-Type': 'application/json' }
});

// Review Analysis
export const reviewApi = {
  ingestReviews: (data) => api.post('/reviews/ingest', data),
  runAnalysis: (data) => api.post('/reviews/analyze', data),
  getReports: () => api.get('/reviews/reports'),
  getReport: (id) => api.get(`/reviews/reports/${id}`),
  getThemes: () => api.get('/reviews/themes'),
  runDemoWorkflow: () => api.post('/reviews/workflow/demo'),
  getWorkflowStatus: () => api.get('/reviews/workflow/status'),
};

// Category Discovery
export const discoveryApi = {
  getRecommendations: (userId) => api.get(`/discover/recommendations/${userId}`),
  sendChatMessage: (data) => api.post('/discover/chat', data),
  exploreCategory: (categoryId) => api.get(`/discover/explore/${categoryId}`),
  getTrending: () => api.get('/discover/trending'),
  acceptRecommendation: (recId) => api.post(`/discover/accept/${recId}`),
  dismissRecommendation: (recId) => api.post(`/discover/dismiss/${recId}`),
};

// Users & Metrics
export const userApi = {
  getUsers: (params) => api.get('/users', { params }),
  getUser: (id) => api.get(`/users/${id}`),
  getUserCategories: (id) => api.get(`/users/${id}/categories`),
};

export const metricsApi = {
  getDashboard: () => api.get('/metrics/dashboard'),
  getRecommendationStats: () => api.get('/metrics/recommendations'),
};

export const researchApi = {
  getInterviews: () => api.get('/research/interviews'),
  getInterview: (id) => api.get(`/research/interviews/${id}`),
  getValidationMatrix: () => api.get('/research/validation-matrix'),
  getSynthesis: () => api.get('/research/synthesis'),
};
```

### Step 4: Build Key Pages

**Priority order:**
1. `WorkflowDemo.jsx` — **Most important** (Deliverable 2 showcase)
2. `DiscoverFeed.jsx` — **Second most important** (Deliverable 3 showcase)
3. `ChatDiscovery.jsx` — The "wow factor" page
4. `MetricsDashboard.jsx` — Shows data orientation
5. `ReviewDashboard.jsx` — Analysis results
6. `Landing.jsx` — Entry point
7. `ResearchHub.jsx` — Interview data
8. `CategoryExplorer.jsx` — Visual exploration
9. `Presentation.jsx` — In-app slide viewer

### Step 5: Build Shared Components

- `Navbar.jsx` — Top navigation with route links, Swiggy branding
- `Card.jsx` — Glassmorphism card with hover effects
- `Button.jsx` — Primary/secondary/outline variants, loading state
- `LoadingSpinner.jsx` — Skeleton shimmer effect (not a spinner)
- `Badge.jsx` — Confidence score, sentiment, verification status
- `Chart.jsx` — Wrapper for chart visualizations (use lightweight library or CSS-only charts)

---

## 4. Seed Data Strategy

### 4.1 Categories (25)

Exact Swiggy Instamart category taxonomy:
```
Groceries, Snacks & Beverages, Household Essentials, Personal Care,
Baby Care, Pet Supplies, Kitchen & Dining, Electronics Accessories,
Health & Wellness, Ready-to-Eat, Dairy & Eggs, Fruits & Vegetables,
Bakery, Ice Cream & Frozen, Cleaning & Pest Control, Stationery,
Toys & Games, Pooja Needs, Organic & Specialty, Beverages,
Confectionery, Dry Fruits & Nuts, Munchies, Meat & Seafood,
Plant-Based
```

### 4.2 Users (50)

| Segment | Count | Behavior |
|---|---|---|
| Habitual Reorderer | 30 | Orders from 2-3 categories, 5-8 orders/month |
| Curious But Cautious | 15 | Orders from 3-4 categories, 3-5 orders/month |
| Power Browser | 5 | Orders from 5-8 categories, 6-10 orders/month |

Distribute across cities: Bangalore (15), Mumbai (12), Delhi NCR (10), Hyderabad (8), Chennai (5).

### 4.3 Products (500+)

20+ products per category with realistic names, brands, prices, and ratings.
Example for Personal Care: "Dove Shampoo 340ml", "Nivea Men Face Wash 100ml", "Colgate MaxFresh 150g", etc.

### 4.4 Orders (2000+)

Generated with realistic patterns:
- Habitual users: same 5-10 products every week from same 2-3 categories
- Curious users: mostly same products but occasionally 1-2 items from new categories
- Power browsers: diverse products across 5-8 categories

### 4.5 Reviews (500+)

Mix of:
- **Real Swiggy reviews** from Play Store (publicly available)
- **Realistic synthetic reviews** covering:
  - Category discovery friction ("Didn't know Instamart had personal care products")
  - Reorder habit patterns ("I just keep ordering the same groceries")
  - Competitive comparison ("I use Amazon for non-grocery items")
  - Trust concerns ("How do I know if this brand is good?")
  - Positive discovery ("Discovered pet food on Instamart — so convenient!")
  - Seasonal needs ("Wish I could find Diwali decorations here")

### 4.6 Interviews (6)

Pre-seeded with realistic interview data:
- R1: Habitual Reorderer, Bangalore, 28F, Software Engineer
- R2: Habitual Reorderer, Mumbai, 35M, Finance Manager
- R3: Curious But Cautious, Delhi, 24F, Marketing Executive
- R4: Habitual Reorderer, Hyderabad, 32M, Product Manager
- R5: Curious But Cautious, Bangalore, 26M, Designer
- R6: Habitual Reorderer, Chennai, 38F, Teacher

Each with key findings, quotes, and mapped insights.

---

## 5. Testing Strategy

### 5.1 Backend Tests

```
Unit Tests:
- GroqAIService — mock WebClient, test rate limiting, caching, retry logic
- QuoteValidationService — test exact match, fuzzy match, no-match scenarios
- UserBehaviorService — test segment classification, category analysis
- ReviewIngestionService — test PII scrubbing, dedup, filtering

Integration Tests:
- Full pipeline: ingest → analyze → report (with mocked Groq)
- Category recommendation flow (with mocked Groq)
- REST API endpoint tests
```

### 5.2 Frontend Tests

```
Manual Testing Checklist:
- [ ] WorkflowDemo: all 5 steps trigger correctly
- [ ] WorkflowDemo: pipeline progress visualization works
- [ ] DiscoverFeed: user selector loads all 50 users
- [ ] DiscoverFeed: recommendations load for each user
- [ ] ChatDiscovery: messages send and receive correctly
- [ ] ChatDiscovery: product cards render in chat
- [ ] MetricsDashboard: all charts render with data
- [ ] Responsive: all pages work on mobile viewport
- [ ] Cross-browser: Chrome, Safari, Firefox
```

### 5.3 End-to-End Testing

```
Critical Path 1: Review Analysis Workflow
1. Navigate to /workflow
2. Click "Start Demo"
3. Verify data sources load
4. Verify ingestion completes with review count
5. Verify AI analysis triggers and shows progress
6. Verify themes appear with verified quotes
7. Verify insights map to project questions

Critical Path 2: Category Discovery
1. Navigate to /discover
2. Select a demo user
3. Verify recommendations load with reasoning
4. Click "Explore Category" on a recommendation
5. Verify category details and products show
6. Navigate to /chat
7. Send a message ("What should I try?")
8. Verify AI responds with category suggestions
```

---

## 6. Common Pitfalls & How to Avoid Them

| Pitfall | Solution |
|---|---|
| H2 table name conflict with `ORDER` (SQL reserved word) | Use `@Table(name = "order_")` annotation |
| Groq API key committed to Git | Use env variables + `.gitignore` |
| React router paths returning 404 on refresh | Configure Spring Boot SPA fallback (WebConfig) |
| CORS errors in development | Vite proxy in dev + CorsConfig in Spring Boot |
| Groq rate limit in demo | Pre-generate results on startup + cache aggressively |
| Large data.sql slowing startup | Keep seed data compact; use batch inserts |
| Railway Dockerfile build failure | Test Docker build locally first: `docker build -t test .` |
| Frontend build not found by Spring Boot | Verify Dockerfile copies `dist/` to `src/main/resources/static/` |
