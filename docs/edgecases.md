# Edge Cases & Failure Scenarios: SwiggyDiscover

## 1. Review Ingestion Edge Cases

### 1.1 Empty or Insufficient Reviews
- **Scenario:** Scrape returns 0 reviews or fewer than 10 reviews from a source
- **Impact:** AI analysis produces unreliable themes from too-small sample
- **Mitigation:**
  - Minimum threshold: ≥20 reviews required before triggering analysis
  - Fall back to pre-loaded seed dataset of 500+ curated Swiggy reviews
  - Display warning banner in UI: "Insufficient live data — showing analysis from curated dataset"

### 1.2 Non-English and Mixed-Language Reviews
- **Scenario:** Users write reviews in Hindi, Hinglish, Tamil, Telugu, Marathi, Kannada
- **Impact:** Theme extraction degrades if prompts assume English-only input
- **Mitigation:**
  - Groq prompt includes: "Analyze reviews in any language. Translate key quotes to English for the report."
  - Pre-tag language via Unicode script detection (Devanagari, Tamil script, etc.)
  - For Hinglish (Latin script Hindi), rely on Groq's multilingual capability
  - Store original language alongside detected language code

### 1.3 Duplicate Reviews Across Sources
- **Scenario:** Same review appears on Play Store and a review aggregation site
- **Impact:** Themes over-weighted by duplicated content
- **Mitigation:**
  - SHA-256 hash of normalized text (lowercased, whitespace-collapsed) for deduplication
  - Source attribution tracked separately from dedup logic
  - Dashboard shows deduplicated count vs. raw count

### 1.4 Review Spam and Bot Content
- **Scenario:** Incentivized fake reviews ("5 stars, nice app") or competitor-planted negatives
- **Impact:** Skewed sentiment analysis and theme extraction
- **Mitigation:**
  - Filter reviews with <15 characters (removes "good", "nice", "bad", etc.)
  - Flag uniform patterns (identical text from multiple accounts in same time window)
  - Weight reviews by specificity: longer, more detailed reviews get higher analysis weight
  - Show "Reviews filtered" count transparently in UI

### 1.5 External API Rate Limits or Blocks
- **Scenario:** Google Play, Reddit, or App Store APIs throttle or block scraping requests
- **Impact:** Incomplete data ingestion
- **Mitigation:**
  - Exponential backoff with jitter (initial: 1s, max: 60s, factor: 2x)
  - Pre-loaded curated dataset of 500+ real Swiggy reviews as reliable fallback
  - Queue failed scrapes for retry; proceed analysis with available data
  - UI shows which sources succeeded and which failed

### 1.6 Extremely Long Reviews
- **Scenario:** A review exceeds 2,000 words (detailed complaint or feature request essay)
- **Impact:** Disproportionate token consumption; skews batch analysis
- **Mitigation:**
  - Truncate individual reviews to 500 words for batch analysis
  - Store full text in database for reference
  - Process outlier-length reviews in separate dedicated analysis pass

---

## 2. AI / Groq Analysis Edge Cases

### 2.1 Groq API Downtime or Timeout
- **Scenario:** Groq API returns HTTP 503, times out after 30s, or is unreachable
- **Impact:** Analysis pipeline halts; no insights generated; demo fails
- **Mitigation:**
  - Circuit breaker: 3 failures in 60 seconds → open circuit for 120 seconds
  - Serve last successful analysis from database cache
  - UI displays "AI analysis temporarily unavailable — showing cached results" with timestamp
  - Request timeout: 30 seconds with 2 retries (exponential backoff)
  - Pre-generate a "demo" analysis report on application startup as ultimate fallback

### 2.2 Quote Hallucination
- **Scenario:** Groq generates a plausible-sounding user quote that doesn't exist in any actual review
- **Impact:** Credibility of analysis destroyed — evaluators will notice fabricated quotes
- **Mitigation:**
  - **Strict validation pipeline:**
    1. Exact substring match against all raw review texts
    2. If no exact match → fuzzy match (Levenshtein distance ≤ 5 characters)
    3. If still no match → discard quote, request replacement from Groq
  - UI shows "Verified ✓" badge on validated quotes
  - Unverified quotes (if any) are flagged with "⚠ AI-paraphrased" label
  - Validation stats shown in dashboard: "42/45 quotes verified (93.3%)"

