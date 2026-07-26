# Deploy on Render (use email: johagox659@candaba.com)

## Why this email
Create / sign in to Render with **johagox659@candaba.com** so the live deployment is under that account.

## One-time setup (about 10 minutes)

### 1) Sign up / login
1. Open https://dashboard.render.com/register
2. Sign up with **johagox659@candaba.com** (or Continue with GitHub and link that mailbox)
3. Verify email if asked

### 2) Connect GitHub
1. In Render: **Account Settings → Connect GitHub**
2. Grant access to repo: `Vishal9662/mini-payroll-attendance`

### 3) Deploy Blueprint
1. Open https://dashboard.render.com/blueprints
2. Click **New Blueprint Instance**
3. Select repo: `Vishal9662/mini-payroll-attendance`
4. Render reads `render.yaml` and creates:
   - `payledger-db` (PostgreSQL)
   - `payledger-api` (Spring Boot)
   - `payledger-web` (Angular)
5. Click **Apply** / **Deploy**

### 4) Wait for build
- First deploy can take 10–20 minutes
- Free services may sleep; first open after idle can take ~30–60 seconds

### 5) Live URLs (expected)
- App: https://payledger-web.onrender.com
- API: https://payledger-api.onrender.com/api/health

Login:
- `admin@payroll.local` / `Admin@123`

## If free Postgres is unavailable
Render sometimes requires a paid DB plan. Then:
1. Create a free Postgres on https://neon.tech
2. In `payledger-api` env vars set:
   - `SPRING_DATASOURCE_URL` = Neon JDBC/connection string (postgres:// is auto-converted)
   - `SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD` from Neon
3. Redeploy `payledger-api`

## After deploy works
Update README Live URL if Render assigned different hostnames, then commit/push.
