# KryzoraMed POS

An offline-first Point of Sale and inventory management application built for pharmacies and medical stores using native Android (Java) and Room SQLite.

## Features

- **Counter Billing & Cart:** Fast medicine search, category filtering, quantity controls, fixed/percentage discounts, tax calculation, and atomic stock deduction on checkout.
- **Inventory & Batch Tracking:** Manage medicines with batch numbers, expiry date alerts, low-stock thresholds, supplier mapping, and purchase restocking.
- **Thermal Receipt Printing:** Built-in Bluetooth discovery and ESC/POS receipt formatting with store branding and custom logo support.
- **Analytics & Reports:** Daily, weekly, and monthly revenue/profit breakdowns with CSV and PDF report export.
- **Backup & Role Access:** Role-based authentication (Admin / Cashier) and local SQLite database backup and restore.

## Tech Stack

- **Language:** Java 17
- **Architecture:** MVVM (ViewModel, LiveData, Repository pattern)
- **Database:** Room Persistence Library (SQLite)
- **UI:** Android XML Views, Material Components 3, Navigation Component, MPAndroidChart
- **Hardware / Export:** Android Bluetooth Classic (ESC/POS), PDF & CSV file export

## Getting Started

1. Clone the repository:

       git clone https://github.com/kashifraza01/KryzoraMed-Pos.git

2. Open the project in **Android Studio** with JDK 17 configured.
3. Sync Gradle and run on an Android device or emulator (`minSdk 24`).
4. Default local login credentials:
   - **Admin:** `admin` / `admin123`
   - **Cashier:** `cashier` / `cashier123`