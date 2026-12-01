# 🌾 Farma Friend

An agricultural e-commerce platform that connects farmers directly with buyers. It is built to solve real farmer problems, not just to be another shopping clone: farmers can **pre-book crops before harvest with a locked price**, see a **fair price indicator based on mandi rates**, and manage listings, stock and orders from one dashboard.

> Full-stack project: Java Spring Boot backend + React frontend, run with Docker Compose.

---

## ✨ Key Features

### For Farmers
- Add, update and soft-delete product listings with image upload
- Stock management with **optimistic locking** (`@Version`) to stay safe under parallel requests
- **Fair price indicator** that compares the listing price with the mandi price
- **Harvest pre-booking**: buyers book before harvest, the price is locked, and bookings convert to orders on the harvest date
- Harvest-failed flow: cancels booked pre-bookings with a reason and hides the product
- Dashboard: earnings, expected money, orders by status, top products, pre-booking demand, low stock
- Shelf life: expired listings are hidden automatically by a nightly scheduler

### For Buyers
- Marketplace with search, category filter, price filter, sorting and pagination
- Cart, saved delivery addresses (max 5), checkout and mock payment
- Order tracking with status history, and cancel with automatic stock restore
- One checkout is split into **one order per farmer**, with all-or-nothing stock reduction
- Notifications for order events

### Platform
- JWT authentication with BCrypt password hashing and role-based access (`FARMER`, `BUYER`, `ADMIN`)
- Ownership checks on every resource (protection against IDOR)
- Login rate limiting (HTTP 429 with `Retry-After`)
- Older tokens are rejected after a password change
- One consistent JSON error shape for all errors (including 401/403), and a generic 500 with an error id
- Event-driven notifications with **Kafka** (events published after commit, idempotent consumer)
- Image upload hardening: JPEG/PNG only, content check, EXIF stripping, resize, 2 MB limit

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java, Spring Boot 4.x, Spring Security 7, Spring Data JPA / Hibernate |
| Database | MySQL |
| Messaging | Apache Kafka |
| Auth | JWT (jjwt), BCrypt |
| Frontend | React, Vite, Tailwind CSS v4, React Router, axios, TanStack Query, lucide-react |
| DevOps | Docker, Docker Compose |
| Testing | JUnit (concurrency and JWT tests), Postman |

---

## 🏗️ Architecture

```
React (Vite)  ──►  Spring Boot REST API  ──►  MySQL
                          │
                          └──►  Kafka  ──►  Notification consumer
```

The backend follows a layered structure: `controller → service → repository → entity`, with DTOs between the controller and service layers.

---

## 🚀 Getting Started

### Prerequisites
- Docker and Docker Compose

### Run with Docker Compose

```bash
git clone <YOUR_REPO_URL>
cd <YOUR_REPO_FOLDER>
docker compose up --build
```

This starts the backend, MySQL, Kafka and the frontend.

- Frontend: `http://localhost:<FRONTEND_PORT>`
- Backend API: `http://localhost:8082`

### Configuration

Set these values as environment variables (do not commit real secrets):

| Variable | Description |
|---|---|
| `<DB_PASSWORD_VAR>` | MySQL password |
| `<JWT_SECRET_VAR>` | Secret used to sign JWT tokens |

---

## 📡 API Overview

The backend exposes 23+ REST endpoints across these modules:

- **Users**: register, login, profile, password change, saved addresses
- **Products**: create, update, soft delete, search, filter, pagination, image upload
- **Inventory**: add and reduce stock
- **Mandi price**: price insight and fair price indicator
- **Cart**: add, update, remove, clear
- **Orders**: place, status transitions, history, cancel
- **Pre-bookings**: book, cancel, convert to order, farmer demand summary
- **Payments**: mock payment and refund
- **Dashboard**: farmer analytics
- **Notifications**: list and read

---

## 📸 Screenshots

<!-- Add 3-4 screenshots here, for example: marketplace, product detail, farmer dashboard, order tracking -->

| Marketplace | Farmer Dashboard |
|---|---|
| ![Marketplace](docs/marketplace.png) | ![Dashboard](docs/dashboard.png) |

---

## 🧪 Testing

- API flows tested with Postman (happy paths, validation errors, ownership and role checks)
- `InventoryConcurrencyTest`: parallel requests against optimistic locking
- `JwtServiceTest`: token generation and payload checks

---

## 🗺️ Roadmap

- [ ] AI listing assistant (Spring AI)
- [ ] Swagger / OpenAPI documentation
- [ ] CI pipeline with GitHub Actions
- [ ] Deployment on AWS

---

## 👤 Author

**Tanmay Giradkar**
B.Tech Computer Science, KITS Ramtek

- GitHub: `<https://github.com/tanmaygiradkar9-cyber>`
- LinkedIn: `<https://linkedin.com/in/tanmay-giradkar-aa06bb353>`
