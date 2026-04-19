# 🏨 Hostel & Bus Management System

### 🚀 Spring Boot MVC Backend | Team J3 | PES University

**UE23CS352B – Object Oriented Analysis & Design (OOAD) Mini Project | AY 2025–26**

---

## 🌟 Overview

A **scalable, full-stack Hostel & Bus Management System** designed using **OOAD principles** and implemented with **Spring Boot (Backend)**.

This project demonstrates how **UML models (Use Case, Class, Activity, State Diagrams)** can be transformed into a **modular, production-ready application** following **SOLID principles**, **GRASP patterns**, and industry-standard architecture.

---

## 👥 Team Members

| USN           | Name            |
| ------------- | --------------- |
| PES1UG23CS574 | Siansha Bhushan |
| PES1UG23CS583 | Sneha Pandit    |
| PES1UG23CS592 | Sreejata Maity  |
| PES1UG23CS594 | Sri Sucheta.P   |

---

## ⚡ Quick Start

### ✅ Prerequisites

* Java 17+
* Maven 3.8+

### ▶️ Run (H2 – No Setup Required)

```bash
cd hostel-management-system
mvn spring-boot:run
```

* 🌐 Server: http://localhost:8080
* 🗄 H2 Console: http://localhost:8080/h2-console

---

### 🛢 Run with MySQL (Production Mode)

1. Create DB:

```sql
CREATE DATABASE hmsdb;
```

2. Update `application.properties`
3. Set credentials
4. Change:

```
ddl-auto=create-drop → update
```

5. Run:

```bash
mvn spring-boot:run
```

---

## 🏗 Project Structure

📦 **~101 Java files | ~5000 lines | Fully modular architecture**

```
src/main/java/com/hms/
│
├── entity/        → Domain models (User hierarchy + core entities)
├── repository/    → Spring Data JPA interfaces
├── service/       → Business logic (interfaces + implementations)
├── controller/    → GRASP Controllers (role-based)
├── dto/           → Request/Response models
├── config/        → Security + JWT + App configs
├── security/      → Authentication & authorization
├── exception/     → Global error handling
│
├── observer/      → 🔔 Observer Pattern (notifications)
├── factory/       → 💳 Factory Pattern (payment system)
├── adapter/       → 🔌 Adapter Pattern (external integrations)
```

---

## 🧠 Core Architecture

* 🏛 **MVC Architecture (Spring Boot)**
* 🔗 **RESTful APIs**
* 🔐 **JWT Authentication & RBAC**
* 🧩 **Layered Design (Controller → Service → Repository)**

---

## 🧩 Design Patterns Used

| Pattern        | Type       | Purpose                             |
| -------------- | ---------- | ----------------------------------- |
| Singleton      | Creational | Central configuration (`AppConfig`) |
| Factory Method | Creational | Dynamic payment processor creation  |
| Adapter        | Structural | Integrate Razorpay API              |
| Observer       | Behavioral | Real-time notifications             |

---

## 🎯 UML Compliance & Fixes

(As per project requirements) 

| Requirement            | Implementation                        |
| ---------------------- | ------------------------------------- |
| Room Allocation        | `allocateRoomAndBed()` logic          |
| Bed Allocation         | Dedicated `Bed` entity                |
| Bus Pass Feature       | Full module (entity + service + APIs) |
| Remove Offline Tasks   | Fully API-driven workflows            |
| Warden Authentication  | `Warden extends User` + JWT           |
| Reduce Warden Overload | Delegation to services                |
| GRASP Controllers      | Separate controllers per role         |
| OCP for Payments       | Factory Pattern                       |

---

## 🔐 Role-Based Access Control

| Endpoint              | Access               |
| --------------------- | -------------------- |
| `/api/auth/**`        | Public               |
| `/api/student/**`     | Student, Admin       |
| `/api/warden/**`      | Warden, Admin        |
| `/api/maintenance/**` | Staff, Warden, Admin |
| `/api/admin/**`       | Admin Only           |

---

## 🔄 Key Workflows

### 🛠 Complaint Management Flow

* Student submits complaint
* System validates request
* ✔ Valid → Assign maintenance task
* ❌ Invalid → Reject & notify
* 🔁 Parallel:

  * Notify staff
  * Update status
* ✅ Completion → Notify student

---

### 🏠 Hostel Allocation Flow

* Apply → Review → Approve
* Allocate Room + Bed
* Notify student

---

### 💳 Payment Flow

* Select method (Card / UPI / Net Banking)
* Factory selects processor
* Process → Verify → Confirm

---

## 🧪 Demo API Flow

```bash
# Login
POST /api/auth/login

# Apply hostel
POST /api/student/applications

# Warden approves
PUT /api/warden/applications/{id}/review

# View notifications
GET /api/student/notifications
```

---

## 🛠 Technology Stack

* ☕ Java 17
* 🚀 Spring Boot 3.2
* 🔐 Spring Security + JWT
* 🗄 Hibernate / JPA
* 🧾 H2 (Dev) / MySQL (Prod)
* ⚡ Lombok
* 📦 Maven

---

## 🎯 Learning Outcomes

* Applied **OOAD concepts to real system**
* Implemented **SOLID + GRASP**
* Designed **scalable architecture**
* Built **production-level backend**
* Integrated **design patterns in real use cases**

---

## 🚀 Future Enhancements

* 🌐 Full React Frontend (UI Dashboard)
* 📊 Analytics Dashboard
* 📱 Mobile App Integration
* ☁️ Deployment (AWS / Docker)

---

## 📌 Keywords

`OOAD` `UML` `Spring Boot` `Design Patterns` `SOLID` `GRASP` `JWT` `Full Stack`

---

## ⭐ If you found this useful

Give it a ⭐ on GitHub!
