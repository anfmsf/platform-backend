# Frontend Blueprint — Web & Mobile

High-level blueprint for web and mobile frontends, with **configurable company name and service names** so the same apps can be rebranded for different organisations. No implementation details—architecture and design only.

---

## 1. Overview

| Client | Purpose | Codebase | Backend |
|--------|---------|----------|---------|
| **Web** | Browser (desktop/tablet/mobile) | Separate repo or monorepo package | API Gateway `http://<gateway>/` |
| **Mobile** | Native or cross-platform (iOS/Android) | Separate repo or monorepo package | Same API Gateway |

Both clients talk only to the **API Gateway** (same base URL, JWT, same REST contracts as in [API.md](API.md)). No direct calls to individual backend services.

---

## 2. One UI vs Two UIs (Customer vs Provider)

You can ship either **one unified UI** (customer + provider in the same app) or **two separate UIs** (customer app + provider app). Same backend and auth for both.

### Option A — One UI (unified)

- **One web app** and **one mobile app**.
- Both **customer** and **provider** flows live in the same codebase.
- After login, the **user role** (CUSTOMER / PROVIDER) decides what they see: different nav, tabs, and screens (e.g. customer: “Book”, “My bookings”; provider: “My jobs”, “Availability”, “Earnings”).
- If a user can be both (e.g. switch role or dual role), one app can offer a role switcher or separate sections.

| Pros | Cons |
|------|------|
| Single codebase, one URL / one app store listing | Larger bundle; need clear role-based UX |
| One place for users who are both customer and provider | Customer and provider UX tied to same release cycle |
| One deployment and one config to maintain | |

**Best for:** Most marketplaces (UrbanClap-style), single brand, same audience may book or provide.

---

### Option B — Two UIs (separate)

- **Customer web app** + **Provider web app** (and optionally **Customer mobile app** + **Provider mobile app**, or one mobile app with role-based entry).
- Separate codebases, or two “entry points” (e.g. `app-customer` and `app-provider`) in one repo sharing common code (auth, API client, design system).

| Pros | Cons |
|------|------|
| Focused UX per audience; provider app can feel like a “pro dashboard” | Two deployments, two app store listings (if mobile split) |
| Can rebrand or ship provider app independently | Shared logic (auth, API) should live in a shared package |
| Smaller per-app surface area | Users who are both need two apps or a switcher |

**Best for:** B2B-heavy provider tools, or when customer and provider products are sold/positioned separately.

---

### Recommendation

- **Default:** **Option A (one UI)** — one web app and one mobile app with **role-based navigation** (customer vs provider screens based on JWT role). Simpler to build and operate; backend already has a single set of APIs and roles.
- **Choose Option B** if you explicitly want separate customer and provider products (e.g. different domains, different app store apps, or different teams owning each).

The rest of this blueprint assumes **Option A** (unified) unless noted; the same config (company name, service names) applies to both roles.

---

## 3. Web Frontend Blueprint

### 3.1 Stack (recommended)

- **Framework**: React-based SPA or Next.js (SSR/SSG optional).
- **State**: Global state (auth, user) + server state (React Query / SWR / similar) for API data.
- **Auth**: Store access + refresh tokens (e.g. memory + httpOnly cookie or secure storage); send `Authorization: Bearer <access_token>`; refresh when 401.
- **UI**: Component library + CSS approach (e.g. Tailwind) with theme variables for colours/fonts so branding can be overridden.
- **Build**: Single-page app or static export; deployable to any static host (CDN, Vercel, Netlify, S3+CloudFront) or behind your own domain.

### 4.2 High-level structure

```
web/
├── app/ or src/
│   ├── (auth)           # Login, signup, forgot password
│   ├── (customer)       # Browse catalog, book, pay, reviews, profile
│   ├── (provider)       # Provider dashboard, availability, bookings
│   ├── (admin)          # Admin-only screens (optional)
│   ├── layout / shell   # Shell with nav, footer, branding
│   └── config / theme   # Load branding + config (see §5)
├── api/                 # API client (base URL, interceptors, refresh)
├── components/          # Reusable UI; use config for labels
└── assets/              # Logos, favicons (overridable per brand)
```

### 3.3 Deployment

- **Build**: One build per environment (e.g. dev, staging, prod); **branding/organisation config** injected via env or config endpoint (see §5).
- **Hosting**: Static hosting or Node server (if SSR). Domain points to host; API base URL is configurable (e.g. `NEXT_PUBLIC_API_URL` or equivalent).

---

## 4. Mobile Frontend Blueprint

### 4.1 Stack (recommended)

