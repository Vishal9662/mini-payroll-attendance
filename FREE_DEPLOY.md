# Free deploy (NO credit card)

Render asks for a card mainly when you create their **database**.  
Use this stack instead — all free tiers, no card needed:

| Piece | Free host | Card? |
|-------|-----------|-------|
| Database | [Neon](https://neon.tech) Postgres | No |
| Backend API | [Render](https://dashboard.render.com) **Web Service only** (no Render DB) | Usually no |
| Frontend | [Vercel](https://vercel.com) | No |

Use email: **johagox659@candaba.com**

---

## Step 1 — Free Postgres on Neon (2 minutes)

1. Open https://console.neon.tech/signup  
2. Sign up with `johagox659@candaba.com` or GitHub  
3. Create project → copy the connection string  
   Example: `postgresql://user:pass@ep-xxxx.aws.neon.tech/neondb?sslmode=require`

Keep this string ready.

---

## Step 2 — Backend on Render (Web Service only)

1. Open https://dashboard.render.com  
2. **New → Web Service** (do **not** create Postgres / Blueprint with DB)  
3. Connect GitHub repo: `Vishal9662/mini-payroll-attendance`  
4. Settings:
   - **Root Directory:** `backend`
   - **Runtime:** Docker  
   - **Dockerfile Path:** `./Dockerfile`
   - **Instance type:** Free  
5. Environment variables:

```text
SPRING_DATASOURCE_URL=postgresql://USER:PASSWORD@HOST/DB?sslmode=require
SPRING_DATASOURCE_USERNAME=USER
SPRING_DATASOURCE_PASSWORD=PASSWORD
JWT_SECRET=ChangeThisToALongRandomSecretKeyAtLeast32Chars
CORS_ALLOWED_ORIGINS=https://YOUR-VERCEL-APP.vercel.app
```

(Paste Neon values for USER/PASSWORD/HOST/DB.)

6. Deploy → wait for green status  
7. Copy API URL, example: `https://mini-payroll-xxxx.onrender.com`

Health check: `https://<api-host>/api/health`

> If Render still forces a card even for Free Web Service, use **Koyeb** instead (Step 2B below).

---

## Step 2B — Backup API host: Koyeb (if Render wants a card)

1. https://app.koyeb.com/auth/signup  
2. New Service → GitHub → same repo  
3. Builder: Dockerfile, path `backend/Dockerfile`, workdir `backend`  
4. Same env vars as above  
5. Public URL ends with `.koyeb.app`

---

## Step 3 — Frontend on Vercel (no card)

1. Open https://vercel.com/signup  
2. Continue with GitHub  
3. **Add New Project** → `Vishal9662/mini-payroll-attendance`  
4. Configure:
   - **Root Directory:** `frontend`
   - **Framework Preset:** Angular  
   - **Build Command:** `npm run build -- --configuration=production`
   - **Output Directory:** `dist/frontend`
5. Environment variable (Production):

```text
API_URL=https://YOUR-API-HOST/api
```

6. Also set build env so Angular picks it up — see `frontend/vercel.json`  
7. Deploy

---

## Step 4 — Fix CORS

In Render/Koyeb API service, set:

```text
CORS_ALLOWED_ORIGINS=https://your-app.vercel.app
```

Redeploy API once.

---

## Step 5 — What to submit

```text
GitHub: https://github.com/Vishal9662/mini-payroll-attendance
Live App: https://<your-app>.vercel.app
API Health: https://<your-api>/api/health

Login: admin@payroll.local / Admin@123
```

Update README Live URL section with the real links.

---

## Notes

- Free Render API **sleeps after ~15 min idle** → first open can take 30–60s. Mention this to evaluators if needed.
- Neon free DB is permanent enough for this assignment.
- Do **not** use Render Blueprint `render.yaml` if it tries to create a paid/card-gated database.
