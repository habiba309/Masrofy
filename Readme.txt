# مصروفي — Masrofy 💰

> A smart personal budget management desktop application built with Java & JavaFX

![Java](https://img.shields.io/badge/Java-21-orange)
![JavaFX](https://img.shields.io/badge/JavaFX-21-blue)
![SQLite](https://img.shields.io/badge/SQLite-3.45-green)
![License](https://img.shields.io/badge/License-MIT-purple)

---

## 📌 About

Masrofy helps students and young adults manage their daily expenses by calculating a smart daily spending limit based on their total allowance and time period.

Built as a Software Engineering project (CS251) at **Cairo University — Faculty of Computers & AI**

---

## ✨ Features

| Feature | Description |
|---------|-------------|
| 📅 Budget Setup | Set total allowance + time period |
| 💸 Expense Logging | Quick 3-step expense entry |
| 📊 Analytics | Visual pie chart by category |
| 🔔 Smart Alerts | Notifications at 80% & 100% |
| 🔄 Daily Rollover | Auto carry-over of unspent budget |
| 📋 History | Full transaction log with edit/delete |
| 🔐 PIN Lock | Secure access with brute-force protection |
| 💾 Offline | Full SQLite local storage |

---

## 🛠️ Tech Stack

```
Language:   Java 21
UI:         JavaFX 21
Database:   SQLite (sqlite-jdbc 3.45)
Build:      Maven
Docs:       JavaDoc
```

---

## 🏗️ Architecture

```
┌─────────────────────────────────┐
│      Presentation Layer         │
│   (JavaFX UI — 7 Screens)       │
├─────────────────────────────────┤
│      Business Logic Layer       │
│   (BudgetService, Rollover,     │
│    Notifications, Auth)         │
├─────────────────────────────────┤
│        Data Layer               │
│   (SQLite via JDBC)             │
└─────────────────────────────────┘
```

---

## 📐 Design Patterns

- **Singleton** — DatabaseManager (one DB connection)
- **Repository** — CycleRepository, TransactionRepository
- **Observer** — Notification & Dashboard updates

---

## 📋 SOLID Principles

- **SRP** — Each class has one responsibility
- **ISP** — Dashboard & Analytics are separate UI classes
- **OCP** — Notification system is open for extension

---

## 📁 Project Structure

```
src/main/java/com/masrofy/
├── model/
│   ├── User.java
│   ├── BudgetCycle.java
│   ├── DailyBudget.java
│   ├── Transaction.java
│   ├── Category.java
│   └── Notification.java
├── repository/
│   ├── DatabaseManager.java
│   ├── CycleRepository.java
│   └── TransactionRepository.java
├── service/
│   └── BudgetService.java
├── ui/
│   ├── PinScreen.java
│   ├── BudgetSetupScreen.java
│   ├── DashboardScreen.java
│   ├── ExpenseEntryScreen.java
│   ├── TransactionHistoryScreen.java
│   ├── EditTransactionScreen.java
│   ├── AnalyticsScreen.java
│   └── SettingsScreen.java
└── Main.java
```

## 📚 Documentation

Full JavaDoc available in `/docs` folder.