- **Approach**: One codebase, two apps—**React Native** or **Flutter** (or native Kotlin/Swift if you prefer two codebases).
- **State**: Same idea as web—auth state + server state library; tokens in secure storage (e.g. Keychain/Keystore).
- **Auth**: Same as web—Bearer token, refresh on 401; deep links for password reset / magic links if needed.
- **UI**: Theming system (e.g. theme provider, design tokens) so colours, fonts, and **copy (company name, service names)** come from config.

### 4.2 High-level structure

```
mobile/
├── app/ or src/
│   ├── auth/            # Login, signup
│   ├── customer/        # Catalog, booking, payments, profile
│   ├── provider/        # Provider flows
│   ├── navigation/      # Stack/tab navigators
│   ├── api/             # HTTP client, base URL, auth headers, refresh
│   └── config/          # Branding + copy (see §5)
├── components/
├── theme/               # Design tokens (colours, typography)
└── assets/              # Icons, splash; overridable per brand
```

### 4.3 Build & distribution

- **Config**: Organisation/brand config loaded at app start from **remote config** or **env/build-time config** (see §5).
- **Build**: Per environment (dev/staging/prod); optionally per organisation (e.g. different app id or flavour) if you need separate store listings.
- **Stores**: One or more app ids; same binary can show different name/icon if you use runtime config + asset overrides.

---

## 5. Configurable UI — Company Name & Service Names

Goal: **No hardcoded organisation name or service/category names** in the UI. All user-facing strings for branding and catalog labels are configurable so the same web and mobile apps can serve different organisations.

### 4.1 What is configurable

| Item | Description | Example |
|------|-------------|--------|
| **Company / app name** | Name shown in header, footer, splash, app title | "Acme Services", "UrbanClap" |
| **Tagline or short description** | Optional subtitle or meta description | "Book trusted pros at home" |
| **Service / category names** | Labels for catalog categories and service types | "Plumbing", "Electrical", "Cleaning" |
| **Legal / support** | Support email, terms URL, privacy URL (optional) | support@acme.com, /terms |

You can extend this (e.g. primary colour, logo URL) in the same way.

### 5.2 Where config lives (options — pick one or combine)

- **A. Backend config endpoint**  
  - e.g. `GET /config` or `GET /public/config` (no auth).  
  - Returns JSON: `{ "companyName": "...", "tagline": "...", "serviceNames": { "plumbing": "Plumbing", ... } }`.  
  - Web and mobile fetch this once at startup (or when switching org).  
  - Backend can serve different config per domain, header, or tenant id.

- **B. Build-time / env**  
  - Env vars (e.g. `VITE_APP_COMPANY_NAME`, `APP_SERVICE_NAMES`) or a `config.json` baked into the build.  
  - One build per organisation or environment; good for static hosting and app store flavours.

- **C. Remote config service**  
  - Firebase Remote Config, LaunchDarkly, or your own config service.  
  - App fetches config at launch; allows changing copy without releasing a new build.

Recommendation: **A** for multi-tenant SaaS (one backend, many orgs); **B** for one org per deployment; **C** if you want to change copy frequently without releases.

### 5.3 How the UI uses it

- **Single source of truth**: All screens read company name, tagline, and service labels from this config (no raw strings in components for these).
- **Defaults**: Define sensible defaults so the app works even if a key is missing.
- **Catalog alignment**: Backend already returns category/service identifiers (and maybe names). UI should **prefer display names from config** when present (e.g. map `categoryId` → config.serviceNames[categoryId] or backend name), so you can rename "Plumbing" to "Plumber" per organisation without API changes.

---

## 6. Cross-cutting

### 6.1 API contract

- Same as today: base URL = API Gateway; auth = Bearer token; endpoints as in [API.md](API.md).
- CORS: Gateway must allow the web origin(s); mobile uses same URL, no CORS.

### 6.2 Auth flow (same for web and mobile)

1. Login/signup → receive access + refresh tokens.
2. Store tokens securely; send access token on every request.
3. On 401: try refresh; on success retry request; on failure redirect to login.
4. Logout: call backend logout if needed; clear local tokens.

### 6.3 Roles

- **CUSTOMER**: Catalog, book, pay, reviews, profile.
- **PROVIDER**: Provider dashboard, availability, my bookings.
- **ADMIN**: Admin UI (optional) — only if backend exposes admin APIs.

Layout and navigation (tabs, menus) can differ per role; config does not need to define roles (backend already does).

---

## 7. Summary

| Aspect | Web | Mobile |
|--------|-----|--------|
| Codebase | Separate (or monorepo package) | Separate (or monorepo package) |
| Backend | API Gateway only | API Gateway only |
| Branding | Config-driven (company + service names) | Same config source |
| Config source | Backend endpoint / env / remote config | Same options |
| Deploy | Static or SSR host | App stores + OTA/config |

This blueprint keeps **company name and service names configurable** so you can reuse the same web and mobile apps for different organisations, while sharing one backend and one API contract.
