# Deployment Guide: SwiggyDiscover on Railway

## 1. Prerequisites

### Accounts Required

| Service | URL | What You Need |
|---|---|---|
| **GitHub** | github.com | Repository to host code (Railway deploys from GitHub) |
| **Railway** | railway.app | Deployment platform (sign up with GitHub) |
| **Groq** | console.groq.com | AI API key (sign up, generate API key from dashboard) |

### Local Tools Required

| Tool | Command to Verify | Install Guide |
|---|---|---|
| Docker | `docker --version` | docker.com/get-started |
| Git | `git --version` | git-scm.com |
| Java 17 | `java --version` | adoptium.net |
| Maven | `mvn --version` | maven.apache.org |
| Node.js 18 | `node --version` | nodejs.org |

---

## 2. Project Structure for Deployment

```
GRADUATION PROJECT/
├── backend/
│   ├── pom.xml
│   └── src/
├── frontend/
│   ├── package.json
│   └── src/
├── Dockerfile              ← Railway uses this
├── railway.toml            ← Railway configuration
├── .gitignore
└── README.md
```

---

## 3. Dockerfile (Multi-Stage Build)

```dockerfile
# ============================================
# Stage 1: Build React Frontend
# ============================================
FROM node:18-alpine AS frontend-build

WORKDIR /app/frontend

# Install dependencies first (for Docker layer caching)
COPY frontend/package*.json ./
RUN npm ci --production=false

# Copy source and build
COPY frontend/ ./
RUN npm run build

# ============================================
# Stage 2: Build Spring Boot Backend
# ============================================
FROM maven:3.9-eclipse-temurin-17 AS backend-build

WORKDIR /app

# Copy Maven config and download dependencies (for caching)
COPY backend/pom.xml ./
RUN mvn dependency:go-offline -B

# Copy source code
COPY backend/src/ ./src/

# Copy React build into Spring Boot's static resources
COPY --from=frontend-build /app/frontend/dist ./src/main/resources/static

# Package the JAR
RUN mvn clean package -DskipTests -B

# ============================================
# Stage 3: Production Runtime
# ============================================
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Copy the built JAR
COPY --from=backend-build /app/target/*.jar app.jar

# Railway sets PORT environment variable
EXPOSE 8080

# JVM memory tuning for Railway's 1GB limit
ENTRYPOINT ["java", \
  "-Xmx512m", \
  "-Xms256m", \
  "-XX:+UseG1GC", \
  "-XX:MaxGCPauseMillis=200", \
  "-jar", "app.jar", \
  "--spring.profiles.active=prod"]
```

**Why multi-stage?**
- Stage 1 (frontend-build): 300MB+ Node modules stay in build layer, not final image
- Stage 2 (backend-build): 500MB+ Maven dependencies stay in build layer
- Stage 3 (runtime): Only JRE + JAR → final image is ~200MB

---

## 4. Railway Configuration

### `railway.toml`

```toml
[build]
builder = "DOCKERFILE"
dockerfilePath = "./Dockerfile"

[deploy]
healthcheckPath = "/api/health"
healthcheckTimeout = 300
restartPolicyType = "ON_FAILURE"
restartPolicyMaxRetries = 3
```

### `.gitignore`

```gitignore
# Java
backend/target/
*.class
*.jar
*.war

# Maven
.mvn/

# Node
frontend/node_modules/
frontend/dist/

# IDE
.idea/
*.iml
.vscode/
.DS_Store

# Environment
.env
*.env
application-local.yml

# Docker
docker-compose.override.yml
```

---

## 5. Deployment Steps

### Step 1: Prepare Groq API Key

