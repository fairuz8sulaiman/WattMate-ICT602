
<div align="center">

<img src="app/src/main/res/drawable/wattmate_logo.png" width="150" alt="WattMate Logo">

# ⚡ WattMate

### Your Electricity Billing Companion

Calculate. Save. Manage.

![Android](https://img.shields.io/badge/Platform-Android-3DDC84.svg)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF.svg)
![SQLite](https://img.shields.io/badge/Database-SQLite-003B57.svg)
![Version](https://img.shields.io/badge/Version-1.0-gold.svg)
![Status](https://img.shields.io/badge/Status-Completed-success.svg)

**ICT602 – Mobile Technology**  
Individual Assignment 1

</div>

---

## 📖 Project Overview

WattMate is an Android mobile application designed to
estimate monthly electricity bills based on electricity
consumption and rebate percentages.

The application uses progressive electricity tariff
calculations and a local SQLite database to allow users
to calculate, save, view, update and delete their
monthly electricity billing records.

WattMate provides a user-friendly interface with a
custom purple and gold theme, allowing users to manage
their electricity expenses conveniently without
requiring an internet connection.

## ✨ Application Features

- Monthly billing period selection
- Electricity usage input from 1 to 1000 kWh
- Adjustable rebate slider from 0% to 5%
- Progressive electricity tariff calculation
- Automatic calculation of total charges
- Final cost calculation after rebate
- Local SQLite database storage
- Monthly electricity bill history
- Detailed billing information
- Edit and delete saved records
- Duplicate month detection
- Input validation and error messages
- Offline functionality
- Custom application logo and launcher icon
- Developer information and user instructions
- Direct GitHub repository access

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Android Studio | Development environment |
| Kotlin | Application programming |
| XML | User interface design |
| SQLite | Local database |
| Android SDK | Android application development |
| Gradle | Project build management |
| Git | Version control |
| GitHub | Source code repository |

## ⚡ Electricity Tariff

The electricity charges are calculated using the
progressive tariff rates provided in the assignment.

| Electricity Consumption | Rate per kWh |
|---|---:|
| 1 – 200 kWh | RM 0.218 |
| 201 – 300 kWh | RM 0.334 |
| 301 – 600 kWh | RM 0.516 |
| 601 – 1000 kWh | RM 0.546 |

These rates are based on the assignment specification
and are not intended to represent current commercial
electricity tariffs.

### Calculation Formula

Total Charges = Sum of Charges for Each Tariff Block

Rebate Amount = Total Charges × Rebate Percentage / 100

Final Cost = Total Charges − Rebate Amount

### Calculation Example

Electricity consumption: 600 kWh

Rebate: 3%

| Tariff Block | Calculation | Charges |
|---|---|---:|
| First 200 kWh | 200 × RM 0.218 | RM 43.60 |
| Next 100 kWh | 100 × RM 0.334 | RM 33.40 |
| Next 300 kWh | 300 × RM 0.516 | RM 154.80 |
| Total Charges | | RM 231.80 |
| Final Cost After 3% Rebate | | RM 224.85 |

## 📱 Application Screens

### 1. Electricity Calculator

Allows users to select a billing month, enter
electricity consumption, adjust the rebate percentage,
calculate charges and save the billing record.

### 2. Bill History

Displays previously saved monthly electricity bills
using a ListView. Each record displays the billing
month and final cost.

### 3. Bill Details

Displays the selected billing record, including:

- Billing month
- Electricity consumption
- Total charges
- Rebate percentage
- Final cost after rebate

Users can also edit or delete the selected record.

### 4. About Page

Provides application information, developer details,
user instructions, copyright information and a
clickable GitHub repository link.

## 🗄️ Database Management

WattMate uses SQLite to store electricity billing
records locally on the Android device.

The application supports CRUD operations:

| Operation | Description |
|---|---|
| Create | Save a new billing record |
| Read | Retrieve and display saved records |
| Update | Edit existing billing records |
| Delete | Remove selected billing records |

Internet connectivity is not required for electricity
calculations or local database operations.

## 🚀 How to Use WattMate

1. Launch the WattMate application.
2. Select the electricity billing month.
3. Enter electricity consumption in kWh.
4. Adjust the rebate slider between 0% and 5%.
5. Tap Calculate Bill.
6. Review the total charges and final cost.
7. Tap Save Record to store the billing information.
8. Open History to view previously saved records.
9. Select a record to view its details.
10. Edit or delete the record when necessary.

## 💻 Running the Source Code

1. Clone this repository:

   git clone https://github.com/fairuz8sulaiman/WattMate-ICT602.git

2. Open the project using Android Studio.
3. Allow Gradle synchronization to complete.
4. Select an Android emulator or physical device.
5. Click Run to launch WattMate.

## 📦 APK Download

The signed Android APK will be made available in the
GitHub Releases section after release preparation.

[GitHub Releases](https://github.com/fairuz8sulaiman/WattMate-ICT602/releases)

## 🎬 Video Demonstration

The application demonstration video will be added
after recording and publication on YouTube.

## 👨‍💻 Developer Information

| Information | Details |
|---|---|
| Developer | Mohd Fairuz Bin Sulaiman |
| Student ID | 2023329935 |
| Programme | Sarjana Muda Teknologi Maklumat (Kepujian) |
| Course Code | ICT602 |
| Course Name | Mobile Technology |
| Class Group | NBCS2408A |
| Assignment | Individual Assignment 1 |

## 🎓 Academic Purpose

This application was developed as part of the ICT602
individual assignment to demonstrate practical skills
in Android application development, user interface
design, database management, input validation and
software version control.

## 📄 Copyright

Copyright © 2026 Mohd Fairuz Bin Sulaiman.

All rights reserved.

Developed for academic and educational purposes.

---

<div align="center">

### ⚡ WattMate

**Your Electricity Billing Companion**

Developed using Kotlin, XML and SQLite.

</div>
