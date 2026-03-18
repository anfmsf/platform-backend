# OAuth 2.0 — Google & Facebook Sign-In (Consumer)

This document describes how **Google** and **Facebook** sign-in are integrated for **consumers (customers)** in the platform. Providers and admins continue to use email/password only.

---

## 1. Overview

| Aspect | Detail |
|--------|--------|
| **Who** | Consumer (customer) sign-in only |
| **Providers** | Google, Facebook |
| **Backend** | Auth service (Spring Security OAuth2 Client) |
| **Frontend** | Login / Signup pages: “Google” and “Facebook” buttons; `/oauth/callback` handles redirect |
| **Result** | User is created or linked with role `CUSTOMER`; our JWT (access + refresh) is issued and used like email/password login |

---

## 2. Flow (high level)

```
[User] → Click "Google" or "Facebook" on Login/Signup
    → [Browser] GET /auth/oauth2/authorization/google (or facebook)
    → [API Gateway] → [Auth Service]
    → [Browser] Redirect to Google/Facebook
    → [User] Signs in at Google/Facebook
    → [Browser] Redirect to http://localhost:8080/auth/login/oauth2/code/google?code=...&state=...
    → [API Gateway] → [Auth Service] exchanges code, gets email/name
    → [Auth Service] find or create user (CUSTOMER), issue JWT, redirect to frontend
    → [Browser] http://localhost:3000/oauth/callback#access_token=...&refresh_token=...
    → [Frontend] stores tokens, redirects to home
```

---

## 3. Backend (auth-service)

### 3.1 Dependencies

- `spring-boot-starter-oauth2-client` (already added in `auth-service/pom.xml`).

### 3.2 Configuration

- **Context path:** `server.servlet.context-path: /auth` so all auth endpoints live under `/auth`.
- **OAuth2** is configured in `auth-service/src/main/resources/application-oauth.yml` and is **only loaded when the `oauth` profile is active**. This allows auth-service to start from the IDE without Google/Facebook credentials (no OAuth buttons); enable OAuth by setting `spring.profiles.active=oauth` and the env vars below.
  - **Google:** `spring.security.oauth2.client.registration.google` (client-id, client-secret, scope, redirect-uri).
  - **Facebook:** same under `.registration.facebook` and `.provider.facebook` (authorization/token/user-info URIs).
  - **Frontend redirect:** `app.oauth.frontend-redirect-uri` — where to send the user after successful OAuth (with tokens in the URL fragment).

### 3.3 Environment variables

| Variable | Required | Description |
|----------|----------|-------------|
| `GOOGLE_CLIENT_ID` | For Google | Google OAuth 2.0 Client ID |
| `GOOGLE_CLIENT_SECRET` | For Google | Google OAuth 2.0 Client secret |
| `FACEBOOK_APP_ID` | For Facebook | Facebook App ID |
| `FACEBOOK_APP_SECRET` | For Facebook | Facebook App secret |
| `OAUTH_REDIRECT_URI` | No | Google callback. Default: `http://localhost:8080/auth/login/oauth2/code/google` |
| `OAUTH_REDIRECT_URI_FB` | No | Facebook callback. Default: `http://localhost:8080/auth/login/oauth2/code/facebook` |
| `OAUTH_FRONTEND_REDIRECT_URI` | No | Where to send user with tokens. Default: `http://localhost:3000/oauth/callback` |

When the **oauth** profile is active, at least one of `GOOGLE_CLIENT_ID` or `FACEBOOK_APP_ID` must be set (otherwise startup fails with "Client id must not be empty"). If one is set and the other is empty, that provider is effectively disabled.

### 3.4 Behaviour

- **OAuth2LoginSuccessHandler:** After successful Google/Facebook login, it:
  - Reads email from the OAuth2 user attributes.
  - Finds existing user by email or creates a new one with role `CUSTOMER` and a placeholder password.
  - Issues our JWT (access + refresh), stores the refresh token.
  - Redirects to `app.oauth.frontend-redirect-uri` with `#access_token=...&refresh_token=...&token_type=Bearer`.
