# Library Management System

A Java application to manage books, users, loans, and library services.

## Security Configuration

**IMPORTANT**: This application requires email credentials to send notifications. For security reasons, credentials should NOT be hardcoded in the source code.

### Setting Up Email Credentials

#### Option 1: Environment Variables (Recommended)

Set the following environment variables before running the application:

**On Linux/Mac:**
```bash
export LIBRARY_EMAIL=your-email@gmail.com
export LIBRARY_EMAIL_PASSWORD=your-app-password
```

**On Windows (PowerShell):**
```powershell
$env:LIBRARY_EMAIL="your-email@gmail.com"
$env:LIBRARY_EMAIL_PASSWORD="your-app-password"
```

**On Windows (Command Prompt):**
```cmd
set LIBRARY_EMAIL=your-email@gmail.com
set LIBRARY_EMAIL_PASSWORD=your-app-password
```

#### Option 2: System Properties

You can also pass credentials as system properties:

```bash
java -Dlibrary.email=your-email@gmail.com -Dlibrary.email.password=your-app-password -cp target/classes com.example.librarymanagementsystem.LibraryMenu
```

### Gmail App Password Setup

If using Gmail, you need to create an App Password:

1. Go to your Google Account settings
2. Enable 2-Step Verification
3. Go to App Passwords
4. Generate a new app password for "Mail"
5. Use this app password (not your regular Gmail password)

## Running the Application

```bash
mvn compile exec:java -Dexec.mainClass="com.example.librarymanagementsystem.LibraryMenu"
```

Or:

```bash
java -cp target/classes com.example.librarymanagementsystem.LibraryMenu
```

## Default Login Credentials

- Username: `hods`
- Password: `123`

## Security Notes

- Never commit credentials to version control
- Use environment variables or secure configuration management in production
- Rotate passwords regularly
- Consider using a secrets management service for production deployments

