# OAuth (Google & Facebook) — Consumer sign-in

OAuth is used for **consumer (customer)** sign-in only. Provider and admin continue to use email/password.

## Backend (auth-service)

### Environment variables

| Variable | Description |
|----------|-------------|
| `GOOGLE_CLIENT_ID` | Google OAuth 2.0 Client ID |
| `GOOGLE_CLIENT_SECRET` | Google OAuth 2.0 Client secret |
| `FACEBOOK_APP_ID` | Facebook App ID |
| `FACEBOOK_APP_SECRET` | Facebook App secret |
| `OAUTH_REDIRECT_URI` | (Optional) Callback URL for Google. Default: `http://localhost:8080/auth/login/oauth2/code/google` |
| `OAUTH_REDIRECT_URI_FB` | (Optional) Callback URL for Facebook. Default: `http://localhost:8080/auth/login/oauth2/code/facebook` |
| `OAUTH_FRONTEND_REDIRECT_URI` | Where to send user after OAuth (with tokens in URL fragment). Default: `http://localhost:3000/oauth/callback` |

If `GOOGLE_CLIENT_ID` or `FACEBOOK_APP_ID` is empty, that provider is disabled (no error; link won’t work).

### Flow

1. User clicks “Google” or “Facebook” on login/signup.
2. Browser goes to API Gateway: `/auth/oauth2/authorization/google` (or `facebook`).
3. Gateway forwards to auth-service; user is sent to Google/Facebook.
4. Google/Facebook redirects back to: `http://localhost:8080/auth/login/oauth2/code/google` (or `facebook`).
5. Auth-service exchanges code for user info, finds or creates user with role **CUSTOMER**, issues JWT, redirects to frontend: `http://localhost:3000/oauth/callback#access_token=...&refresh_token=...`
6. Frontend stores tokens and redirects to home.

---

## Google Cloud Console

1. Go to [Google Cloud Console](https://console.cloud.google.com/) → APIs & Services → Credentials.
2. Create **OAuth 2.0 Client ID** (application type: **Web application**).
3. **Authorized redirect URIs:** add:
   - Local: `http://localhost:8080/auth/login/oauth2/code/google`
   - Production: `https://<your-gateway-domain>/auth/login/oauth2/code/google`
4. Copy **Client ID** and **Client secret** into `GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET`.

---

## Facebook Developer

1. Go to [Facebook for Developers](https://developers.facebook.com/) → Your App → Settings → Basic.
2. Copy **App ID** and **App Secret** into `FACEBOOK_APP_ID` and `FACEBOOK_APP_SECRET`.
3. **Facebook Login** → Settings:
   - **Valid OAuth Redirect URIs:** add:
     - `http://localhost:8080/auth/login/oauth2/code/facebook`
     - `https://<your-gateway-domain>/auth/login/oauth2/code/facebook`
4. Ensure **Email** and **public_profile** are in the permissions used by your app.

---

## Frontend

- Login and Signup pages show **Google** and **Facebook** buttons.
- They redirect to `${BASE}/auth/oauth2/authorization/google` (or `facebook`). In dev with proxy, `BASE` is `/api`.
- Route `/oauth/callback` reads `access_token` and `refresh_token` from the URL fragment, stores them, and redirects to home.

No frontend env vars are required for OAuth; the backend controls redirect URIs.

---

For a full reference (flow, backend/frontend details, production checklist), see [OAUTH.md](OAUTH.md).
