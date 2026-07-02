# EventHub — VS Code Edition (No Tomcat / No Eclipse Needed)

This version runs with Java's built-in `HttpServer`. No Tomcat, no Servlet
container, no WAR file. Just `javac` + `java`, straight from the VS Code
terminal.

---

## Folder Structure

```
EventManagementSystem-VSCode/
├── src/com/eventmanagement/
│   ├── model/        ← User, Admin, Event, Booking, Person (OOP classes)
│   ├── service/      ← UserService, EventService, BookingService
│   ├── util/         ← DatabaseConnection (JDBC)
│   └── server/
│       └── Main.java ← Entry point — starts the web server (replaces Tomcat)
├── frontend/          ← HTML, CSS, JS (served directly by Main.java)
├── database/
│   └── schema.sql     ← Run this in MySQL first
├── lib/                ← Put mysql-connector-j-*.jar here
├── run.sh              ← Mac/Linux: compile + run in one command
├── run.bat             ← Windows: compile + run in one command
└── .vscode/             ← Pre-configured launch settings
```

---

## STEP-BY-STEP: How to Run in VS Code

### Step 1 — Install VS Code Extensions

Open VS Code → Extensions (Ctrl+Shift+X) → search and install:
- **"Extension Pack for Java"** (by Microsoft) — this gives you Java IntelliSense, debugging, and Run buttons.

### Step 2 — Install MySQL & Create the Database

If MySQL isn't installed yet, install MySQL Community Server, then:

```bash
mysql -u root -p < database/schema.sql
```

This creates the `event_management_db` database with sample data.

### Step 3 — Set Your MySQL Password

Open `src/com/eventmanagement/util/DatabaseConnection.java` in VS Code and edit:

```java
private static final String DB_PASSWORD = "your_actual_mysql_password";
```

### Step 4 — Download the MySQL JDBC Driver

Download **mysql-connector-j-8.x.x.jar** from:
https://dev.mysql.com/downloads/connector/j/

Place the `.jar` file inside the `lib/` folder of this project:
```
EventManagementSystem-VSCode/lib/mysql-connector-j-8.x.x.jar
```

### Step 5 — Open the Project Folder in VS Code

`File → Open Folder` → select `EventManagementSystem-VSCode`.

Wait a few seconds — VS Code's Java extension will auto-detect `src/` as the
source folder (already configured in `.vscode/settings.json`).

### Step 6 — Run It

You have **3 ways** to run — pick whichever is easiest:

#### ▶ Option A: Terminal (simplest, works everywhere)
Open VS Code's integrated terminal (`` Ctrl+` ``) and run:

**Mac/Linux:**
```bash
./run.sh
```

**Windows:**
```bash
run.bat
```

#### ▶ Option B: VS Code "Run" button
1. Open `src/com/eventmanagement/server/Main.java`
2. Click the **▶ Run** button that appears above the `main` method
   (requires the MySQL jar to also be added as a referenced library —
   already configured via `.vscode/settings.json`)

#### ▶ Option C: Debug panel
Press `F5` — VS Code will use the pre-configured `.vscode/launch.json`.

### Step 7 — Open the App in Your Browser

Once you see this in the terminal:
```
EventHub server started!
Open in browser: http://localhost:8080/pages/index.html
```

Open that URL in your browser. Done! 🎉

---

## Demo Credentials

| Role  | Email | Password |
|-------|-------|----------|
| Admin | admin@events.com | admin123 |
| User  | alice@example.com | password123 |

---

## Troubleshooting

**"package com.sun.net.httpserver does not exist"**
→ You're likely on a stripped-down JRE. Install a full **JDK** (not just JRE) — Java 11 or 17 from https://adoptium.net

**"Communications link failure" / "Access denied for user"**
→ MySQL isn't running, or the password in `DatabaseConnection.java` is wrong.

**"ClassNotFoundException: com.mysql.cj.jdbc.Driver"**
→ The MySQL jar isn't in `lib/`, or your `javac`/`java` command didn't include `-cp "lib/*"`.

**Port 8080 already in use**
→ Edit `private static final int PORT = 8080;` in `Main.java` to e.g. `8081`.

**Blank page / 404 in browser**
→ Make sure you're running the server from the project's root folder (where the `frontend/` folder lives), not from inside `src/`.

---

## What Changed vs. the Tomcat/Servlet Version

| Tomcat Version | VS Code Version |
|---|---|
| `UserServlet`, `EventServlet`, `BookingServlet` (3 files) | All merged into one `Main.java` using `HttpServer` |
| Needs `web.xml`, WAR packaging | No XML, no WAR — just `.java` files |
| Needs Tomcat installed | Needs only JDK |
| Frontend served via Tomcat's webapps folder | Frontend served directly by `Main.java` from `frontend/` |

The **Model** (`User`, `Admin`, `Event`, `Booking`) and **Service** layers
(`UserService`, `EventService`, `BookingService`) are **100% unchanged** —
all OOP concepts (Encapsulation, Inheritance, Polymorphism, Abstraction)
remain exactly as before.
