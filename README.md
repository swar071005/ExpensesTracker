# Expense Tracker Web Application

A full-stack web application built using **Java, Spring Boot, MySQL, HTML, CSS, and JavaScript** to help users manage their income and expenses, track transactions, and monitor their financial balance.

## Project Overview

Expense Tracker provides a simple interface for managing personal finances. Users can create an account, log in, record their income and expenses, and view their financial information through a dashboard.

The application follows a client-server architecture, where the frontend communicates with the Spring Boot backend through REST APIs, and the backend interacts with a MySQL database.

## Features

- **User Registration:** Create a new user account.
- **User Login:** Access the application using registered credentials.
- **Dashboard:** View income, expenses, and available balance.
- **Income Management:** Add and manage income records.
- **Expense Management:** Record and manage expenses.
- **Transaction Management:** View financial transaction records.
- **Database Integration:** Store and retrieve application data using MySQL.
- **Responsive Interface:** User-friendly web interface.

## Technology Stack

| Component | Technologies |
|---|---|
| Frontend | HTML5, CSS3, JavaScript |
| Backend | Java, Spring Boot |
| Database | MySQL |
| API Communication | REST APIs, JSON |
| Build Tool | Maven |
| Version Control | Git, GitHub |
| Frontend Hosting | GitHub Pages |
| Backend Hosting | Render |
| Database Hosting | Enzonic |

## System Architecture

```text
                 USER
                   |
                   v
          FRONTEND (CLIENT)
          HTML, CSS, JavaScript
          Hosted on GitHub Pages
                   |
                   | HTTP / REST API
                   v
          BACKEND (SERVER)
          Java + Spring Boot
          Hosted on Render
                   |
                   v
             MYSQL DATABASE
                Enzonic
                   |
                   v
          Data Storage & Retrieval
```

## Application Workflow

1. The user opens the Expense Tracker website.
2. The frontend displays the login or registration interface.
3. JavaScript sends HTTP requests to the Spring Boot backend.
4. The backend processes the requests and performs the required validations.
5. The backend communicates with the MySQL database.
6. The database stores or retrieves the requested information.
7. The backend returns a response to the frontend.
8. The frontend updates the dashboard and displays the result.

## Project Structure

The project is divided into frontend and backend components.

```text
ExpenseTracker/
│
├── frontend/
│   ├── index.html
│   ├── dashboard.html
│   ├── login.html
│   ├── register.html
│   ├── css/
│   └── js/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── ...
│   │   │   └── resources/
│   │   └── test/
│   └── pom.xml
│
└── README.md
```

*Note: This is an illustrative structure. Adjust folder and file names to match the actual repository.*

## Installation and Setup

### Prerequisites

Install the following:

- Java JDK 21
- Maven
- MySQL
- Git
- Visual Studio Code or IntelliJ IDEA

### 1. Clone the Repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
cd ExpenseTracker
```

### 2. Configure the Database

Create a MySQL database and configure the backend database connection.

Example configuration:

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

Set the corresponding environment variables with your actual database connection details. Never commit database credentials to GitHub.

### 3. Run the Backend

Navigate to the backend directory:

```bash
cd backend
```

Build the project:

```bash
mvn clean install
```

Run the application:

```bash
mvn spring-boot:run
```

The backend will start on the configured application port.

### 4. Run the Frontend

Open the frontend HTML entry page using a browser or a local development server.

Ensure that the frontend API configuration points to your running backend.

## Deployment

The application is deployed using separate hosting services:

| Component | Platform |
|---|---|
| Frontend | GitHub Pages |
| Backend | Render |
| Database | Enzonic (MySQL) |

**Live Application:** [https://swar071005.github.io/ExpensesTracker/]

**Backend Service:** [https://expensestracker-ss4i.onrender.com]

## Learning Outcomes

Through this project, I gained practical experience in:

- Full-stack web application development.
- Java and Spring Boot backend development.
- REST API integration and HTTP communication.
- MySQL database connectivity and data management.
- Frontend and backend integration.
- Application deployment using cloud hosting platforms.
- Debugging and resolving deployment and connectivity issues.

## Troubleshooting: Render 502 Bad Gateway

The ExpenseTracker backend is deployed on Render using the Free Instance plan. Due to inactivity, Render may automatically spin down the backend service. When someone accesses the application again, the service needs time to restart.

### Steps to Fix 502 Bad Gateway

Follow these steps if the application displays `502 Bad Gateway` or `Failed to fetch`.

**Step 1: Wait for the Backend to Wake Up**
- Open the ExpenseTracker website.
- Wait for 60–90 seconds.
- Refresh the page.
- Try logging in again.

**Step 2: Check Render Logs**
1. Open the [Render Dashboard](https://dashboard.render.com/web/srv-dcof9o4ipgvc73fa5g3g).
2. Select the ExpenseTracker backend service.
3. Navigate to **Logs**.
4. Check for startup messages or errors.

Look for messages such as:
- `Starting ExpenseTrackerApplication`
- `Started ExpenseTrackerApplication`
- `ERROR`
- `Exception`

**Step 3: Check Render Events**
1. Open the Render service dashboard.
2. Navigate to **Events**.
3. Check whether the service has stopped, restarted, or encountered a deployment failure.

**Step 4: Manually Redeploy the Backend**

If the backend is still unavailable:

1. Open the Render Dashboard.
2. Select the ExpenseTracker service.
3. Click **Manual Deploy**.
4. Select **Deploy latest commit**.
5. Wait until the deployment status becomes **Live**.

**Step 5: Test the Application**
1. Open the ExpenseTracker frontend.
2. Log in using your account.
3. Open the Wallet page.
4. Verify that the dashboard, wallet balance, and transaction history load correctly.

### Understanding Common Errors

| Error | Meaning | What to Do |
|---|---|---|
| 502 Bad Gateway | Backend is unavailable | Wait and check Render logs |
| 403 Forbidden | Authentication required or access denied | Log in through the frontend |
| Failed to fetch | Frontend could not communicate with backend | Check backend availability |
| 500 Internal Server Error | Backend encountered an application error | Inspect Render logs |

### Important Notes

- Render Free instances can spin down after inactivity.
- Initial requests after inactivity may take 50 seconds or more.
- A successful deployment does not always mean the application is currently responding.
- Do not modify database credentials, Dockerfile, or JWT configuration without identifying the actual cause.
- Manual deployment should be used when waiting and checking the service does not resolve the issue.

### Useful Links

- **Live Application:** https://swar071005.github.io/ExpensesTracker/
- **Backend API:** https://expensestracker-ss4i.onrender.com
- **Render Dashboard:** https://dashboard.render.com/web/srv-dcof9o4ipgvc73fa5g3g
- **GitHub Repository:** https://github.com/swar071005/ExpensesTracker

---

**Note:** This troubleshooting guide is based on the Render Free Instance deployment configuration of ExpenseTracker.

## Future Enhancements

- Expense category-wise analytics.
- Monthly and yearly financial reports.
- Graphical representation of income and expenses.
- Export transactions to CSV or PDF.
- Improved authentication and security.
- Budget planning and spending limits.

## Author

**Swar Sawalkar**

---

*Developed as a full-stack web development project to gain practical experience in Java, Spring Boot, database integration, and web application deployment.*
