# Task 5 — Digital Library Management System

##  Description
A full-stack web-based library management system built with Java Spring Boot backend and a single-page HTML/CSS/JavaScript frontend. The system supports two roles — Admin and User — with complete book management, issuing, returns, fine calculation, and advance bookings.

---

## 🛠️ Tech Stack
| Layer | Technology |
|-------|------------|
| Backend | Java Spring Boot 3 |
| Database | H2 In-Memory Database |
| Frontend | HTML, CSS, JavaScript |
| Build Tool | Maven 3.9+ |

---

## ✅ Prerequisites

### 1. Install JDK 17 or 21
- Download from [https://adoptium.net](https://adoptium.net)
- Click **Latest LTS Release** and download the Windows installer
- Run the installer and keep all default settings
- Verify installation by opening Command Prompt and typing:
```bash
java -version
javac -version
```
Both should show version 17 or 21.

### 2. Install Maven
- Download from [https://maven.apache.org/download.cgi](https://maven.apache.org/download.cgi)
- Download **apache-maven-3.9.x-bin.zip**
- Unzip it to a folder for example `C:\maven`
- Add Maven to system PATH:
  - Search **Environment Variables** in Windows Start
  - Click **Edit the system environment variables**
  - Click **Environment Variables**
  - Under **System Variables** find **Path** and click **Edit**
  - Click **New** and add `C:\maven\apache-maven-3.9.x\bin`
  - Click OK on all windows
- Open a new Command Prompt and verify:
```bash
mvn -version
```
It should print Maven 3.9.x

---

## 🚀 How to Run

### Step 1: Download the project
Download and extract the project zip file to your desired location. For example:
D:\java-tasks\task5-library

### Step 2: Open PowerShell or Command Prompt
Navigate to the task5-library folder:
```bash
cd "D:\java-tasks\task5-library"
```

### Step 3: Run the application
```bash
mvn spring-boot:run
```

> ⚠️ First run will automatically download all dependencies (~100 MB). This may take a few minutes depending on your internet speed. Do not close the terminal.

### Step 4: Wait for this message in the terminal

Started LibraryApplication on port 8080

This means the server is running successfully.

### Step 5: Open in your browser
Open any browser (Chrome, Edge, Firefox) and go to:
http://localhost:8080

You will see the JavaLibrary login page.

---

## 🔐 Login Credentials

| Username | Password | Role  |
|----------|----------|-------|
| admin    | admin123 | Admin |
| alice    | alice123 | User  |

> You can also register a new user account from the login page.

---

## 👤 User Features
- **Register** — Create a new account
- **Login** — Secure login with username and password
- **Browse Catalogue** — View all available books
- **Search** — Search books by title, author, or category
- **Issue a Book** — Borrow a book (14-day lending period)
- **Return a Book** — Return a borrowed book
- **Fine System** — Fine automatically calculated at ₹5 per day if returned late
- **Advance Booking** — Reserve a book that is currently issued to another user
- **Contact Form** — Send queries or messages to the admin

---

## 🔧 Admin Features
- **Add Books** — Add new books with title, author, ISBN, category, and quantity
- **Delete Books** — Remove books from the catalogue
- **View All Issues** — See all books currently issued with due dates
- **View Bookings** — See all advance reservations made by users
- **Clear Fines** — Mark overdue fines as paid
- **View Queries** — Read all messages submitted through the contact form

---

## 📁 Project Structure

task5-library/
├── pom.xml                          ← Maven build configuration
└── src/
├── LibraryApplication.java      ← Main Spring Boot app + all REST controllers
└── resources/
├── application.properties   ← Database and server configuration
└── static/
└── index.html           ← Complete frontend (HTML + CSS + JS)


---

## ⚙️ How It Works
1. Spring Boot starts an embedded Tomcat server on port 8080
2. H2 in-memory database is created automatically with sample books and users
3. REST API endpoints handle all operations (login, books, issues, returns, fines)
4. The HTML frontend communicates with the backend using JavaScript fetch API
5. All data is stored in memory and resets when the server restarts

---

## 📝 Notes
- Database resets every time you restart the server (H2 in-memory)
- To keep data permanently, change this line in `application.properties`:
```properties
spring.datasource.url=jdbc:h2:file:./librarydata
```
- To stop the server press **Ctrl + C** in the terminal

---

## ❗ Troubleshooting

| Problem | Solution |
|---------|----------|
| `mvn` not recognized | Add Maven bin folder to system PATH and reopen terminal |
| Port 8080 already in use | Change `server.port=8081` in application.properties |
| `java -version` shows old version | Update PATH to point to JDK 17 or 21 |
| Page not loading | Make sure terminal shows "Started LibraryApplication" before opening browser |
