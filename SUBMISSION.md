# How to submit this assessment (GitHub + Live URL)

Evaluators must open the app in a browser **without** running Docker or installing anything.
That means you need:

1. **GitHub repository URL** (source code + README)
2. **Permanent Live URL** (hosted in the cloud, not on your laptop)

> The Cloudflare `trycloudflare.com` link is only a temporary demo. It dies when your PC sleeps or `cloudflared` stops. **Do not submit only that.**

---

## Part A — Put the project on GitHub

### 1. Create a repo on GitHub

1. Go to [https://github.com/new](https://github.com/new)
2. Name it e.g. `mini-payroll-attendance`
3. Keep it **Public** (unless the assignment says private)
4. Do **not** add README/license (project already has them)

### 2. Push this project (from project folder)

```powershell
cd C:\Users\ADMIN\Downloads\Assignment

git add .
git commit -m "Initial commit: Mini Payroll and Attendance System (Java 17 + Angular 15)"

git branch -M main
git remote add origin https://github.com/<YOUR_USERNAME>/mini-payroll-attendance.git
git push -u origin main
```

If Git asks you to login, use a GitHub Personal Access Token as the password:
[https://github.com/settings/tokens](https://github.com/settings/tokens)

### 3. What you will share

`https://github.com/<YOUR_USERNAME>/mini-payroll-attendance`

---

## Part B — Deploy a permanent Live URL (recommended: Render)

You will deploy **3 things**:


| Piece    | What it is                   |
| -------- | ---------------------------- |
| MySQL    | Database                     |
| Backend  | Spring Boot API (Docker)     |
| Frontend | Angular build (Docker/nginx) |


### Option 1 — Render (simple, free-ish)

1. Create account: [https://render.com](https://render.com)
2. Create a **MySQL** database (or use a free external MySQL like Railway/Aiven and copy the JDBC URL)
3. Create **Web Service** for backend:
  - Connect your GitHub repo
  - Root directory: `backend`
  - Runtime: **Docker**
  - Dockerfile path: `Dockerfile`
  - Health check path: `/api/health`
  - Environment variables:

```text
DATABASE_URL=jdbc:mysql://<HOST>:3306/<DB>?useSSL=true&allowPublicKeyRetrieval=true&serverTimezone=UTC
DATABASE_USERNAME=<user>
DATABASE_PASSWORD=<password>
JWT_SECRET=<long-random-secret-at-least-32-chars>
CORS_ALLOWED_ORIGINS=https://<your-frontend-service>.onrender.com
```

1. Create **Web Service** for frontend:
  - Root directory: `frontend`
  - Runtime: **Docker**
  - Dockerfile path: `Dockerfile.full`
  - Docker build arg:

```text
API_URL=https://<your-backend-service>.onrender.com/api
```

1. After both are live, update `README.md` Live URL section with the frontend URL.

### Option 2 — Railway (often easiest for full stack)

1. Create account: [https://railway.app](https://railway.app)
2. New Project → Deploy from GitHub repo
3. Add MySQL plugin
4. Deploy `backend` service (Dockerfile) and set DB env vars from MySQL plugin
5. Deploy `frontend` with `Dockerfile.full` and `API_URL` pointing to backend public URL
6. Generate public domains for both services

---

## Part C — What to send evaluators

Send exactly this:

```text
GitHub: https://github.com/<YOUR_USERNAME>/mini-payroll-attendance
Live App: https://<your-frontend>.onrender.com
API Health: https://<your-backend>.onrender.com/api/health

Demo login:
Admin: admin@payroll.local / Admin@123
Employee: alex@payroll.local / Employee@123
```

Also make sure README Live URL matches the permanent links.

---

## Checklist before submitting

- [ ] Code is on GitHub and README opens correctly
- [ ] Live frontend URL opens without VPN/login
- [ ] Login works from another device/network (phone hotspot is a good test)
- [ ] Create employee / mark attendance / leave / payroll all work on live URL
- [ ] Health endpoint returns `{"status":"UP"}`
- [ ] You can explain payroll formula and RBAC in discussion

---

## Important notes

- Free cloud services may **sleep** after idle time. First open can take 30–60 seconds — mention that in submission if needed.
- Do **not** rely on `localhost` or Cloudflare quick tunnels for final submission.
- Keep demo passwords in README (assignment evaluation expects them).