- Users who signed up with Google/Facebook cannot log in with email/password; they get a clear error asking them to use Google/Facebook.

---

## 4. Frontend (platform-web)

### 4.1 UI

- **Login** and **Signup** pages each have “Google” and “Facebook” buttons.
- Buttons point to:
  - `${BASE}/auth/oauth2/authorization/google`
  - `${BASE}/auth/oauth2/authorization/facebook`  
  In dev (with Vite proxy), `BASE` is `/api`, so the request goes to the backend via the proxy.

### 4.2 Callback route

- **Path:** `/oauth/callback`.
- **Behaviour:**
  - Reads the URL **fragment** for `access_token`, `refresh_token`, or `error`.
  - On success: stores tokens and user in `sessionStorage`, updates auth context (`hydrateFromStorage`), redirects to `/`.
  - On error: shows the error and redirects to `/login`.

No frontend environment variables are required for OAuth; redirect URIs are controlled by the backend.

---

## 5. Google Cloud Console setup

1. Open [Google Cloud Console](https://console.cloud.google.com/) → **APIs & Services** → **Credentials**.
2. Create an **OAuth 2.0 Client ID** (application type: **Web application**).
3. Under **Authorized redirect URIs**, add:
   - Local: `http://localhost:8080/auth/login/oauth2/code/google`
   - Production: `https://<your-gateway-domain>/auth/login/oauth2/code/google`
4. Copy **Client ID** and **Client secret** into `GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET` for the auth-service (e.g. env or `application.yml`).

---

## 6. Facebook Developer setup

1. Open [Facebook for Developers](https://developers.facebook.com/) → your app → **Settings** → **Basic**.
2. Copy **App ID** and **App Secret** into `FACEBOOK_APP_ID` and `FACEBOOK_APP_SECRET`.
3. Under **Facebook Login** → **Settings**:
   - **Valid OAuth Redirect URIs:** add:
     - `http://localhost:8080/auth/login/oauth2/code/facebook`
     - `https://<your-gateway-domain>/auth/login/oauth2/code/facebook`
4. Ensure your app requests **email** and **public_profile** (or equivalent) so the backend receives the user’s email.

---

## 7. Production checklist

- [ ] Set **Authorized redirect URIs** in Google and Facebook to your real gateway URL (e.g. `https://api.yourdomain.com/auth/login/oauth2/code/google`).
- [ ] Set `OAUTH_REDIRECT_URI` and `OAUTH_REDIRECT_URI_FB` (if different from default) to that gateway URL.
- [ ] Set `OAUTH_FRONTEND_REDIRECT_URI` to your frontend URL (e.g. `https://app.yourdomain.com/oauth/callback`).
- [ ] Keep `GOOGLE_CLIENT_SECRET` and `FACEBOOK_APP_SECRET` in a secure store (e.g. secrets manager), not in code.

---

## 8. Related files

| Location | Purpose |
|----------|---------|
| `auth-service/pom.xml` | OAuth2 client dependency |
| `auth-service/src/main/resources/application.yml` | OAuth2 registration and `app.oauth.frontend-redirect-uri` |
| `auth-service/.../config/SecurityConfig.java` | `oauth2Login()` and success handler |
| `auth-service/.../config/OAuth2LoginSuccessHandler.java` | Create/find user, issue JWT, redirect to frontend |
| `platform-web/src/pages/auth/Login.tsx` | Google/Facebook buttons |
| `platform-web/src/pages/auth/Signup.tsx` | Google/Facebook buttons |
| `platform-web/src/pages/auth/OAuthCallback.tsx` | Callback route, token storage |

For a shorter setup-only reference, see [OAUTH_SETUP.md](OAUTH_SETUP.md).