1. Go to [console.groq.com](https://console.groq.com)
2. Sign up / Log in
3. Navigate to API Keys → Create API Key
4. Copy the key (starts with `gsk_...`)
5. **Never commit this key to code**

### Step 2: Test Docker Build Locally

```bash
# From project root (GRADUATION PROJECT/)
docker build -t swiggy-discover .

# Run locally to test
docker run -p 8080:8080 \
  -e GROQ_API_KEY=gsk_your_key_here \
  -e SPRING_PROFILES_ACTIVE=prod \
  swiggy-discover

# Open http://localhost:8080 and verify:
# - Landing page loads
# - /workflow page loads
# - /discover page loads
# - /api/health returns 200
```

### Step 3: Push to GitHub

```bash
cd "GRADUATION PROJECT"
git init
git add .
git commit -m "Initial commit: SwiggyDiscover MVP"
git remote add origin https://github.com/YOUR_USERNAME/swiggy-discover.git
git branch -M main
git push -u origin main
```

### Step 4: Deploy on Railway

1. **Go to** [railway.app](https://railway.app) → Log in with GitHub

2. **Create New Project:**
   - Click "New Project"
   - Select "Deploy from GitHub Repo"
   - Choose your `swiggy-discover` repository
   - Railway auto-detects the Dockerfile

3. **Set Environment Variables:**
   - Go to your service → Variables tab
   - Add:
     ```
     GROQ_API_KEY = gsk_your_actual_key_here
     SPRING_PROFILES_ACTIVE = prod
     PORT = 8080
     ```

4. **Configure Networking:**
   - Go to Settings → Networking
   - Click "Generate Domain" to get a public URL
   - Example: `swiggy-discover-production.up.railway.app`

5. **Wait for Build:**
   - Railway builds the Docker image (3-5 minutes first time)
   - Health check at `/api/health` must return 200
   - Watch build logs for any errors

6. **Verify Deployment:**
   - Open `https://your-app.up.railway.app/` — Landing page
   - Open `https://your-app.up.railway.app/workflow` — Review Analysis
   - Open `https://your-app.up.railway.app/discover` — Category Discovery
   - Open `https://your-app.up.railway.app/api/health` — Should return `{"status": "UP"}`

### Step 5: Submit Links

Use the **same Railway URL** for both deliverables:

| Deliverable | URL |
|---|---|
| Review Analysis Workflow | `https://your-app.up.railway.app/workflow` |
| Deployed Prototype | `https://your-app.up.railway.app/discover` |

---

## 6. Environment Variables Reference

| Variable | Required | Default | Description |
|---|---|---|---|
| `GROQ_API_KEY` | ✅ | — | Groq API key for AI inference |
| `SPRING_PROFILES_ACTIVE` | ✅ | `default` | Set to `prod` for production |
| `PORT` | ✅ | `8080` | Railway sets this automatically |
| `JAVA_OPTS` | ❌ | — | Additional JVM options (if needed) |

---

## 7. Production Checklist

### Before Submission

- [ ] `/api/health` returns `{"status": "UP"}`
- [ ] Landing page (`/`) loads with navigation
- [ ] Review Workflow (`/workflow`) loads and demo runs successfully
- [ ] Category Discovery (`/discover`) loads with user recommendations
- [ ] Chat (`/chat`) sends/receives messages
- [ ] Metrics (`/metrics`) shows charts with data
- [ ] No Groq API key in source code (check git log!)
- [ ] H2 console disabled (prod profile)
- [ ] CORS configured for Railway domain only
- [ ] Responsive on mobile viewports
- [ ] Works on Chrome, Safari, Firefox
- [ ] Application restarts correctly (cold start: seed data loads)

### Performance Targets

| Metric | Target |
|---|---|
| Cold start (with data seeding) | < 30 seconds |
| Landing page load | < 2 seconds |
| API response (cached) | < 100ms |
| API response (Groq AI call) | < 5 seconds |
| Full analysis pipeline | < 60 seconds |
| Memory usage | < 800MB |

---

## 8. Troubleshooting

### Common Issues

| Issue | Symptom | Fix |
|---|---|---|
| **Build fails: frontend** | `npm ci` or `npm run build` error | Check `frontend/package.json` is valid; ensure no native dependencies |
| **Build fails: backend** | `mvn package` error | Check `pom.xml` dependencies; ensure Java 17 target |
| **Health check fails** | Railway shows "unhealthy" | Increase `healthcheckTimeout` in `railway.toml` to 300s; check startup logs |
| **App crashes on start** | OOM kill in Railway logs | Reduce `-Xmx` to 384m; check for memory leaks in seed data |
| **React routes 404** | `/workflow` returns 404 on refresh | Verify `WebConfig.java` SPA fallback is working |
| **CORS error** | Browser console shows CORS blocked | Check `CorsConfig.java` allows Railway domain |
| **Groq API fails** | 401 Unauthorized | Check `GROQ_API_KEY` env variable is set correctly in Railway |
| **Groq rate limited** | 429 Too Many Requests | Verify caching is working; reduce concurrent AI calls |
| **H2 data missing** | App shows empty data | Check `spring.sql.init.mode=always` in `application.yml` |
| **Slow startup** | >60s cold start | Reduce seed data size; ensure `data.sql` uses batch inserts |

### Checking Railway Logs

1. Railway Dashboard → Your Service → Deployments tab
2. Click latest deployment → View Logs
3. Look for:
   - `Started SwiggyDiscoverApplication in X seconds`
   - Any `ERROR` or `WARN` lines
   - Groq connectivity check result

### Emergency Fallback

If Railway has issues during evaluation period:
1. **Option A:** Redeploy — Push an empty commit to trigger rebuild: `git commit --allow-empty -m "redeploy" && git push`
2. **Option B:** Restart — Railway Dashboard → Service → Restart
3. **Option C:** Local backup — Run locally with `docker run` and use ngrok for temporary public URL

---

## 9. Cost Estimation

| Service | Tier | Monthly Cost | Notes |
|---|---|---|---|
| Railway | Free / Hobby ($5) | $0–5 | 500 hours free; Hobby for guaranteed uptime |
| Groq | Free | $0 | 30 RPM, 14.4K requests/day — sufficient for demo |
| GitHub | Free | $0 | Public or private repo |
| **Total** | | **$0–5/month** | |

### Railway Free Tier Math
- 500 hours/month = ~16 hours/day
- If app is idle most of the time (auto-sleep), this is sufficient
- During evaluation period (Aug 4–15): ~11 days × 24 hours = 264 hours — fits in free tier
- If concerned: upgrade to Hobby ($5) for guaranteed availability

---

## 10. Post-Deployment Monitoring

### What to Monitor Before Submission

1. **Uptime:** Visit your app URL daily from Aug 1–15 to ensure it's running
2. **Groq API:** Check `console.groq.com` → Usage to ensure you haven't exhausted limits
3. **Railway Usage:** Check `railway.app` → Usage to monitor execution hours
4. **Functionality:** Run through the critical paths (workflow demo, discovery, chat) once per day

### Setting Up Monitoring (Optional but Recommended)

```bash
# Simple cron-like check using a free uptime monitor
# Use uptimerobot.com (free) to monitor:
# - https://your-app.up.railway.app/api/health
# - Alert you via email if it goes down
```

---

## 11. Custom Domain (Optional)

If you have a custom domain:

1. Railway Dashboard → Service → Settings → Custom Domains
2. Add your domain (e.g., `swiggy-discover.yourdomain.com`)
3. Add CNAME record in your DNS: `CNAME → your-app.up.railway.app`
4. Railway provisions SSL automatically

For this project, the default Railway URL is sufficient.
