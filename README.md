# 🌿 GreenLeaf Fitness Center – Gym Management System

A modern desktop-based Gym Management System developed using **Java Swing, NetBeans IDE, and MySQL**. GreenLeaf Fitness Center is designed to simplify daily gym operations through an intuitive user interface, centralized database management, and role-based access control.

<img width="1280" height="657" alt="image" src="https://github.com/user-attachments/assets/3b8bf549-b13a-4112-9729-4f5daa38b906" />


---

## 📌 Project Overview

GreenLeaf Fitness Center is a Java-based desktop application that helps gym administrators and staff efficiently manage members, trainers, workout sessions, equipment, payments, and staff payroll.

The system features a modern dark-themed UI with green accents, interactive dashboards, data management tools, and database integration.

## ✨ Key Features

### 📊 Dashboard
- Overview of total gym members.
- Active member statistics.
- New member statistics.
- Trainer statistics.
- Session and revenue summaries.
- Monthly revenue and membership charts.
- Real-time date and clock display.

### 👥 Member Management
- Register new gym members.
- View and search member records.
- Update member information.
- Delete member records.
- Manage member profile photos.
- Track member activity status.

### 🏋️ Trainer Management
- Manage trainer profiles.
- Manage trainer specializations.
- Set trainer session fees.
- Track trainer availability and status.
- Assign members to trainers.

### 📅 Session Management
- Schedule training sessions.
- Select members and trainers.
- Manage session types.
- Prevent duplicate session bookings.
- Validate member activity before booking.

### 🛠️ Equipment Management
- Manage gym equipment.
- Track equipment quantities.
- Record maintenance costs.
- Assign responsible trainers.

### 💳 Payment Management
- Manage member payments.
- Record session and equipment charges.
- Support multiple payment methods.
- Generate payment bills.
- View payment records.

### 👨‍💼 Staff Management
- Manage staff profiles.
- Manage staff roles.
- Maintain staff login information.
- Manage staff profile images.
- Role-based access permissions.

### 💰 Staff Payroll
- Manage staff salary payments.
- View payroll records.
- Track payment information.

### 🔐 Security & Access Control
- User authentication.
- Role-based access control.
- Restricted access to administrative functions.
- Permission-based dashboard navigation.

---

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java 17 | Core programming language |
| Java Swing | Desktop GUI development |
| NetBeans IDE | Development environment |
| MySQL | Relational database |
| JDBC | Database connectivity |
| MySQL Connector/J 8.0.33 | MySQL connectivity |
| Java AWT | UI customization and graphics |

---

## 🎨 UI / UX

- Modern dark-themed interface.
- Green accent color scheme.
- Custom reusable Swing components.
- Interactive dashboard.
- Custom tables and form controls.
- Data visualization and charts.
- Responsive navigation layout.

---

## 📂 Project Structure

```text
Gym Management System/
│
├── src/
│   ├── database/
│   │   ├── AppUser.java
│   │   ├── Db.java
│   │   ├── ImageStore.java
│   │   ├── MySQL.java
│   │   └── Util.java
│   │
│   ├── gui/
│   │   ├── Login.java
│   │   ├── Dashboard.java
│   │   ├── Main.java
│   │   ├── CrudPanel.java
│   │   ├── MemberReg.java
│   │   ├── TrainerDetails.java
│   │   ├── LiveSessions.java
│   │   ├── Assert.java
│   │   ├── Payments.java
│   │   ├── MemberPayments.java
│   │   ├── StaffHub.java
│   │   └── StaffPayments.java
│   │
│   └── ui/
│       ├── Charts.java
│       ├── DataTable.java
│       ├── DatePicker.java
│       ├── ImagePicker.java
│       ├── MonthView.java
│       ├── Painters.java
│       ├── Theme.java
│       └── Widgets.java
│
├── nbproject/
├── dist/
├── image_columns.sql
├── trainer_gender.sql
└── manifest.mf
```

---

## ⚙️ Installation & Setup

### 1. Requirements

Make sure you have installed:

- Java Development Kit (JDK) 17 or later.
- NetBeans IDE.
- MySQL Server.
- MySQL Connector/J 8.0.33 or compatible version.

### 2. Clone the Repository

```bash
git clone https://github.com/ShubanathNarampanawa/GreenLeaf-Fitness-System.git
```

### 3. Open the Project

1. Open NetBeans IDE.
2. Select **File → Open Project**.
3. Navigate to the cloned project folder.
4. Select the Gym Management System project.
5. Open the project.


### 4. Add MySQL Connector

Make sure MySQL Connector/J is added to the project's libraries and classpath.

### 5. Run the Application

1. Open the project in NetBeans.
2. Locate `gui.Login.java`.
3. Right-click the file.
4. Select **Run File**.

---

## 🗄️ Database

**Database Name:** `greenleaf`

The application uses MySQL for storing and managing gym-related information.

The database schema must be created or imported separately before running the application.

---

## 🚀 Future Improvements

- Online membership registration.
- Email and SMS notifications.
- Advanced analytics and reporting.
- Automated membership renewal reminders.
- Cloud-based database integration.
- Mobile application integration.

---

## 👨‍💻 Developer

**Shubanath Narampanawa**

AI Engineer | Software Developer | Cybersecurity Enthusiast

- GitHub: [ShubanathNarampanawa](https://github.com/ShubanathNarampanawa)
- LinkedIn: [LinkedIn Profile](https://www.linkedin.com/in/shubanath-narampanawa-67a991313/)
- Instagram: [@migara_narampanawa](https://www.instagram.com/migara_narampanawa/)

---

## 📄 License

This project is developed for educational and portfolio purposes.

---

⭐ If you find this project interesting, consider giving it a star!
