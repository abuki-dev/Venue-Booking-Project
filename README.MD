<div align="center">

# 🏛️ EVBMS

### Integrated Event Venue Booking and Management System

<div align="center">

# 🏛️ EVBMS

### Integrated Event Venue Booking and Management System

![Java](https://img.shields.io/badge/Java-11-ED8B00?logo=openjdk&logoColor=white)
![UML](https://badgen.net/badge/UML/Enterprise%20Architect/0078D4)
![JUnit](https://badgen.net/badge/Testing/JUnit%204/25A162)
![Git](https://badgen.net/badge/Workflow/Branches%20%26%20PRs/6f42c1)
![App](https://badgen.net/badge/App/Console/555555)

**One system where a venue date can never be sold twice.** 📅🚫

_Wollo University · Kombolcha Institute of Technology · College of Informatics_
_Department of Software Engineering · Software Engineering Tools and Practice (SEng5331)_

</div>

---

## 📑 Contents

[Overview](#-project-overview) · [Problems](#-problems-we-solve) · [Users](#-users-actors) · [Features](#-implemented-features) · [Rules](#-security-and-business-rules) · [Structure](#-project-structure) · [Run](#-how-to-run-the-application) · [Docs](#-documentation-and-uml-models) · [Workflow](#-git-workflow) · [Team](#-our-team)

## 🎯 Project Overview

Many event venues still take bookings by phone, write them in a paper diary and send deposit details through chat apps. The same date gets sold twice, and the mistake is found days before the event.

**EVBMS** keeps everything in one place. The system checks the dates automatically before it saves any booking, so a taken date cannot be booked again. Clients search venues and send booking requests, Managers approve them, payments are verified, and a confirmed booking automatically creates the tasks the Staff must complete (equipment, security and cleaning), so nothing is forgotten.

## ❗ Problems We Solve

| Problem                                          | How EVBMS solves it                                                                                        |
| ------------------------------------------------ | ---------------------------------------------------------------------------------------------------------- |
| 🔁 Double booking                                | Availability is checked when the request is made and again before it is saved, inside a per-venue lock     |
| 📞 Constant calls asking "is this weekend free?" | Clients see the availability calendar, prices, add-ons and the status of their request                     |
| 💸 Payment confusion                             | Payment is verified through a gateway, every transaction ID can be used only once, and refunds are tracked |
| 📝 Forgotten preparation                         | A confirmed booking creates equipment, security and cleaning tasks for the Staff                           |

## 👥 Users (Actors)

|     | Actor                                     | What they do                                                                                                  |
| --- | ----------------------------------------- | ------------------------------------------------------------------------------------------------------------- |
| 🧑‍💼  | **Client**                                | Searches venues, books, pays, tracks and cancels requests                                                     |
| 🏢  | **Manager (Venue Owner)**                 | Approves or rejects bookings, sets prices, assigns tasks, handles payments, refunds and issues, views reports |
| 🛠️  | **Staff**                                 | Sees and completes their tasks, views the event schedule, reports venue issues                                |
| 👑  | **Admin**                                 | Manages users, venues, categories, payment options and the activity log                                       |
| 💳  | **Payment Gateway** (external, simulated) | Verifies transactions and returns refunds                                                                     |

## ✨ Implemented Features

<details open>
<summary>🔎 <b>Visitor (no account needed)</b></summary>

- Browse active venues and filter by **category, capacity, location and price**
- View venue details: price per day, location, capacity, add-ons
- View the **availability calendar** (available and booked dates)
</details>

<details open>
<summary>🧑‍💼 <b>Client</b></summary>

- Register and log in (name, email, phone, password)
- Request a booking with dates, times, guests, event type and add-ons
- See the **price preview** before paying (price per day × days + add-ons, with weekend and holiday rules)
- The requested slot is **held for 15 minutes** while the Client pays
- Pay with **Telebirr, CBE or other banks** using a transaction ID
- Contact the Manager when a payment fails
- Track booking status, view booking history, and cancel before the payment is confirmed
- Receive notifications for every payment, booking and refund update
</details>

<details>
<summary>🏢 <b>Manager</b></summary>

- Review pending requests (with payment status) and **approve or reject with a reason**
- Set prices per day, **special prices** for weekends and holidays, and block dates
- Create and **assign staff tasks** with deadline, priority and instructions
- Mark an event as "not held" and **approve refunds**
- Review failed payments, contact the Client and track their resolution
- Respond to venue issues reported by Staff
- View reports: bookings by status, income by day, week or month, and Staff task performance
</details>

<details>
<summary>🛠️ <b>Staff</b></summary>

- View assigned tasks, start them, mark them done, or report a problem
- See the history of completed tasks
- View the **event schedule** for the events they work on
- Report venue issues with type, description and photos, and see the Manager's reply
- Receive notifications about new tasks and schedule changes
</details>

<details>
<summary>👑 <b>Admin</b></summary>

- Create, edit, deactivate and reactivate Manager and Staff accounts, and reset passwords (passwords are never shown)
- Manage venues, venue categories and enabled payment options
- View all bookings, payments and refunds (read-only) and system reports
- View the **activity log** (entries cannot be edited or deleted)
</details>

## 🔐 Security and Business Rules

- 🔑 Passwords are stored as **salted hashes** (PBKDF2), never as plain text
- 🚫 Accounts are **locked for 15 minutes after 5 failed logins**
- ⏱️ Sessions end automatically after **15 minutes of inactivity**
- 🛡️ **Role-based access**: a Client sees only their own bookings, Staff only their own tasks, and a Manager only their own venues
- 🔁 **No double bookings**, even with simultaneous requests
- 🧾 A **transaction ID can be used only once**
- 📜 Every important action is written to an **append-only activity log**
- 💾 Data is kept **in memory** and loaded with sample data at startup (no database yet)

_Out of scope: food catering, ticket sales and social media marketing. The payment gateway is simulated. The application is a console program, and a web interface is future work._

## 🗂️ Project Structure

```
Venue-Booking-Project/
├── src/evbms/
│   ├── model/        domain classes and enums
│   ├── repository/   Repository interface and in-memory implementations
│   ├── service/      business logic
│   ├── gateway/      payment gateway interface and mock
│   ├── exception/    custom exceptions
│   ├── util/         password hashing, validation, access control
│   ├── ui/           console menus for each role
│   └── Main.java
├── test/             JUnit 4 tests
└── docs/             requirements, UML diagrams and code engineering reports
```

## 🧰 Tools

Java 11 · Enterprise Architect (UML and code engineering) · NetBeans · JUnit 4 · Git and GitHub

## 🚀 How to Run the Application

### In NetBeans

1. File > New Project > Java with Ant > Java Project with Existing Sources
2. Add `src` as the source folder and `test` as the test folder
3. Set the JDK to Java 11 and the main class to `evbms.Main`, then run

### From the command line (PowerShell)

```powershell
$out = "$env:TEMP\evbms-classes"
New-Item -ItemType Directory -Force -Path $out | Out-Null
$files = Get-ChildItem -Path "src" -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
javac --release 11 -d $out $files
java -cp $out evbms.Main
```

### 🔑 Demo accounts

| Role       | Email                    | Password    |
| ---------- | ------------------------ | ----------- |
| 👑 Admin   | admin@evbms.com          | Admin@123   |
| 🏢 Manager | abebe.mgr@evbms.com      | Manager@123 |
| 🏢 Manager | sara.mgr@evbms.com       | Manager@123 |
| 🛠️ Staff   | dawit.staff@evbms.com    | Staff@123   |
| 🛠️ Staff   | hanna.staff@evbms.com    | Staff@123   |
| 🛠️ Staff   | yonas.staff@evbms.com    | Staff@123   |
| 🧑‍💼 Client  | meron.client@evbms.com   | Client@123  |
| 🧑‍💼 Client  | biniyam.client@evbms.com | Client@123  |
| 🧑‍💼 Client  | selam.client@evbms.com   | Client@123  |

### 💳 Simulated payment gateway

A transaction ID is accepted when it has 8 to 20 capital letters or digits and does not start with `FAIL`. An ID starting with `ERR` simulates a gateway outage.

## 📚 Documentation and UML Models

| Phase | Deliverable                                    | Location                                           |
| ----- | ---------------------------------------------- | -------------------------------------------------- |
| 2     | Actors and requirements                        | [`docs/Requirements`](docs/Requirements)           |
| 2     | Use Case diagram                               | [`docs/Use-case-diagram`](docs/Use-case-diagram)   |
| 2     | Activity diagrams                              | [`docs/Activity_Diagrams`](docs/Activity_Diagrams) |
| 2     | Sequence diagrams                              | [`docs/Sequence_Diagram`](docs/Sequence_Diagram)   |
| 3     | Class diagram, forward and reverse engineering | [`docs/code-engineering`](docs/code-engineering)   |
| 4     | Implementation                                 | [`src`](src)                                       |
| 5     | Unit tests                                     | [`test`](test)                                     |

## 🔄 Git Workflow

Every member works on **their own branch**, named after them. Work is committed in small steps with clear messages, then pushed and merged into `main` through a **Pull Request that another member reviews**. Nobody pushes directly to `main`.

## 🗓️ Project Phases

| Phase | Goal                               | Status         |
| ----- | ---------------------------------- | -------------- |
| 1     | Team, repository and setup         | ✅ Done        |
| 2     | Requirements and UML modeling      | ✅ Done        |
| 3     | Class diagram and code engineering | 🔄 In progress |
| 4     | Collaborative implementation       | ⏳ Planned     |
| 5     | Unit testing with JUnit            | ⏳ Planned     |

## 👨‍💻 Our Team

![Leader](https://img.shields.io/badge/Team%20Leader-Abubeker-red) ![Members](https://img.shields.io/badge/Members-5-success)

|                                                                       | Member                  | Student ID | GitHub                                                                 | Role           |
| --------------------------------------------------------------------- | ----------------------- | ---------- | ---------------------------------------------------------------------- | -------------- |
| <img src="https://github.com/abuki-dev.png" width="48">               | **Abubeker Ahmed**      | 3696/17    | [@abuki-dev](https://github.com/abuki-dev)                             | 👑 Team Leader |
| <img src="https://github.com/abdelhafizmohammed89-ai.png" width="48"> | **Abdulhafiz Muhammed** | 0303/17    | [@abdelhafizmohammed89-ai](https://github.com/abdelhafizmohammed89-ai) | 💻 Member      |
| <img src="https://github.com/ahlamnuru.png" width="48">               | **Ahlam Nuru**          | 0057/17    | [@ahlamnuru](https://github.com/ahlamnuru)                             | 💻 Member      |
| <img src="https://github.com/selahudin44.png" width="48">             | **Selahudin Ali**       | 1814/17    | [@selahudin44](https://github.com/selahudin44)                         | 💻 Member      |
| <img src="https://github.com/Zikraseid.png" width="48">               | **Zikra Seid**          | 0714/17    | [@Zikraseid](https://github.com/Zikraseid)                             | 💻 Member      |

<div align="center">

_Made with ☕ and Java by the EVBMS team · Wollo University, Kombolcha Institute of Technology_

</div>


**One system where a venue date can never be sold twice.** 📅🚫

_Wollo University · Kombolcha Institute of Technology · College of Informatics_
_Department of Software Engineering · Software Engineering Tools and Practice (SEng5331)_

</div>

---

## 📑 Contents

[Overview](#-project-overview) · [Problems](#-problems-we-solve) · [Users](#-users-actors) · [Features](#-implemented-features) · [Rules](#-security-and-business-rules) · [Structure](#-project-structure) · [Run](#-how-to-run-the-application) · [Docs](#-documentation-and-uml-models) · [Workflow](#-git-workflow) · [Team](#-our-team)

## 🎯 Project Overview

Many event venues still take bookings by phone, write them in a paper diary and send deposit details through chat apps. The same date gets sold twice, and the mistake is found days before the event.

**EVBMS** keeps everything in one place. The system checks the dates automatically before it saves any booking, so a taken date cannot be booked again. Clients search venues and send booking requests, Managers approve them, payments are verified, and a confirmed booking automatically creates the tasks the Staff must complete (equipment, security and cleaning), so nothing is forgotten.

## ❗ Problems We Solve

| Problem                                          | How EVBMS solves it                                                                                        |
| ------------------------------------------------ | ---------------------------------------------------------------------------------------------------------- |
| 🔁 Double booking                                | Availability is checked when the request is made and again before it is saved, inside a per-venue lock     |
| 📞 Constant calls asking "is this weekend free?" | Clients see the availability calendar, prices, add-ons and the status of their request                     |
| 💸 Payment confusion                             | Payment is verified through a gateway, every transaction ID can be used only once, and refunds are tracked |
| 📝 Forgotten preparation                         | A confirmed booking creates equipment, security and cleaning tasks for the Staff                           |

## 👥 Users (Actors)

|     | Actor                                     | What they do                                                                                                  |
| --- | ----------------------------------------- | ------------------------------------------------------------------------------------------------------------- |
| 🧑‍💼  | **Client**                                | Searches venues, books, pays, tracks and cancels requests                                                     |
| 🏢  | **Manager (Venue Owner)**                 | Approves or rejects bookings, sets prices, assigns tasks, handles payments, refunds and issues, views reports |
| 🛠️  | **Staff**                                 | Sees and completes their tasks, views the event schedule, reports venue issues                                |
| 👑  | **Admin**                                 | Manages users, venues, categories, payment options and the activity log                                       |
| 💳  | **Payment Gateway** (external, simulated) | Verifies transactions and returns refunds                                                                     |

## ✨ Implemented Features

<details open>
<summary>🔎 <b>Visitor (no account needed)</b></summary>

- Browse active venues and filter by **category, capacity, location and price**
- View venue details: price per day, location, capacity, add-ons
- View the **availability calendar** (available and booked dates)
</details>

<details open>
<summary>🧑‍💼 <b>Client</b></summary>

- Register and log in (name, email, phone, password)
- Request a booking with dates, times, guests, event type and add-ons
- See the **price preview** before paying (price per day × days + add-ons, with weekend and holiday rules)
- The requested slot is **held for 15 minutes** while the Client pays
- Pay with **Telebirr, CBE or other banks** using a transaction ID
- Contact the Manager when a payment fails
- Track booking status, view booking history, and cancel before the payment is confirmed
- Receive notifications for every payment, booking and refund update
</details>

<details>
<summary>🏢 <b>Manager</b></summary>

- Review pending requests (with payment status) and **approve or reject with a reason**
- Set prices per day, **special prices** for weekends and holidays, and block dates
- Create and **assign staff tasks** with deadline, priority and instructions
- Mark an event as "not held" and **approve refunds**
- Review failed payments, contact the Client and track their resolution
- Respond to venue issues reported by Staff
- View reports: bookings by status, income by day, week or month, and Staff task performance
</details>

<details>
<summary>🛠️ <b>Staff</b></summary>

- View assigned tasks, start them, mark them done, or report a problem
- See the history of completed tasks
- View the **event schedule** for the events they work on
- Report venue issues with type, description and photos, and see the Manager's reply
- Receive notifications about new tasks and schedule changes
</details>

<details>
<summary>👑 <b>Admin</b></summary>

- Create, edit, deactivate and reactivate Manager and Staff accounts, and reset passwords (passwords are never shown)
- Manage venues, venue categories and enabled payment options
- View all bookings, payments and refunds (read-only) and system reports
- View the **activity log** (entries cannot be edited or deleted)
</details>

## 🔐 Security and Business Rules

- 🔑 Passwords are stored as **salted hashes** (PBKDF2), never as plain text
- 🚫 Accounts are **locked for 15 minutes after 5 failed logins**
- ⏱️ Sessions end automatically after **15 minutes of inactivity**
- 🛡️ **Role-based access**: a Client sees only their own bookings, Staff only their own tasks, and a Manager only their own venues
- 🔁 **No double bookings**, even with simultaneous requests
- 🧾 A **transaction ID can be used only once**
- 📜 Every important action is written to an **append-only activity log**
- 💾 Data is kept **in memory** and loaded with sample data at startup (no database yet)

_Out of scope: food catering, ticket sales and social media marketing. The payment gateway is simulated. The application is a console program, and a web interface is future work._

## 🗂️ Project Structure

```
Venue-Booking-Project/
├── src/evbms/
│   ├── model/        domain classes and enums
│   ├── repository/   Repository interface and in-memory implementations
│   ├── service/      business logic
│   ├── gateway/      payment gateway interface and mock
│   ├── exception/    custom exceptions
│   ├── util/         password hashing, validation, access control
│   ├── ui/           console menus for each role
│   └── Main.java
├── test/             JUnit 4 tests
└── docs/             requirements, UML diagrams and code engineering reports
```

## 🧰 Tools

Java 11 · Enterprise Architect (UML and code engineering) · NetBeans · JUnit 4 · Git and GitHub

## 🚀 How to Run the Application

### In NetBeans

1. File > New Project > Java with Ant > Java Project with Existing Sources
2. Add `src` as the source folder and `test` as the test folder
3. Set the JDK to Java 11 and the main class to `evbms.Main`, then run

### From the command line (PowerShell)

```powershell
$out = "$env:TEMP\evbms-classes"
New-Item -ItemType Directory -Force -Path $out | Out-Null
$files = Get-ChildItem -Path "src" -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
javac --release 11 -d $out $files
java -cp $out evbms.Main
```

### 🔑 Demo accounts

| Role       | Email                    | Password    |
| ---------- | ------------------------ | ----------- |
| 👑 Admin   | admin@evbms.com          | Admin@123   |
| 🏢 Manager | abebe.mgr@evbms.com      | Manager@123 |
| 🏢 Manager | sara.mgr@evbms.com       | Manager@123 |
| 🛠️ Staff   | dawit.staff@evbms.com    | Staff@123   |
| 🛠️ Staff   | hanna.staff@evbms.com    | Staff@123   |
| 🛠️ Staff   | yonas.staff@evbms.com    | Staff@123   |
| 🧑‍💼 Client  | meron.client@evbms.com   | Client@123  |
| 🧑‍💼 Client  | biniyam.client@evbms.com | Client@123  |
| 🧑‍💼 Client  | selam.client@evbms.com   | Client@123  |

### 💳 Simulated payment gateway

A transaction ID is accepted when it has 8 to 20 capital letters or digits and does not start with `FAIL`. An ID starting with `ERR` simulates a gateway outage.

## 📚 Documentation and UML Models

| Phase | Deliverable                                    | Location                                           |
| ----- | ---------------------------------------------- | -------------------------------------------------- |
| 2     | Actors and requirements                        | [`docs/Requirements`](docs/Requirements)           |
| 2     | Use Case diagram                               | [`docs/Use-case-diagram`](docs/Use-case-diagram)   |
| 2     | Activity diagrams                              | [`docs/Activity_Diagrams`](docs/Activity_Diagrams) |
| 2     | Sequence diagrams                              | [`docs/Sequence_Diagram`](docs/Sequence_Diagram)   |
| 3     | Class diagram, forward and reverse engineering | [`docs/code-engineering`](docs/code-engineering)   |
| 4     | Implementation                                 | [`src`](src)                                       |
| 5     | Unit tests                                     | [`test`](test)                                     |

## 🔄 Git Workflow

Every member works on **their own branch**, named after them. Work is committed in small steps with clear messages, then pushed and merged into `main` through a **Pull Request that another member reviews**. Nobody pushes directly to `main`.

## 🗓️ Project Phases

| Phase | Goal                               | Status         |
| ----- | ---------------------------------- | -------------- |
| 1     | Team, repository and setup         | ✅ Done        |
| 2     | Requirements and UML modeling      | ✅ Done        |
| 3     | Class diagram and code engineering | 🔄 In progress |
| 4     | Collaborative implementation       | ⏳ Planned     |
| 5     | Unit testing with JUnit            | ⏳ Planned     |

## 👨‍💻 Our Team

![Leader](https://img.shields.io/badge/Team%20Leader-Abubeker-red) ![Members](https://img.shields.io/badge/Members-5-success)

|                                                                       | Member                  | Student ID | GitHub                                                                 | Role           |
| --------------------------------------------------------------------- | ----------------------- | ---------- | ---------------------------------------------------------------------- | -------------- |
| <img src="https://github.com/abuki-dev.png" width="48">               | **Abubeker Ahmed**      | 3696/17    | [@abuki-dev](https://github.com/abuki-dev)                             | 👑 Team Leader |
| <img src="https://github.com/abdelhafizmohammed89-ai.png" width="48"> | **Abdulhafiz Muhammed** | 0303/17    | [@abdelhafizmohammed89-ai](https://github.com/abdelhafizmohammed89-ai) | 💻 Member      |
| <img src="https://github.com/ahlamnuru.png" width="48">               | **Ahlam Nuru**          | 0057/17    | [@ahlamnuru](https://github.com/ahlamnuru)                             | 💻 Member      |
| <img src="https://github.com/selahudin44.png" width="48">             | **Selahudin Ali**       | 1814/17    | [@selahudin44](https://github.com/selahudin44)                         | 💻 Member      |
| <img src="https://github.com/Zikraseid.png" width="48">               | **Zikra Seid**          | 0714/17    | [@Zikraseid](https://github.com/Zikraseid)                             | 💻 Member      |

<div align="center">

_Made with ☕ and Java by the EVBMS team · Wollo University, Kombolcha Institute of Technology_

</div>
