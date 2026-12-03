<div align="center">

# 🏠 KostMate

**A digital boarding-house management app for owners and residents.**
Rooms, monthly bills, payment proof, maintenance reports, announcements, and notifications, all in one Android app.

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Java-ED8B00?logo=openjdk&logoColor=white)
![Backend](https://img.shields.io/badge/Backend-Firebase-FFCA28?logo=firebase&logoColor=black)
![Course](https://img.shields.io/badge/Course-Mobile%20Application%20Development-0F766E)

</div>

---

## 📖 About the Project

Many boarding-house (*kost*) owners still manage rooms, payments, and complaints manually through chat apps and notebooks. This causes lost payment records, slow repair handling, and announcements that residents never see.

**KostMate** solves this with one app and two roles:

- **Admin (owner):** manages rooms and bill categories, creates bills, verifies payment proof, handles repair reports, service requests, and due-date extensions, and posts announcements.
- **Resident:** registers with a room number, pays bills by uploading proof, requests extensions or services, reports damage, and receives notifications.

> Final project for **Mobile Application Development**.

## 📱 Screenshots

| Login | Register | Resident Dashboard |
|:--:|:--:|:--:|
| ![Login](docs/screenshots/login.jpg) | ![Register](docs/screenshots/register.jpg) | ![Resident Dashboard](docs/screenshots/user.jpg) |

| Admin Dashboard | Admin |
|:--:|:--:|
| ![Admin Dashboard](docs/screenshots/dashboard_admin.jpg) | ![Admin](docs/screenshots/admin.jpg) |

## ✨ Features

### Resident
- Register (name, email, phone, gender, room number, password) and edit profile
- View boarding-house info and announcements
- See bills with billed, paid, and remaining amounts, plus payment history
- Pay by uploading proof, or **request a due-date extension** with a reason
- **Request services** (Cleaning Service, Laundry, AC Service) with a schedule
- Report damage; the room number is attached automatically
- **Notifications** with an unread badge that updates in real time

### Admin
- Manage rooms (add and view)
- Create custom bill categories and bills per resident
- Verify or reject payment proof; the resident is notified automatically
- Approve or reject extension requests; the due date updates automatically
- Approve service requests with an optional fee; a bill is created automatically
- Review damage reports per room and update repair status
- Post updates for all residents (routine cleaning, AC service, rules)

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Java |
| IDE | Android Studio |
| UI | XML layouts, Material Components |
| Authentication | Firebase Authentication (email and password) |
| Database | Cloud Firestore (real-time listeners) |
| Navigation | Activities and explicit Intents |

### Why Firebase instead of SQLite?
- **Multi-user, multi-device:** the owner and residents use different phones and must see the same data. SQLite is local to one device.
- **Real-time sync:** bills, notifications, and request status update instantly.
- **Built-in authentication** and role handling, with no server to build or host.
- **Free tier** is enough for a small boarding house.

## 🗂️ Data Model (Firestore)

| Collection | Purpose |
|---|---|
| `users` | Profile and role (`User` or `Admin`), phone, gender, room number |
| `rooms` | Room number, price, status |
| `categories` | Bill categories defined by the owner |
| `payments` | Bills, amounts, status, proof, extension request |
| `maintenance` | Damage reports with room number and status |
| `service_requests` | Service requests and approval status |
| `announcements` | Updates from the owner |
| `notifications` | Per-user notifications with read state |

## 🚀 Getting Started

### Prerequisites
- Android Studio (latest stable)
- A Google account for Firebase

### Setup
1. **Clone** the repository
   ```bash
   git clone https://github.com/cristchaw/KostLab.git
   ```
2. **Create a Firebase project** at the [Firebase Console](https://console.firebase.google.com/) and add an Android app with package name `com.example.kostlab`.
3. Enable **Authentication → Email/Password** and create a **Cloud Firestore** database.
4. Download `google-services.json` and place it in the `app/` folder.
5. Open the project in Android Studio, **Sync Gradle**, and run on an emulator or device.

### Creating an admin account
Admin accounts are created manually for safety:
1. Register a normal account in the app.
2. In Firebase Console → Firestore → `users`, open that user's document.
3. Change the `role` field to `Admin`, then log in again.

## 🎬 Demo Flow
1. **Resident:** register, request a *Laundry* service for a chosen schedule.
2. **Admin:** the dashboard shows "Service Request (1 new)". Approve it with a fee of 30000.
3. **Resident:** a notification arrives and a Laundry bill appears.
4. **Resident:** request a due-date extension with a reason.
5. **Admin:** approve it; the due date changes and the resident is notified.

## 🧭 Roadmap
- [ ] Edit and delete rooms
- [ ] Resident management list
- [ ] Admin dashboard statistics (occupied rooms, unpaid bills)
- [ ] Splash screen and refreshed UI
- [ ] Firestore Security Rules per role
- [ ] Date pickers for due dates and schedules
- [ ] Photo attachment for damage reports

## 👥 Team

| Name | Student ID | Contribution |
|---|---|---|
| _Crishabel Wijaya_ | _001202500081_ | _e.g. Payment Management_ |
| _Franssisco Subianto Simbolon_ | _001202500234_ | _e.g. UI/UX & Authentication_ |
| _Farradhiba Nayyara Ridwan_ | _001202500029_ | _e.g. Room Management_ |
| _Azka Al Afkar_ | _001202500157_ | _e.g. Maintenance * Announcement_ |

## 📄 License
This project was built for educational purposes.
