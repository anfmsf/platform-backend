# Postman collections — platform-backend

Import these into [Postman](https://www.postman.com/) or any client that supports **Collection v2.1** (some tools also accept the same JSON).

## Files

| File | Purpose |
|------|---------|
| `Platform Backend API.postman_collection.json` | Full reference: all public and authenticated routes, grouped by service. |
| `Scenario-E2E-Marketplace.postman_collection.json` | **End-to-end:** catalog → customer + provider signup → provider profile → admin activates provider → customer address → booking → payment → review. Run with **Collection Runner** top to bottom. |
| `Scenario-Customer-Quick-Path.postman_collection.json` | Shorter flow: catalog → customer signup/login → profile → address → booking. |
| `Scenario-Admin-Moderation.postman_collection.json` | Admin signup/login → list users/providers/bookings → activate provider → optional disable user. |
| `Local.postman_environment.json` | `base_url` and example emails/password (optional import). |

## Base URL

Default: `http://localhost:8080` (API Gateway). Override in environment or collection variables.

## Example credentials (development only)

| Role | Email (variable) | Password (variable) |
|------|------------------|---------------------|
| Customer | `customer_email` | `example_password` |
| Provider | `provider_email` | `example_password` |
| Admin | `admin_email` | `example_password` |

Defaults: `customer@example.com`, `provider@example.com`, `admin@example.com`, `SecurePass123!`.

If signup returns **409** / user exists, change emails in the environment or delete test users in the database.

## Auth / headers

- Send **`Authorization: Bearer <token>`** on protected routes. The gateway validates the JWT and forwards **`X-Auth-Id`** from the token subject.
- The collection still sets **`X-Auth-Id`** explicitly where shown; it should match the JWT user id.
- **Customer** requests use `customer_access_token` + `customer_user_id` (after **Login (Customer)**).
- **Provider** “me” routes use `provider_access_token` + `provider_user_id` (after **Login (Provider)**).
- **Admin** routes use `admin_access_token` (after **Login (Admin)**).

## Variables filled automatically

Tests and pre-request scripts set: `category_id`, `service_id`, `address_id`, `booking_id`, `provider_id`, `provider_profile_id`, `payment_id`, `review_id`, `scheduled_at`, `payment_amount` (when returned by API).

## E2E limitations

- **Create review** needs a **`providerId`** on the booking (or set `provider_id` manually). If bookings are created without a provider in your build, complete that workflow in the app or DB before calling **Create review**.
- **Provider Admin - Set provider status** uses **`provider_profile_id`** from **Provider Admin - List all providers** (provider row id, not always the same as the auth `user` id).

## Import

1. Postman → **Import** → choose the `.json` file(s).
2. Optional: **Import** → `Local.postman_environment.json` → select environment **Local** in the dropdown.
3. For a scenario: **Collections** → open the scenario → **Run** (Collection Runner) → run all in order.
