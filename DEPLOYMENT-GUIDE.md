# StockFlow - Deployment Guide

## Overview

This guide covers deploying StockFlow to production using free/affordable hosting options.

## Recommended Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                     Your Domain (Optional)                   │
│                  stockflow.yourname.com                      │
└────────────────────────┬────────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────────┐
│                  Frontend (Vercel/Netlify)                   │
│                 - React Build (Static)                       │
│                 - Auto HTTPS                                 │
│                 - Global CDN                                 │
└────────────────────────┬────────────────────────────────────┘
                         │ API Calls
┌────────────────────────▼────────────────────────────────────┐
│              Backend (Railway/Render/Fly.io)                 │
│              - Spring Boot JAR                               │
│              - Environment Variables                         │
│              - Auto HTTPS                                    │
└────────────────────────┬────────────────────────────────────┘
                         │ JDBC
┌────────────────────────▼────────────────────────────────────┐
│             Database (Railway/Aiven/PlanetScale)             │
│             - MySQL 8                                        │
│             - Managed Backups                                │
│             - SSL Connection                                 │
└─────────────────────────────────────────────────────────────┘
```

---

## Deployment Options Comparison

| Service | Frontend | Backend | Database | Free Tier | Best For |
|---------|----------|---------|----------|-----------|----------|
| **Railway** | ✅ | ✅ | ✅ | $5 credit | All-in-one |
| **Render** | ✅ | ✅ | ✅ | Limited | Easy setup |
| **Vercel** | ✅ | ❌ | ❌ | Generous | Frontend |
| **Fly.io** | ✅ | ✅ | ✅ | Limited | Flexible |
| **Heroku** | ✅ | ✅ | ❌ | No free tier | Legacy |

---

## Option 1: Railway (Recommended - All-in-One) 🚀

**Why Railway?**
- Deploy everything in one place (frontend, backend, database)
- Automatic HTTPS
- GitHub integration
- $5 free credit (good for testing)
- Easy environment management

### Step-by-Step Deployment

#### 1. Prepare Your Project

First, let's create production configurations:

**Backend Configuration** (`application-prod.properties`):
```properties
# Create this file: src/main/resources/application-prod.properties
spring.datasource.url=${DATABASE_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# Security
server.port=${PORT:8080}
```

**Frontend Configuration** (update `vite.config.js`):
```javascript
export default defineConfig({
  plugins: [react()],
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: import.meta.env.VITE_API_URL || 'http://localhost:8080',
        changeOrigin: true,
        secure: false,
      }
    }
  },
  build: {
    outDir: 'dist',
    sourcemap: false
  }
})
```

**Environment Variables** (create `.env.production` in frontend):
```
VITE_API_URL=https://your-backend.railway.app
```

#### 2. Deploy to Railway

**A. Sign Up**
1. Go to https://railway.app
2. Sign up with GitHub
3. Authorize Railway to access your repositories

**B. Deploy Backend + Database**

1. Click "New Project" → "Deploy MySQL"
2. Once created, note the connection details
3. Click "New" → "GitHub Repo" → Select "StockFlow"
4. Railway auto-detects Maven/Spring Boot
5. Add environment variables:
   ```
   SPRING_PROFILES_ACTIVE=prod
   DATABASE_URL=jdbc:mysql://[RAILWAY_DB_HOST]:3306/railway
   DB_USERNAME=[from MySQL service]
   DB_PASSWORD=[from MySQL service]
   JAVA_TOOL_OPTIONS=-Xmx512m
   ```
6. Deploy will start automatically
7. Get your backend URL: `https://stockflow-backend-xyz.railway.app`

**C. Deploy Frontend**

1. In Railway, click "New" → "Empty Service"
2. Connect to same GitHub repo but set root directory to `/frontend`
3. Add build command: `npm install && npm run build`
4. Add start command: `npx serve -s dist -l 3000`
5. Add environment variable:
   ```
   VITE_API_URL=https://[your-backend-url].railway.app
   ```
6. Deploy
7. Get frontend URL: `https://stockflow-frontend-xyz.railway.app`

---

## Option 2: Render + Vercel (Recommended for Free Hosting)

**Architecture:**
- Frontend: Vercel (Free, unlimited)
- Backend: Render (Free with sleep)
- Database: Render PostgreSQL or Railway MySQL

### Backend on Render

1. **Sign Up**: https://render.com
2. **New Web Service** → Connect GitHub → Select StockFlow
3. **Settings**:
   - Name: `stockflow-api`
   - Region: Choose closest
   - Branch: `main`
   - Root Directory: leave empty
   - Build Command: `mvn clean package -DskipTests`
   - Start Command: `java -jar target/stockflow-1.0.0.jar`
4. **Environment Variables**:
   ```
   SPRING_PROFILES_ACTIVE=prod
   DATABASE_URL=[from database]
   DB_USERNAME=[from database]
   DB_PASSWORD=[from database]
   ```
