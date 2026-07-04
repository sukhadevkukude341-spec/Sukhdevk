# 🚀 "आमडी आमचे गाव" - Production-Grade Firebase Integrated Backend System

This directory holds the complete, fully functional Python Django server configuration and logic designed for **"आमडी आमचे गाव" (Amdi Amche Gaon)**. 

The server provides dynamic Firebase integration, a strict Two-Step Admin Activation Guard, an Excel parsing engine, and dynamic Row-Level Security ("ज्याची त्यालाच प्रोफाईल") to protect privacy.

---

## 📌 1. Dual-Storage Architecture Mapping

The system utilizes a dual-storage pipeline to maximize uptime and enable complete offline access:

```
[Admin/Superadmin] 
       │
       ▼ (Excel Sheets / Media Files Upload)
 ┌───────────┐
 │ Python/   ├──────────► [Online Cloud: Firebase Storage] (Master Files)
 │ Django    ├──────────► [Online DB: Postgres/Cloud SQL] (Structured Rows)
 └─────┬─────┘
       │ (Secure JSON Streams & URLs)
       ▼
 ┌───────────┐
 │ Android   ├──────────► [Local SQLite/Room DB] (Offline Cached Rows)
 │ Client    ├──────────► [Internal Public Storage/Downloads/AmdiAmcheGaon/] (Downloaded PDFs/Media)
 └───────────┘
```

1. **Online Cloud Storage:**
   - **Database (PostgreSQL / Cloud DB):** Stores dynamic structural records, news feeds, incident logs, user records, and chat messages.
   - **Media Assets (Firebase Storage):** Handles uploaded PDFs, bills, photos, videos, and live chat media streams. Secured via sign-bound, public-exposed URLs.

2. **Android Local Device Memory:**
   - **Offline Database Sync (Room / SQLite):** Automatically caches news, text logs, and personal bill rows.
   - **Offline Download Cache:** File streams requested by the user are stored directly in public internal storage: `Internal Storage/Downloads/AmdiAmcheGaon/`. This allows villagers to access important official documentation without requiring a network connection.

---

## 📌 2. Core Functional Modules

### A. Authentication & Admin Activation Guard
* **Pre-Defined Superadmin:** The mobile number **`9834311507`** is initialized automatically as the Superadmin with permanent global system override capabilities.
* **Strict Admin Approval:** New Admin registrations default to `is_approved = False`. They are restricted from logging in and will receive a localized Marathi error message: *"तुमचे ॲडमिन अकाउंट अद्याप सुपर ॲडमिन कडून मंजूर केलेले नाही. कृपया वाट पहा."*
* **Instant Villager Login:** Villager accounts bypass approval checks and can log in instantly.

### B. Google Sheet & CSV Parsing Engine
* Admins can upload a local `.csv` file or paste a Google Sheet link.
* The link is parsed dynamically into a CSV export URL.
* The engine uses Python `pandas` to map columns automatically (e.g., matching standard Marathi titles like "संपर्क", "नाव", "रक्कम", "मुदत" and English columns).
* Successfully processed records trigger an instant FCM broadcast to inform all villagers.

### C. Personalized Row-Level Security ("ज्याची त्यालाच प्रोफाईल")
* When a Villager queries the database (`/api/data/view/`), the endpoint forcefully filters rows using their verified registration mobile number. **No villager can view another resident's bills, taxes, or records.**
* Admins and the Superadmin bypass this filter, enabling complete management of the master list on their dashboards.

### D. Real-Time Chat Engine
* Bi-directional communication is facilitated using Django Channels and WebSockets.
* Multi-media shared in chats is processed through Firebase Storage and streamed back as direct links.
* **Moderator Purge:** Admins and Superadmins have real-time controls to delete any message node instantly across all connected screens.

---

## ⚙️ Setup & Installation Guide

### 1. Prerequisites
Ensure you have Python 3.10+ installed and install the required libraries:
```bash
pip install django djangorestframework channels channels-redis pandas openpyxl requests firebase-admin
```

### 2. Configure Environment Variables
Create a secure `.env` file in your root environment:
```env
# Server Configurations
DEBUG=False
SECRET_KEY=your-django-production-secret-key

# Database Settings
DATABASE_URL=postgresql://db_user:db_password@your-cloud-db-host:5432/amdigaon

# Firebase Credentials Configuration
FIREBASE_SERVICE_ACCOUNT_KEY_PATH=/etc/secrets/firebase-key.json
FIREBASE_STORAGE_BUCKET_NAME=amdigaon-app.appspot.com
```

### 3. Apply Migrations & Launch Server
```bash
python manage.py makemigrations
python manage.py migrate
python manage.py runserver 0.0.0.0:8000
```
*(For production ASGI WebSocket support, deploy using `daphne` or `gunicorn` paired with the `uvicorn` worker class).*