### 2.3 Irrelevant or Off-Topic Themes
- **Scenario:** Groq identifies themes about Swiggy food delivery when analyzing Instamart-specific content
- **Impact:** Analysis doesn't address the category discovery problem
- **Mitigation:**
  - Constrain system prompt: "Focus EXCLUSIVELY on: category discovery, product exploration, shopping habits, cross-category behavior, new product trial barriers, platform perception"
  - Post-process: score each theme's relevance to category discovery (0-1)
  - Filter themes below 0.5 relevance threshold
  - Allow manual theme curation in dashboard (toggle on/off)

### 2.4 Token Limit Exceeded
- **Scenario:** A batch of reviews exceeds Groq's 128K context window
- **Impact:** API error; analysis fails for that batch
- **Mitigation:**
  - Pre-calculate token count before sending (estimate: 1 token ≈ 4 characters)
  - Auto-split into sub-batches if estimated tokens > 80K (leaving room for system prompt and response)
  - Merge sub-batch results with a dedicated synthesis prompt
  - Log token usage per request for monitoring

### 2.5 Rate Limit Exhaustion
- **Scenario:** Multiple concurrent users (e.g., 3 evaluators testing simultaneously) exhaust Groq's 30 RPM or 6K TPM limits
- **Impact:** Requests fail or queue indefinitely
- **Mitigation:**
  - Server-side token bucket rate limiter (Resilience4j or custom)
  - Request priority queue: demo workflow > interactive chat > background analysis
  - Batch user requests where possible (combine 3 small prompts into 1)
  - Cache ALL analysis results; serve cached for identical queries
  - Display "AI is processing other requests — estimated wait: X seconds" in UI

### 2.6 Non-Deterministic Output
- **Scenario:** Same reviews produce different themes on different runs
- **Impact:** Evaluators may question reliability if they run the workflow twice
- **Mitigation:**
  - Temperature = 0.2–0.3 for analysis tasks (low randomness)
  - Store and version all analysis outputs with timestamps
  - Show "Confidence Score" for each theme (themes appearing in ≥2/3 multi-pass runs get higher confidence)
  - Display "Analysis generated at [timestamp]" to set expectation

---

## 3. Category Discovery MVP Edge Cases

### 3.1 Cold Start — New User with No Order History
- **Scenario:** Demo user has just "signed up" with zero purchase history
- **Impact:** Recommendation engine has no behavioral signal; suggestions feel generic
- **Mitigation:**
  - Trigger 3 onboarding questions: "What do you usually shop for?", "How many in your household?", "Any pets?"
  - Use segment-level defaults (e.g., "Young Professional, Bangalore" → suggest Personal Care, Ready-to-Eat)
  - Show trending categories: "Popular in your area this week"
  - In seed data: all 50 users have at least 5 orders (no true cold-start users in demo)

### 3.2 User Already Purchases from All Categories
- **Scenario:** A power user already buys from 15+ categories — nothing new to recommend
- **Impact:** Discovery engine feels useless; "no new categories" message is anti-climactic
- **Mitigation:**
  - Switch to sub-category recommendations ("You buy shampoo → try hair serums")
  - Recommend new brands within existing categories
  - Surface "New Products This Week" instead of "New Categories"
  - Show appreciation: "You're a Swiggy Explorer! 🎉 Here's what's trending"
  - In seed data: no user purchases from more than 8 categories (room to recommend)

