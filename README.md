# InsuranceApp
# 🏢 Insurance Management App

A full-stack web application for managing building insurance policies, designed with role-based access for **Administrators** and **Brokers**.

The system allows managing clients, buildings, policies, and dynamic configuration of fees, currencies, and risk factors.

---

## 📸 Screenshots

### Admin Dashboard
![Admin Dashboard](./screenshots/admin-dashboard.png)

### Metadata Management
![Metadata](./screenshots/metadata.png)

### Broker Management
![Brokers](./screenshots/brokers.png)

---

## 🚀 Features

### 🔐 Authentication
- JWT-based authentication
- Role-based access control (ADMIN / BROKER)
- Protected routes (frontend + backend)

---

### 👨‍💼 Administrator Features
- Manage brokers (create, update, activate/deactivate)
- Manage currencies
- Manage fees & commissions
- Manage risk factors
- View system dashboard with statistics
- Generate reports (Excel export)

---

### 👤 Broker Features
- Manage clients
- Manage insured buildings
- Create and manage insurance policies
- View personal dashboard

---

### 📊 Reporting
- Export reports in Excel (XLSX)
- Filter by:
  - Date range
  - Policy status
  - Building type
  - Currency
- Reports:
  - By country
  - By county
  - By city
  - By broker

---

## 🛠️ Tech Stack

### Backend
- Java 21
- Spring Boot
- Spring Security (JWT)
- Hibernate / JPA
- PostgreSQL

### Frontend
- React
- Tailwind CSS
- React Router

### Tools
- Postman
- Maven
- Node.js

---

## ⚙️ Setup Instructions

### 1. Clone repository

```bash
git clone https://github.com/your-username/insurance-app.git
cd insurance-app
