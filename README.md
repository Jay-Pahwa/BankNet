# 🏦 BankNet — Multi-Bank Loan Management & Aggregator Platform

<p align="center">
  <img src="docs/screenshots/ss7_login.png" alt="BankNet Login" width="100%"/>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white"/>
  <img src="https://img.shields.io/badge/Spring_Boot_3.4-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white"/>
  <img src="https://img.shields.io/badge/MySQL_9.2-4479A1?style=for-the-badge&logo=mysql&logoColor=white"/>
  <img src="https://img.shields.io/badge/JWT-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white"/>
  <img src="https://img.shields.io/badge/REST_API-02569B?style=for-the-badge&logo=fastapi&logoColor=white"/>
  <img src="https://img.shields.io/badge/HTML5%2FCSS3%2FJS-E34F26?style=for-the-badge&logo=html5&logoColor=white"/>
</p>

> A full-stack FinTech platform that brings small regional cooperative banks — which lack digital infrastructure — onto a unified loan management system, giving customers a single portal to compare interest rates, apply for loans, and track repayments across all registered banks.

---

## 📌 Problem Statement

Small regional cooperative banks in India often operate without any digital presence. Customers have no easy way to compare loan products, interest rates, or eligibility criteria across multiple banks. BankNet solves this by acting as a state-level aggregator — onboarding multiple banks under a single platform while preserving their individual operational independence.

---

## ✨ Key Features

### 🔐 Role-Based Architecture (3-Tier)
- **Super Administrator** — State-level governance: registers banks, monitors system-wide analytics, manages emergency loans
- **Bank Administrator** — Branch operations: approves/rejects loan applications, manages customers, views bank-scoped data
- **Customer** — Full loan lifecycle: apply, track, repay, compare banks, access emergency loans

All roles enforced via **JWT-based authentication** with **RBI KYC-compliant** onboarding flows.

### 📊 Dynamic Trust Score Engine
- Continuous creditworthiness scoring on a **0–100 scale**
- Score influenced by loan approvals, rejections, repayment behaviour, and overdue penalties
- Directly gates loan eligibility: up to **₹10 lakh** for Premium customers (score ≥ 80)
- Customers blocked from applying if score falls below threshold

### ⚡ Emergency Micro-Loan Module
- Instant algorithmic disbursement for customers with trust score **≥ 60**
- Loan range: **₹1K – ₹25K** at **2% flat rate**, 30-day repayment
- 2-hour urgent routing for borderline applicants
- Aadhaar-based verification with employment type validation

### 🏦 Multi-Bank Aggregation
- **5 registered banks** across Maharashtra (Pune, Nashik, Nagpur, Mumbai)
- Public portal to **compare loan rates** across all banks side-by-side
- Bank-wise rate cards with Home, Education, and Personal loan types

### 📅 Loan & Repayment Management
- **12-month amortisation timeline** per loan with month-wise EMI breakdown
- EMI Calculator with real-time principal/interest split and year-wise schedule
- Repayment tracking with Paid / Pending status per instalment

### 🤖 AI-Assisted Risk Analyser
- Bank admin dashboard includes AI risk analysis for loan applications
- Helps admins make data-informed approve/reject decisions

---

## 🖥️ Screenshots

### Login & Public Portal
<img src="docs/screenshots/ss7_login.png" alt="Login Page" width="100%"/>

### Compare Loan Rates Across All Banks
<img src="docs/screenshots/ss8_compare_banks.png" alt="Compare Banks" width="100%"/>

### Super Admin Dashboard
<img src="docs/screenshots/ss6_super_admin.png" alt="Super Admin Dashboard" width="100%"/>

### Loan Interest Rates
<img src="docs/screenshots/ss5_interest_rates.png" alt="Interest Rates" width="100%"/>

### EMI Calculator
<img src="docs/screenshots/ss2_emi_calculator.png" alt="EMI Calculator" width="100%"/>

### Trust Score & Loan Actions
<img src="docs/screenshots/ss3_trust_score.png" alt="Trust Score" width="48%"/> <img src="docs/screenshots/ss4_emergency_loan.png" alt="Emergency Loan" width="48%"/>

### 12-Month Repayment Timeline
<img src="docs/screenshots/ss1_repayment_timeline.png" alt="Repayment Timeline" width="60%"/>

---

## 🏗️ System Architecture