5. Click "Create Web Service"
6. Note URL: `https://stockflow-api.onrender.com`

**⚠️ Render Free Tier**: Spins down after 15 min of inactivity (cold start ~30s)

### Frontend on Vercel

1. **Sign Up**: https://vercel.com
2. **Import Project** → Select StockFlow from GitHub
3. **Configure**:
   - Framework: Vite
   - Root Directory: `frontend`
   - Build Command: `npm run build`
   - Output Directory: `dist`
4. **Environment Variables**:
   ```
   VITE_API_URL=https://stockflow-api.onrender.com
   ```
5. Click "Deploy"
6. Get URL: `https://stockflow-yourname.vercel.app`

---

## Option 3: Fly.io (Developer-Friendly)

**Best for:** Developers comfortable with CLI and Docker

### Prerequisites
```bash
# Install Fly CLI
# Windows (PowerShell)
iwr https://fly.io/install.ps1 -useb | iex

# Sign up
fly auth signup
```

### Deploy Backend

1. Create `Dockerfile` in root:
```dockerfile
FROM eclipse-temurin:17-jdk-alpine as build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN apk add --no-cache maven
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/stockflow-1.0.0.jar app.jar
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
```

2. Initialize and Deploy:
```bash
fly launch --name stockflow-api
fly secrets set SPRING_PROFILES_ACTIVE=prod
fly secrets set DATABASE_URL=jdbc:mysql://...
fly deploy
```

### Deploy Frontend

Similar process with Node.js Dockerfile in frontend folder.

---

## Database Options

### Option A: Railway MySQL (Recommended)
- **Cost**: Included in $5 credit
- **Setup**: One-click in Railway dashboard
- **Automatic backups**

### Option B: Aiven MySQL (Free Tier)
1. Sign up: https://aiven.io
2. Create MySQL service
3. Get connection string
4. Use in your backend env vars

### Option C: PlanetScale (Free - MySQL compatible)
1. Sign up: https://planetscale.com
2. Create database
3. Get connection string
4. Works with StockFlow without changes

---

## Pre-Deployment Checklist

### Backend Changes Needed

1. **Create `application-prod.properties`** (see Option 1)

2. **Update `SecurityConfig.java`** - Add production CORS:
```java
@Bean
CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(Arrays.asList(
        "http://localhost:3000",
        "https://your-frontend.vercel.app" // Add production URL
    ));
    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    configuration.setAllowedHeaders(Arrays.asList("*"));
    configuration.setAllowCredentials(true);
    // ... rest of configuration
}
```

3. **Update `pom.xml`** - Ensure correct jar name:
```xml
<build>
    <finalName>stockflow-${project.version}</finalName>
    ...
</build>
```

### Frontend Changes Needed

1. **Update `api.js`** - Use environment variable:
```javascript
const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

const api = axios.create({
  baseURL: API_BASE_URL,
  // ... rest
});
```

2. **Create `.env.production`**:
```
VITE_API_URL=https://your-backend-url.railway.app
```

3. **Update `vite.config.js`** (remove proxy for production):
```javascript
export default defineConfig({
  plugins: [react()],
  build: {
    outDir: 'dist',
    sourcemap: false
  }
  // No proxy in production - direct API calls
})
```

---

## Post-Deployment Setup

### 1. Test All Features
- [ ] Login works
- [ ] Products CRUD
- [ ] Suppliers CRUD  
- [ ] Sales creation
- [ ] Stock reduction on sale
- [ ] Low stock alerts

### 2. Update README
Add live demo link:
```markdown
## Live Demo

🌐 **Frontend**: https://stockflow.vercel.app
🔗 **API**: https://stockflow-api.railway.app/api/health

**Demo Credentials**:
- Username: `owner`
- Password: `password`
```

### 3. Monitor Performance
- Check Render/Railway logs for errors
- Monitor database connections
- Check API response times

---

## Recommended Approach

**For Portfolio (Best Free Option):**
```
Frontend: Vercel (Free, fast, reliable)
Backend: Render (Free with sleep - acceptable for portfolio)
Database: Railway MySQL ($5 credit) or PlanetScale (Free)
```

**For Production (Best Performance):**
```
Frontend: Vercel ($0)
Backend: Railway ($5-10/month)
Database: Railway MySQL ($5-10/month)
Total: ~$10-20/month
```

---

## Next Steps

1. Choose your deployment platform
2. I'll help you create the necessary configuration files
3. We'll update CORS and environment setup
4. Deploy step-by-step
5. Test everything
6. Update README with live links

**Which option would you like to proceed with?**
- Option 1: Railway (All-in-one)
- Option 2: Render + Vercel (Free)
- Option 3: Fly.io (CLI-based)

Let me know and I'll help you set it up! 🚀
