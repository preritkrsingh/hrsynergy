# HRSynergy — How to Run Locally

This document provides step-by-step instructions to set up, run, and test the **HRSynergy** HRMS & Careers portal on your local machine.

---

## 1. Prerequisites

Ensure you have the following installed on your machine:

- **Java Development Kit (JDK) 17 or 21+**
  ```bash
  java -version
  ```
- **MySQL Server 8.0+** running locally on port `3306`
  ```bash
  mysql --version
  ```
- **Maven** (optional, as the repository includes the `./mvnw` Maven Wrapper)

---

## 2. Database Setup

1. Open your MySQL client or terminal:
   ```bash
   mysql -u root -p
   ```

2. Create the application database and grant permissions to the default application user:
   ```sql
   CREATE DATABASE IF NOT EXISTS hrms_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

   -- Optional: Create application user (if not already existing)
   CREATE USER IF NOT EXISTS 'hrms_user'@'localhost' IDENTIFIED BY 'hrms@123';
   GRANT ALL PRIVILEGES ON hrms_db.* TO 'hrms_user'@'localhost';
   FLUSH PRIVILEGES;
   ```

> **Note:** If you prefer using your own MySQL username and password, update [`src/main/resources/application.properties`](file:///home/raizo410/Desktop/hrsynergy/src/main/resources/application.properties) or set the following environment variables:
> - `SPRING_DATASOURCE_USERNAME`
> - `SPRING_DATASOURCE_PASSWORD`
> - `SPRING_DATASOURCE_URL`

---

## 3. Running the Application

From the root project directory (`/home/raizo410/Desktop/hrsynergy`):

### Option A: Using the Maven Wrapper (Recommended)
```bash
# 1. Ensure the Maven wrapper has executable permissions
chmod +x ./mvnw

# 2. Run Spring Boot
./mvnw spring-boot:run
```

### Option B: Using Installed Maven
```bash
mvn clean spring-boot:run
```

### Option C: Building and Running the JAR
```bash
# 1. Package the application
./mvnw clean package -DskipTests

# 2. Run the executable JAR
java -jar target/hrsynergy-0.0.1-SNAPSHOT.jar
```

The server will start on port **`8383`** by default.

---

## 4. Accessing the Workspaces

Once the console displays `Started HrmsApplication in ... seconds`:

| Portal / Page | URL | Purpose |
| :--- | :--- | :--- |
| **Public Landing Page** | [http://localhost:8383/](http://localhost:8383/) | Public marketing, company intro, & feature highlights |
| **Careers & Job Board** | [http://localhost:8383/jobspage](http://localhost:8383/jobspage) | Search and view open positions |
| **Candidate Registration** | [http://localhost:8383/registration](http://localhost:8383/registration) | Register a new job seeker profile |
| **Employee Login** | [http://localhost:8383/login](http://localhost:8383/login) | Access Employee Self-Service portal |
| **Admin Login Gateway** | [http://localhost:8383/adminlogin](http://localhost:8383/adminlogin) | Access the dedicated Admin Command Center |

---

## 5. Seeded Demo Credentials

On first run, `DataInitializer` seeds test accounts and mock data for quick testing:

### 🛡️ Master Administrator
- **Login URL**: [http://localhost:8383/adminlogin](http://localhost:8383/adminlogin)
- **Admin ID**: `admin`
- **Password**: `admin123`

### 👤 Employee & HR Accounts
- **Login URL**: [http://localhost:8383/login](http://localhost:8383/login)
- **Senior Developer**:
  - Email: `john.doe@hrsynergy.com`
  - Password: `emp123`
- **UI/UX Designer**:
  - Email: `sarah.connor@hrsynergy.com`
  - Password: `emp123`
- **HR Specialist**:
  - Email: `hr@hrsynergy.com`
  - Password: `hr123`

---

## 6. Key UI/UX Features to Explore

- 🌓 **Light / Dark Mode Toggle**: Click the theme toggle icon in the topbar to switch modes with zero layout shift. Your preference persists in `localStorage`.
- ⌨️ **Keyboard Omni-Search (`⌘K` / `Ctrl+K`)**: Press `⌘K` anywhere in the dashboard to focus the instant search and jump directly to modules.
- 📋 **Live Table Filtering**: Search bar filters employee and attendance tables live on the client side.
- ⏱️ **Real-Time Attendance Clock**: View live system time and simulate daily punch-in/punch-out.
- 📱 **Responsive Mobile Drawer**: Open the portal on mobile screens to test off-canvas navigation and backdrop blur.

---

## 7. Troubleshooting

- **Port in use (`Port 8383 is already in use`)**:
  Kill any lingering process or override the port:
  ```bash
  # Check and kill process on port 8383
  fuser -k 8383/tcp

  # Or launch with a custom port
  SERVER_PORT=8080 ./mvnw spring-boot:run
  ```

- **Database Connection Refused**:
  Ensure MySQL is active:
  ```bash
  sudo systemctl status mysql
  sudo systemctl start mysql
  ```
