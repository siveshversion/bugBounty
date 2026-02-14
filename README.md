# Bug Bounty Training Application (Vulnerable Web App)

Welcome to the **Bug Bounty Training Application**! This project is designed specifically for learning and practicing web application security testing. It contains intentionally vulnerable code to demonstrate common security flaws like SQL Injection (SQLi), Cross-Site Scripting (XSS), and Broken Access Control.

## 🚀 Project Overview

This is a **Spring Boot** web application. It simulates a real-world scenario where developers might make mistakes that lead to security vulnerabilities. Your goal is to find exploit, and understand these vulnerabilities.

### Key Features:
- **User Authentication**: Login/Logout functionality.
- **Vulnerable Endpoints**: Specific pages designed to be exploitable.
- **Database Integration**: Real database interaction using H2 and JPA.

---

## 🛠️ Technology Stack

Here is a breakdown of the technologies used in this project, explained for beginners:

### 1. Backend: Java + Spring Boot
- **Language**: **Java 17**
- **Framework**: **Spring Boot 3.2.2**
  - Spring Boot makes it easy to create stand-alone, production-grade Spring based Applications that you can "just run".
  - It handles the server setup (Tomcat is embedded), configuration, and dependency management automatically.

### 2. Frontend: Thymeleaf
- **Technology**: **Thymeleaf**
- **Type**: **Server-Side Rendering (SSR)**
  - Unlike modern Single Page Apps (React/Angular) where the browser renders the HTML, here the **Server** (Java) constructs the HTML page and sends the full page to the browser.
  - The HTML files are located in `src/main/resources/templates`.

### 3. Database: H2 Database
- **Type**: **In-Memory Relational Database**
- **Description**:
  - The database lives in the computer's memory (RAM).
  - **Important**: When you stop the application, **all data is lost**. Every time you restart the app, it starts with a clean slate.
  - It is very fast and great for testing and development.
- **JPA (Java Persistence API)**: Used to interact with the database using Java objects instead of writing raw SQL queries (though we might use raw SQL to demonstrate SQL injection!).

### 4. Build Tool: Maven
- **Tool**: **Maven 3.x**
- **Function**: Manages project dependencies (all the libraries we use, like Spring Boot, H2, Thymeleaf) and builds the project.
- The configuration file is `pom.xml`.

---

## 🏗️ System Architecture

The application follows the classic **MVC (Model-View-Controller)** architectural pattern:

1.  **Request**: You (the User) click a link or submit a form in your **Browser**.
2.  **Controller**: The request hits a **Java Controller** (e.g., `VulnerableController.java`).
    - The Controller decides what to do with the request.
3.  **Service/Repository**: The Controller might ask the **Service Layer** or **Repository** to get data from the **Database (H2)**.
4.  **Model**: The data retrieved is put into a "Model" object.
5.  **View**: The Controller selects a **View** (a Thymeleaf template, e.g., `sqli.html`).
6.  **Response**: The Thymeleaf engine combines the **View** (HTML template) with the **Model** (Data) to generate the final HTML page, which is sent back to your **Browser**.

---

## 🏃‍♂️ How to Run the Application

### Prerequisites
- **Java 17** or higher installed. (Run `java -version` to check)
- **Maven** installed. (Run `mvn -v` to check)

### Steps
1.  **Open a Terminal** (Command Prompt or PowerShell) in the project folder.
2.  **Run the Application**:
    ```bash
    mvn spring-boot:run
    ```
    *Wait for the logs to show "Started BugBountyApplication in ... seconds".*

3.  **Access the App**:
    - Open your browser and go to: [http://localhost:8080](http://localhost:8080)

### Accessing the Database Console
Since we are using H2, you can view the database contents directly:
- **URL**: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
- **Driver Class**: `org.h2.Driver`
- **JDBC URL**: `jdbc:h2:mem:bugbounty`
- **User Name**: `sa`
- **Password**: `password`

---

## ⚠️ Disclaimer
This application is **intentionally vulnerable**.
- **DO NOT** run this application on a public server or exposed network.
- **DO NOT** use code from this project in a real production application.
- Use this only for educational purposes on your local machine.
