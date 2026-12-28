# 🏦 digibank-api

Spring Boot REST API for a session-authenticated digital banking platform (`com.anwar.digibankapi`), designed around layered controllers, validated DTO records, JDBC/RowMapper-friendly domain models, and role-based Spring Security.
It provides the backend backbone for onboarding users, managing branches and client accounts, recording deposits, and executing PIN-verified money transfers with session-backed role isolation.
### 🌟 Key Features

* **Login/SignUp:** Supports staff signup, a multi-step client registration flow with OTP verification, session login, and Spring Security logout.
* **Staff Operations:** staffs can handle branch creation/listing, account lifecycles (account opening, lookup/filtering & account deletion) and deposits.
* **Client Operations:** Clients can check balances, transfer funds, and view ordered statements.

---

## 🏗️ Backend Architecture

- **Controllers (`com.anwar.digibankapi.controller`)**
    - `AuthController` (`/api/auth`): Handles client and employee's registration/verification flows (OTP/signup) and login.
    - `EmployeeController` (`/api/employee`): Branch creation and listing, client account opening, lookup by account number or account type, deposits, and account deletion.
    - `ClientController` (`/api/client`): Balance checks, PIN-verified transfers, and mini-statement retrieval using `Principal`.
- **Service Layer (`com.anwar.digibankapi.service`)**
    - `AuthService`: Authentication, OTP/account verification, and Sign up logic.
    - `BranchService` and `EmployeeAccountService`: Staff-side branch registry and account lifecycle operations.
    - `ClientService`: Client-side balance, transfer, and statement logic.
- **Models & RowMapper Records (`com.anwar.digibankapi.model`)**
    - `Branch(city, region, branchCode)`
    - `ClientAccount(accountNumber, clientName, clientPhoneNumber, clientAddress, accountType, balanceAmount, createdBy, createdAt)`
    - `TransactionInfo(id, transactionDetails, timestamp)` (where `id` supports ordering most recent transactions first)
- **DTOs (`com.anwar.digibankapi.dto`)**
    - Branch: `BranchRequest`, `BranchResponse`
    - Accounts & Deposits: `OpenAccountRequest`, `DepositRequest`, `DepositResponse`
    - Client: `BalanceResponse`, `TransferRequest`, `TransferResponse`, `MiniStatementResponse`
    - Sign up: `EmployeeSignupRequest`,`ClientSignupRequest`,`ClientAccountVerifyRequest`,`ClientAccountVerifyResponse`,`ClientOtpVerifyRequest`,`ClientOtpVerifyResponse`
    - Sign in: `LoginRequest`,`AuthResponse`
- **Utility (`com.anwar.digibankapi.util`)**
    - `AccountNumberGenerator`: Handles unique account number generation logic for client account opening.

---

## 🔐 Security & Session Management

- **Session Authentication:** Configured in `SecurityConfig` using HTTP sessions and `JSESSIONID` cookies.
- **Logout Handling:** Spring Security intercepts `/api/auth/logout` via `.logoutUrl("/api/auth/logout")`, invalidates the `HttpSession`, deletes `JSESSIONID`, and returns a JSON success response via `logoutSuccessHandler` (no separate logout endpoint in `AuthController`).
- **Role Authorization (`authorizeHttpRequests`)**
    - Public auth routes (`/api/auth/**`) and static resources are permitted ahead of protected APIs.
    - `/api/employee/**` requires `ROLE_STAFF`.
    - `/api/client/**` requires `ROLE_USER`.
    - All remaining requests require authentication.

---

## 📡 API Reference

### Auth Endpoints (`/api/auth`)

| Method | Path | Purpose | Request | Response |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/employee/signup` | Register a staff/employee account | `@Valid EmployeeSignupRequest` | `201 Created` — `AuthResponse` |
| `POST` | `/client/verify-account` | Step 1: verify client account before OTP | `@Valid ClientAccountVerifyRequest` | `200 OK` — `ClientAccountVerifyResponse` |
| `POST` | `/client/verify-otp` | Step 2: verify registration OTP | `@Valid ClientOtpVerifyRequest` | `200 OK` — `ClientOtpVerifyResponse` |
| `POST` | `/client/signup` | Step 3: complete client registration | `@Valid ClientSignupRequest` | `201 Created` — `AuthResponse` |
| `POST` | `/login` | Authenticate and establish session | `@Valid LoginRequest`, `HttpServletRequest`, `HttpServletResponse` | `200 OK` — `AuthResponse` |


### Employee Endpoints (`/api/employee`)

| Method | Path | Purpose | Request / Params | Response |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/branches` | Add a branch | `@Valid BranchRequest` | `201 Created` — `BranchResponse` |
| `GET` | `/branches` | List all branches | — | `200 OK` — `List<Branch>` |
| `POST` | `/accounts` | Open a client account | `@Valid OpenAccountRequest`, `Principal` | `201 Created` — `ClientAccount` |
| `GET` | `/accounts/{accountNumber}` | Fetch account by number | Path `accountNumber` | `200 OK` — `ClientAccount` |
| `GET` | `/accounts` | Filter accounts by type | Query `type` (`savings`, `current`, `business`) | `200 OK` — `List<ClientAccount>` |
| `POST` | `/accounts/deposit` | Deposit funds | `@Valid DepositRequest` | `200 OK` — `DepositResponse` |
| `DELETE` | `/accounts/{accountNumber}` | Delete an account | Path `accountNumber` | `200 OK` — `Map<String, String>` |

### Client Endpoints (`/api/client`)

| Method | Path | Purpose | Request | Response |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/balance` | Check current balance | `Principal` | `200 OK` — `BalanceResponse` |
| `POST` | `/transfer` | Transfer funds with 6-digit PIN | `@Valid TransferRequest`, `Principal` | `200 OK` — `TransferResponse` |
| `GET` | `/statement` | Retrieve mini statement | `Principal` | `200 OK` — `MiniStatementResponse` |

---

## ✅ Validation Highlights

- `BranchRequest`: Requires `city` and `region`; enforces 4-digit numeric `branchCode` (`^[0-9]{4}$`).
- `OpenAccountRequest`: Enforces 10-digit `phoneNumber`, case-insensitive `accountType` (`savings|current|business`), and non-negative `initialDeposit`.
- `DepositRequest`: Requires positive `amount` (`>= 0.01`).
- `TransferRequest`: Requires positive `amount` (`>= 0.01`) and an exact 6-digit `pin` (`^[0-9]{6}$`).
- `EmployeeSignupRequest`: Enforces 10-digit `phoneNumber`, 8/above 8-characters `password` (`>=8`).
- `ClientSignupRequest`: Enforces 8/above 8-characters `password` (`>=8`) and an exact 6-digit `pin` (`^[0-9]{6}$`).

---

## 🧑‍💻 User Interface(UI) Layer

Lightweight HTML/CSS/JS pages under `src/main/resources/static/` consume the `/api/**` endpoints with session cookies (`credentials: "include"`), `index.html`, `login.html`, `signup.html`, `staff-onboarding.html`, `staff-dashboard.html`, and `client-dashboard.html`.

---

## 🚀 Environment Setup & Run Instructions

1. **Prerequisites:** JDK (17), Maven, and an active **MySQL** database server/service.
2. **Configuration:** Configure database URL, username, password and manager key, OTP properties (if used by `AuthService`) via environment variables or `application.properties`.
3. **Run the application:** Click the Play/Run icon in the IDE to run the `DigibankApiApplication`.
4. **Verify:** Hit `/api/auth/**` for signup/login, then call `/api/employee/**` or `/api/client/**` with an authenticated session in Postman/Browser.