```
┌─────────────────────────────────────────────────────┐
│                    Frontend (Vanilla JS)              │
│     login.html / dashboard.html / admin panels       │
└────────────────────┬────────────────────────────────┘
                     │ REST API (HTTP/JSON)
┌────────────────────▼────────────────────────────────┐
│              Spring Boot 3.4 Backend                  │
│                                                       │
│  ┌──────────┐ ┌──────────┐ ┌──────────────────────┐  │
│  │   Auth   │ │   Loan   │ │   Trust Score Engine  │  │
│  │Controller│ │Controller│ │   (Dynamic Scoring)   │  │
│  └──────────┘ └──────────┘ └──────────────────────┘  │
│  ┌──────────┐ ┌──────────┐ ┌──────────────────────┐  │
│  │  Bank    │ │Emergency │ │   AI Risk Analyser    │  │
│  │Controller│ │  Loan    │ │                       │  │
│  └──────────┘ └──────────┘ └──────────────────────┘  │
│                                                       │
│              Spring Data JPA / Hibernate              │
└────────────────────┬────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────┐
│              MySQL 9.2 Database                       │
│           13 normalised tables                        │
└─────────────────────────────────────────────────────┘
```

---

## 🗄️ Database Schema (13 Tables)

| Table | Description |
|-------|-------------|
| `users` | Customer and admin accounts with roles |
| `banks` | Registered bank profiles |
| `loan_applications` | Full application lifecycle |
| `loan_products` | Bank-specific loan types and rates |
| `trust_scores` | Dynamic score history per customer |
| `emergency_loans` | Emergency disbursement records |
| `repayment_schedule` | Month-wise EMI breakdown |
| `payments` | Payment transactions |
| `kyc_details` | Aadhaar/KYC verification data |
| `bank_admins` | Admin-to-bank mapping |
| `notifications` | System alerts and updates |
| `audit_logs` | Action tracking for compliance |
| `rate_cards` | Bank-wise interest rate configuration |

---

## 🔌 API Endpoints (20 Endpoints across 6 Controllers)

| Controller | Endpoints | Description |
|------------|-----------|-------------|
| `AuthController` | 3 | Login, register, JWT refresh |
| `LoanController` | 5 | Apply, approve, reject, list, details |
| `BankController` | 4 | Register bank, list banks, rate cards, analytics |
| `TrustScoreController` | 2 | Get score, recalculate |
| `EmergencyLoanController` | 3 | Apply, approve, repay |
| `AdminController` | 3 | System stats, user management, audit logs |

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java, Spring Boot 3.4 |
| Auth | JWT (JSON Web Tokens) |
| Database | MySQL 9.2, Spring Data JPA, Hibernate |
| Frontend | HTML5, CSS3, Vanilla JavaScript |
| Build | Maven |
| IDE | IntelliJ IDEA |

---

## 🚀 Getting Started

### Prerequisites
- Java 17+
- MySQL 9.2
- Maven 3.8+

### Setup

```bash
# 1. Clone the repository
git clone https://github.com/Jay-Pahwa/BankNet.git
cd BankNet

# 2. Create the database
mysql -u root -p
CREATE DATABASE banknet_db;

# 3. Configure application.properties
# Edit src/main/resources/application.properties:
spring.datasource.url=jdbc:mysql://localhost:3306/banknet_db
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD

# 4. Run the application
mvn spring-boot:run

# 5. Access at
http://localhost:8083/login.html
```

### Default Credentials (Demo)
| Role | Email | Password |
|------|-------|----------|
| Super Admin | admin1@bank.com | (set in seed data) |
| Bank Admin | bankadmin@loanapp.com | (set in seed data) |
| Customer | customer@example.com | (set in seed data) |

---

## 📁 Project Structure

```
BankNet/
├── src/
│   ├── main/
│   │   ├── java/com/banknet/
│   │   │   ├── controller/        # 6 REST controllers
│   │   │   ├── service/           # Business logic
│   │   │   ├── repository/        # Spring Data JPA repos
│   │   │   ├── model/             # 13 entity classes
│   │   │   ├── dto/               # Request/Response DTOs
│   │   │   ├── config/            # JWT, Security config
│   │   │   └── BankNetApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── data.sql           # Seed data
│   └── test/
├── frontend/                      # HTML/CSS/JS files
│   ├── login.html
│   ├── dashboard.html
│   ├── admin/
│   └── public/                    # Compare banks, EMI calc
└── pom.xml
```

---

## 👨‍💻 Author

**Jay Pahwa**
B.Tech CSE @ MIT World Peace University, Pune

[![LinkedIn](https://img.shields.io/badge/LinkedIn-0077B5?style=flat-square&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/jay-pahwa-8385442a3)
[![GitHub](https://img.shields.io/badge/GitHub-100000?style=flat-square&logo=github&logoColor=white)](https://github.com/Jay-Pahwa)
[![Gmail](https://img.shields.io/badge/Gmail-D14836?style=flat-square&logo=gmail&logoColor=white)](mailto:jayalpathakkar@gmail.com)

---

## 📄 License

This project is for academic and portfolio purposes.