# Context: Swiggy Instamart — Quick Commerce Category Discovery

## 1. Industry Context

### Quick Commerce in India (2026)

| Metric | Value |
|---|---|
| Market Size | ~$7B GMV, growing at 40% YoY |
| Key Players | Blinkit (Zomato), Swiggy Instamart, Zepto, BigBasket (Tata) |
| Delivery Promise | 10–30 minutes from hyper-local dark stores |
| Avg. Dark Store SKU Count | 5,000–8,000 products across 25+ categories |
| Primary Use Case | Grocery replenishment, snacks, household essentials |
| Growth Challenge | Category expansion beyond groceries |

### Category Distribution (Typical Quick Commerce Platform)

| Category | % of GMV |
|---|---|
| Groceries (staples, atta, dal, rice, oil) | ~45% |
| Snacks & Beverages | ~20% |
| Household Essentials (cleaning, detergent) | ~15% |
| Personal Care | ~8% |
| Baby Care | ~4% |
| Electronics Accessories | ~3% |
| Pet Care | ~2% |
| Others (kitchen, health, toys, etc.) | ~3% |

**The problem is clear:** Nearly 80% of revenue comes from just 3 categories. The remaining 22+ categories are underexplored despite being stocked in dark stores.

---

## 2. Swiggy Instamart Specifics

| Metric | Value |
|---|---|
| Monthly Active Customers | ~15M+ |
| Average Orders per User per Month | 4.5 |
| Average Categories Used per User | 2.3 (heavily skewed to Groceries + Snacks) |
| Reorder Rate | ~65% of orders are repeats of previous baskets |
| Dark Store Count | 600+ across 25+ cities |
| Total Categories Available | 25+ |
| Unique Advantage | Integrated with Swiggy food delivery ecosystem (massive cross-platform user base) |

### Why Swiggy Instamart Specifically?