### 3.3 Recommendation Rejection Loop
- **Scenario:** User dismisses 5+ recommendations in a row
- **Impact:** User trust erodes; feature feels spammy
- **Mitigation:**
  - After 3 consecutive dismissals: show "What would you like to see instead?" input
  - Reduce recommendation frequency (don't show on every page load)
  - Log dismissal reasons for model improvement
  - Switch recommendation strategy (from collaborative filtering to contextual/seasonal)
  - Show diversity: if user dismisses Personal Care, don't suggest more Personal Care

### 3.4 Category Unavailable in User's Area
- **Scenario:** AI recommends "Pet Supplies" but in reality, the user's nearest dark store doesn't stock it
- **Impact:** User clicks through, finds empty catalog, loses trust
- **Mitigation:**
  - For MVP: all 25 categories are "available" in seed data (this is a prototype, not production)
  - If building for production: filter recommendations by dark-store inventory
  - Show "Coming soon to your area! Get notified?" for unavailable categories

### 3.5 Seasonal Mismatch
- **Scenario:** Recommending "Holi colors" in September or "Winter Care" in June
- **Impact:** Irrelevant recommendations damage credibility
- **Mitigation:**
  - Month-based simple heuristics in recommendation prompt:
    - Jan-Feb: Winter care, health supplements
    - Mar-Apr: Summer, Holi, cleaning
    - Jul-Aug: Monsoon essentials
    - Oct-Nov: Diwali, festive
  - Include current month in Groq prompt context
  - For MVP: use current date-aware suggestions

### 3.6 Chat Agent Goes Off-Topic
- **Scenario:** User asks the chat agent about Swiggy food delivery, stock prices, or random topics
- **Impact:** Agent responds with irrelevant information; breaks immersion
- **Mitigation:**
  - System prompt guardrail: "You ONLY discuss Swiggy Instamart product categories and shopping. Politely redirect any off-topic questions."
  - Fallback response: "I'm here to help you discover new categories on Swiggy Instamart! What do you usually shop for?"
  - Input sanitization: detect and filter adversarial prompts

---

## 4. Deployment & Infrastructure Edge Cases

### 4.1 Railway Free Tier Exhaustion
- **Scenario:** 500 hours/month execution limit exhausted during evaluation period
- **Impact:** Application goes offline when evaluators are testing
- **Mitigation:**
  - Monitor usage via Railway dashboard (set alert at 400 hours)
  - Implement efficient sleep/wake: Railway sleeps inactive services automatically
  - If approaching limit: upgrade to Hobby plan ($5/month) before evaluation window
  - Deploy 2-3 days before deadline to maximize available hours during evaluation

### 4.2 H2 Database Loss on Container Restart
- **Scenario:** Railway restarts the container; H2 in-memory database is wiped clean
- **Impact:** All seed data (users, orders, reviews, analyses) lost; app appears empty
- **Mitigation:**
  - `schema.sql` auto-creates all tables on startup (Spring Boot auto-config)
  - `data.sql` auto-seeds all demo data on startup
  - Application startup includes seed-check: if tables are empty → run full data seeding
  - Total seed time: <10 seconds (acceptable cold-start latency)
  - Pre-generate one "demo" analysis report during seeding so results are immediately available

### 4.3 Groq API Key Expiration or Compromise
- **Scenario:** API key expires, is revoked, or is accidentally exposed
- **Impact:** All AI features stop working — analysis, recommendations, chat
- **Mitigation:**
  - Key stored as Railway environment variable (easily rotatable without code change)
  - Health check (`/api/health`) validates Groq connectivity on startup
  - If key is invalid: serve cached AI results + show banner "AI features temporarily limited"
  - Never commit key to source code; `.gitignore` includes `.env`, `application-local.yml`

### 4.4 Concurrent Evaluator Load
- **Scenario:** 3 evaluators test the app simultaneously, each triggering AI analysis
- **Impact:** Groq rate limits hit; slow responses; timeout errors
- **Mitigation:**
  - Response caching (Spring Cache + Caffeine) — identical requests return cached results
  - Queue non-critical AI requests behind interactive ones
  - Pre-generate common analysis reports during startup (zero-latency demo)
  - Use loading skeletons in UI (not spinners) — feels faster
  - Show "Processing..." with estimated time for long operations

### 4.5 Memory Pressure
- **Scenario:** H2 database + cached responses + active requests exceed 1GB Railway limit
- **Impact:** OOM kill; application crashes
- **Mitigation:**
  - JVM flag: `-Xmx512m` (leaves ~500MB for OS and overhead)
  - Caffeine cache max size: 100 entries (bounded)
  - H2 seed data is intentionally compact (~5MB total)
  - No large file uploads allowed (review upload limited to 1MB)

---

## 5. Presentation / Demo Edge Cases

### 5.1 Evaluator Tests with Adversarial Input
- **Scenario:** Evaluator types gibberish, prompt injections, or offensive content in chat
- **Impact:** AI returns nonsensical responses; security concern
- **Mitigation:**
  - Input validation: min 2 chars, max 500 chars, strip HTML/script tags
  - Groq system prompt includes: "If the user's message is not related to shopping or product categories, respond with a polite redirect."
  - Log all chat inputs for audit (non-PII)
  - Fallback: "I can help you discover new categories! What do you usually shop for on Instamart?"

### 5.2 Slow Network at Evaluator's End
- **Scenario:** Evaluator has slow internet; Groq API calls take 10+ seconds round-trip
- **Impact:** Poor UX; evaluator thinks the app is broken
- **Mitigation:**
  - Loading skeletons (shimmer effect) for all async content
  - Show cached/pre-generated data immediately; update with fresh data in background
  - Timeout after 15s on frontend with message: "Taking longer than usual — showing cached results"
  - Static assets (CSS, JS, images) served with aggressive cache headers

### 5.3 Browser Compatibility
- **Scenario:** Evaluator uses Safari, Firefox, Edge, or mobile browser
- **Impact:** CSS/JS incompatibilities; layout breaks
- **Mitigation:**
  - Target CSS features with >95% browser support (avoid cutting-edge CSS)
  - Test on Chrome, Safari, Firefox before submission
  - Responsive design for mobile viewing (evaluators may check on phone)
  - Vite's built-in polyfills and target configuration

### 5.4 Demo Workflow Fails Mid-Step
- **Scenario:** Pipeline step 3 (AI Analysis) fails due to Groq timeout while evaluator watches
- **Impact:** Incomplete demo; bad impression
- **Mitigation:**
  - Each pipeline step has independent retry logic
  - If a step fails: show error with "Retry" button + show cached results from last successful run
  - Pre-run the full workflow once during startup so there's always a complete result set
  - Pipeline status saved to DB — page refresh resumes from last successful step

---

## 6. Data Quality Edge Cases

### 6.1 Biased Review Sample
- **Scenario:** Scraped reviews are 80% 1-star (negative skew) or 80% 5-star (positive skew)
- **Impact:** Analysis shows unrealistic sentiment picture
- **Mitigation:**
  - Show rating distribution chart alongside analysis
  - Stratified sampling: ensure proportional representation across 1-5 star ratings
  - Flag in UI if distribution is heavily skewed: "Note: 78% of reviews are 1-2 stars"
  - Seed data is pre-balanced: ~20% per rating tier

### 6.2 Reviews Not About Instamart
- **Scenario:** Swiggy app reviews discuss food delivery, not Instamart grocery service
- **Impact:** Themes conflate two different products
- **Mitigation:**
  - Keyword pre-filter: keep reviews mentioning "instamart", "grocery", "delivery time", category-specific terms
  - Groq classification step: "Is this review about Instamart (grocery/quick commerce) or food delivery? Respond JSON."
  - Show filter criteria transparently: "Analyzed 423 Instamart-specific reviews (filtered from 612 total)"
  - Seed data is pre-filtered to Instamart-relevant content

### 6.3 Outdated Reviews
- **Scenario:** Reviews from 2+ years ago reflect issues that have since been fixed
- **Impact:** Themes based on stale problems; misleading insights
- **Mitigation:**
  - Default analysis window: last 6 months
  - Show date range prominently on reports
  - Allow date filtering in dashboard
  - Seed data concentrated in recent 6-month window
