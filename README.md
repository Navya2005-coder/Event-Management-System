# EventHub – Event Management System

**EventHub** is a Java-based Event Management System designed to simplify event organization, management, and booking. The application provides separate functionalities for administrators and users, allowing administrators to manage events while users can explore available events and make bookings.

The project is built using **Core Java, JDBC, MySQL, HTML, CSS, and JavaScript**. It uses Java's built-in `HttpServer` to handle HTTP requests, so no external server such as Apache Tomcat is required.

## 🚀 Features

### Admin Module
- Admin login and authentication.
- Add, update, and delete events.
- View and manage available events.
- Manage user bookings.

### User Module
- User registration and login.
- Browse available events.
- View event details.
- Book events.
- Manage booking information.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Backend development |
| JDBC | Database connectivity |
| MySQL | Database management |
| HTML | Frontend structure |
| CSS | Frontend styling |
| JavaScript | Client-side functionality |
| VS Code | Development environment |
| Java HttpServer | HTTP server |

## 📂 Project Structure

```text
EventManagementSystem-VSCode/
│
├── src/
│   └── com/eventmanagement/
│       ├── model/
│       │   ├── User.java
│       │   ├── Admin.java
│       │   ├── Event.java
│       │   ├── Booking.java
│       │   └── Person.java
│       │
│       ├── service/
│       │   ├── UserService.java
│       │   ├── EventService.java
│       │   └── BookingService.java
│       │
│       ├── util/
│       │   └── DatabaseConnection.java
│       │
│       └── server/
│           └── Main.java
│
├── frontend/
│   ├── pages/
│   ├── css/
│   └── js/
│
├── database/
│   └── schema.sql
│
├── lib/
│   └── mysql-connector-j.jar
│
├── .vscode/
├── run.sh
└── run.bat
```

## ⚙️ Prerequisites

Before running the project, install:

1. Java JDK 11 or above.
2. Visual Studio Code.
3. Extension Pack for Java (Microsoft).
4. MySQL Community Server.
5. MySQL Connector/J.

## 💻 Installation and Setup

### Step 1: Clone the Repository

```bash
git clone https://github.com/Navya2005-coder/Event-Management-System.git
```

Navigate to the project folder:

```bash
cd Event-Management-System
```

### Step 2: Configure MySQL Database

Start your MySQL server and execute the SQL schema:

```bash
mysql -u root -p < database/schema.sql
```

This creates the `event_management_db` database and initializes the required tables and sample data.

### Step 3: Configure Database Credentials

Open:

```text
src/com/eventmanagement/util/DatabaseConnection.java
```

Update your MySQL credentials:

```java
private static final String DB_PASSWORD = "your_actual_mysql_password";
```

### Step 4: Add MySQL JDBC Driver

Download MySQL Connector/J:

https://dev.mysql.com/downloads/connector/j/

Place the downloaded JAR file inside the `lib` directory.

### Step 5: Open in Visual Studio Code

1. Open Visual Studio Code.
2. Select **File → Open Folder**.
3. Choose the cloned project folder.
4. Wait for the Java extensions to initialize.

### Step 6: Run the Application

**Windows:**

```bash
run.bat
```

**Mac/Linux:**

```bash
./run.sh
```

Alternatively, open `Main.java` and use the Run button in VS Code.

### Step 7: Access the Application

After successfully starting the server, open:

```text
http://localhost:8080/pages/index.html
```

## 🔐 Demo Login Credentials

| Role | Email | Password |
|---|---|---|
| Admin | admin@events.com | admin123 |
| User | alice@example.com | password123 |

*Note: These are sample credentials. Actual login availability depends on the database initialization.*

## 🧠 Object-Oriented Programming Concepts

The project demonstrates important OOP concepts:

- **Encapsulation:** Data and methods are organized within classes.
- **Inheritance:** Common properties and behaviors are shared through parent and child classes.
- **Polymorphism:** Methods can support different implementations.
- **Abstraction:** Implementation details are separated from essential functionality.

## 🗄️ Database

MySQL is used to store and manage application data, including:

- User information.
- Administrator information.
- Event details.
- Booking information.

JDBC provides connectivity between the Java application and the MySQL database.

## ⚡ Troubleshooting

| Error | Solution |
|---|---|
| MySQL connection failure | Check whether MySQL is running and verify credentials. |
| JDBC Driver not found | Ensure MySQL Connector/J is inside the `lib` folder. |
| Port 8080 already in use | Change the port number in `Main.java`. |
| Page not found | Run the application from the project root directory. |
| HttpServer package not found | Install a full JDK instead of a JRE. |

## 🎯 Project Objective

The main objective of EventHub is to develop a simple and efficient event management application using Java and database connectivity. It provides practical experience with Java programming, object-oriented design, JDBC, MySQL, and frontend development.

## 👩‍💻 Author

**Navya Sri Muthyala**

- GitHub: https://github.com/Navya2005-coder

## 📜 License

This project is developed for educational and academic purposes.