1. **Largest category breadth** among Indian quick-commerce platforms (25+ vs competitors' 20+)
2. **Cross-platform synergy** — food delivery users already trust Swiggy's delivery promise
3. **Highest opportunity cost** — more categories stocked means more revenue lost from non-exploration
4. **Strong reorder culture** — 65% repeat orders means the habit loop is established but narrow

---

## 3. Competitive Landscape

| Feature | Swiggy Instamart | Blinkit | Zepto |
|---|---|---|---|
| Delivery Speed | 10–25 min | 8–15 min | 10–20 min |
| Category Breadth | 25+ categories | 20+ categories | 20+ categories |
| Personalization | Basic (Recently Ordered) | Moderate (Suggested for You) | Basic |
| Cross-sell Engine | Minimal | Banner-based | Cart-based suggestions |
| AI Integration | Search, ETA prediction | Search, dynamic pricing | Search |
| Category Discovery | Homepage banners, manual browse | "Trending" section | "New Arrivals" section |
| Dark Store Count | 600+ | 500+ | 400+ |

### Competitive Insight

**No major player has solved AI-powered cross-category discovery.** All platforms focus on:
- Within-category recommendations ("You bought shampoo → try this conditioner")
- Generic deals and banners
- Cart-based upselling

None do:
- Cross-category expansion ("You buy groceries → discover our personal care range")
- Conversational AI discovery
- Segment-specific social proof

**This is a greenfield opportunity for Swiggy to differentiate.**

---

## 4. User Behavior Insights

### Shopping Journey Patterns

```
Pattern 1: "The Reorderer" (65% of sessions)
  Open App → Tap "Reorder" / "Past Orders" → Modify Quantities → Checkout
  [User NEVER sees the category browse page]

Pattern 2: "The Deal Hunter" (20% of sessions)
  Open App → Scan Homepage Deals/Banners → Buy discounted items → Checkout
  [Explores only discounted categories — randomized, not personalized]

Pattern 3: "The Browser" (15% of sessions)
  Open App → Browse Categories → Search for specific items → Checkout
  [Most likely to discover new categories — but smallest group]
```

### Category Stickiness Data (Illustrative)

| Behavior | Stat |
|---|---|
| Users starting with Groceries who never try Personal Care on Instamart | 85% |
| Users starting with Snacks who never try Household Essentials | 72% |
| CLTV of 1-category users | ~₹8,000/year |
| CLTV of 3+ category users | ~₹24,000/year (3x) |
| 90-day retention: 1-category users | ~40% |
| 90-day retention: 3+ category users | ~72% |

### Behavioral Psychology Factors

1. **Status Quo Bias** — Users default to what worked last time; changing requires effort
2. **Choice Overload** — 25+ categories creates decision paralysis; users pick familiar ones
3. **Mental Accounting** — Users have a "grocery budget" mental model, not an "Instamart budget"
4. **Loss Aversion** — Fear of buying the wrong product in an unknown category outweighs the potential benefit
5. **Anchoring Effect** — First experience with Instamart (usually groceries) permanently anchors how users perceive the app
6. **Mere Exposure Effect** — Users trust categories they've seen others use; no visibility into peer behavior on Instamart

---

## 5. Data Sources for the AI Discovery Engine

### Sources for Review Analysis (Part 1)

| Source | Type | Estimated Volume | Access Method |
|---|---|---|---|
| Google Play Store | Swiggy app reviews | ~2,000/week | Play Store scraping / API |
| Apple App Store | Swiggy app reviews | ~500/week | App Store RSS / API |
| Reddit (r/india, r/bangalore, r/mumbai, r/swiggy) | User discussions | ~100 relevant posts/month | Reddit JSON API |
| Twitter/X | Quick-commerce mentions | ~500 relevant tweets/month | Search API |
| Community Forums (MouthShut, Trustpilot) | Swiggy reviews | ~200/month | Web scraping |
| Product Hunt discussions | Quick-commerce threads | ~50/month | Web scraping |

### Analysis Dimensions

1. **Category-specific feedback** — What do users say about specific Instamart categories?
2. **Discovery friction** — Complaints about finding products, navigation, awareness gaps
3. **Cross-category triggers** — What makes users try new categories for the first time?
4. **Competitive comparison** — Why do users use Amazon/BigBasket for non-grocery needs?
5. **Trust signals** — What builds confidence in trying an unfamiliar product category?
6. **Unmet needs** — Products or categories users wish were available or easier to find
7. **Habit patterns** — How entrenched are shopping habits and what breaks them?
8. **Segment differences** — Which user types are more experimental vs. habitual?

---

## 6. Technical Context

### Tech Stack

| Component | Technology | Rationale |
|---|---|---|
| **Backend** | Java 17 + Spring Boot 3.x | Enterprise-grade, strong JPA ecosystem, standard for PM portfolio projects |
| **Frontend** | React 18 + Vite | Modern SPA with fast dev server, rich component patterns |
| **Database** | H2 (embedded, in-memory) | Zero configuration, SQL-compatible, ideal for self-contained MVP/demo |
| **AI Engine** | Groq API (LLaMA 3.3 70B) | Ultra-fast inference (~200ms), 128K context window, free tier available |
| **Deployment** | Railway | One-click deploy from GitHub, auto-HTTPS, free/hobby tier |
| **Build** | Maven (backend) + npm (frontend) | Standard tooling, Dockerfile multi-stage build |

### Groq API Specifications

| Spec | Value |
|---|---|
| Model | `llama-3.3-70b-versatile` |
| Context Window | 128K tokens |
| Free Tier Rate Limit | 30 requests/min, 14,400 requests/day |
| Free Tier Token Limit | 6,000 tokens/min, 500,000 tokens/day |
| Average Latency | ~200ms (10x faster than OpenAI) |
| API Base URL | `https://api.groq.com/openai/v1/chat/completions` |

### Railway Deployment Constraints

| Spec | Value |
|---|---|
| Free Tier Execution | 500 hours/month |
| Memory | 1GB RAM |
| CPU | 1 vCPU |
| Storage | Ephemeral (H2 in-memory is acceptable) |
| Networking | Automatic HTTPS, custom domain support |
| Build | Dockerfile or Nixpacks auto-detection |

---

## 7. Project Deliverables Mapping

| Graduation Requirement | Our Implementation |
|---|---|
| **Part 1: AI Discovery Engine** | Review Analysis Workflow — Spring Boot API + React dashboard that ingests reviews from multiple sources, analyzes with Groq AI, and surfaces themes/insights. Deployed as interactive web app on Railway. |
| **Part 2: User Research** | 5–6 structured interviews with target-segment respondents, documented with key findings, quotes, and synthesis |
| **Part 3: Problem Definition** | Data-backed problem statement validated through AI research + primary interviews, documented in slide deck |
| **Part 4: AI-Native MVP** | "SwiggyDiscover" — AI-powered category recommendation engine with personalized feed, conversational chat, and social proof. Deployed on Railway. |
| **10-Slide PDF Deck** | Created in Google Slides / Canva, exported as PDF |
| **Review Workflow Link** | Railway URL → `/workflow` route |
| **Prototype Link** | Railway URL → `/discover` route |

---

## 8. Scoring Strategy — Targeting 80%+

| Parameter (25% each) | Strategy |
|---|---|
| **Presentation / Communication** | Premium slide design with Swiggy brand colors; slide titles as key messages; charts/visuals over text; clear narrative arc (research → problem → solution → impact) |
| **Clarity & Depth of Thought** | Multi-layered root cause analysis; explicit user segmentation; hypothesis-driven; clear mapping from AI insights → interview validation → problem frame |
| **Creativity of Solution** | Conversational AI discovery (not recommendation carousels); segment-specific social proof; contextual triggers; "Discovery Score" gamification; live interactive demo |
| **Data & Metrics Orientation** | North Star + supporting + guardrail metrics; A/B test design; impact sizing with realistic estimates; category expansion funnel; CLTV differential quantification |

### Differentiation Tactics
1. **Live working demo** — Not just a prototype, but a deployed, interactive system anyone can test
2. **Real review analysis** — Actual Swiggy reviews analyzed with AI, not hypothetical data
3. **Conversational AI** — Users can "chat" with the discovery engine, not just see static recommendations
4. **Metrics dashboard** — Real-time analytics showing category expansion rates and recommendation performance
5. **Interview-validated** — Clear traceability from AI insight → interview finding → solution design decision
