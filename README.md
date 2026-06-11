# Secure File Backup & Sharing System

A simple full-stack project made with Java Spring Boot, MySQL, HTML, CSS, and vanilla JavaScript.

The project is kept practical and beginner-friendly. It has signup, login, file upload, file listing, download, delete, and a simple backup copy feature.

## Tech Stack

- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring Security
- MySQL
- HTML, CSS, JavaScript

## Folder Structure

```text
Secure File Backup & Sharing System
|-- database
|   `-- schema.sql
|-- src
|   `-- main
|       |-- java
|       |   `-- com
|       |       `-- securebackup
|       |           |-- config
|       |           |-- controller
|       |           |-- dto
|       |           |-- entity
|       |           |-- repository
|       |           `-- service
|       `-- resources
|           |-- application.properties
|           `-- static
|               |-- css
|               |-- js
|               |-- login.html
|               |-- signup.html
|               `-- dashboard.html
|-- uploads
|-- backups
|-- pom.xml
`-- README.md
```

## Database Setup

1. Open MySQL.
2. Run the SQL file:

```sql
source database/schema.sql;
```

You can also copy the SQL from `database/schema.sql` and run it manually.

## Application Setup

Create a `.env` file in the project root and add your MySQL password:

```text
DB_PASSWORD=your_mysql_password
```

You can copy `.env.example` and rename it to `.env`.

If your MySQL username is different, update this line in `src/main/resources/application.properties`:

```properties
spring.datasource.username=root
```

## Run the Project

From the project folder, run:

```bash
.\run.bat
```

Then open:

```text
http://localhost:8080/login.html
```

## Main Pages

- `login.html` - user login
- `signup.html` - user registration
- `dashboard.html` - upload, view, download, and delete files

## API Endpoints

| Method | URL | Use |
| --- | --- | --- |
| POST | `/api/auth/signup` | Create new user |
| POST | `/api/auth/login` | Login and get token |
| POST | `/api/files/upload` | Upload file |
| GET | `/api/files` | Get logged-in user's files |
| GET | `/api/files/download/{id}` | Download file |
| DELETE | `/api/files/{id}` | Delete file |

For file APIs, pass the token in request header:

```text
Authorization: Bearer your_token_here
```

## How It Works

### Signup

The user enters username and password. The backend checks if the username already exists. If not, the password is encrypted using BCrypt and saved in the `users` table.

### Login

The backend checks the username and password. If both are correct, it creates a simple temporary token. The frontend stores this token in `localStorage`.

This token is simple and stored in server memory. If the server restarts, the user needs to login again. This keeps the project easy to understand for a fresher-level implementation.

### File Upload

The user selects a file on the dashboard. The backend saves the file in the `uploads` folder. It also copies the same file into the `backups` folder.

The database stores:

- file id
- original filename
- saved file path
- user id

### File List

The dashboard calls the backend and shows only the files uploaded by the logged-in user.

### Download

When the user clicks Download, the backend checks if the file belongs to that user and then sends the file.

### Delete

When the user clicks Delete, the backend removes the file from `uploads`, removes the backup copy from `backups`, and deletes the database record.

## Important Classes

- `User` - represents the `users` table
- `StoredFile` - represents the `files` table
- `UserRepository` - database work for users
- `StoredFileRepository` - database work for files
- `AuthService` - signup, login, token checking
- `FileService` - upload, backup, list, download, delete logic
- `AuthController` - authentication APIs
- `FileController` - file APIs
- `SecurityConfig` - BCrypt password encoder and basic Spring Security setup

## Interview Explanation

This project has a simple separation of layers:

- Controller handles HTTP requests
- Service contains business logic
- Repository talks to the database
- Entity represents database tables
- Frontend calls APIs using Fetch API

The file security is handled by checking the logged-in user before listing, downloading, or deleting files. One user cannot access another user's file through the API.

## Notes

- This is a learning project, so the token system is intentionally simple.
- For a real production project, JWT or database-backed sessions can be used.
- Uploaded files are not pushed to Git because they are ignored in `.gitignore`.
- Do not publish your `.env` file because it contains your local MySQL password.
