# Quick Maven Installation for Windows

## 🚀 Fastest Method: Using Chocolatey

### Step 1: Install Chocolatey (if not installed)

Open PowerShell as **Administrator** and run:

```powershell
Set-ExecutionPolicy Bypass -Scope Process -Force; [System.Net.ServicePointManager]::SecurityProtocol = [System.Net.ServicePointManager]::SecurityProtocol -bor 3072; iex ((New-Object System.Net.WebClient).DownloadString('https://community.chocolatey.org/install.ps1'))
```

### Step 2: Install Maven

```powershell
choco install maven
```

### Step 3: Close and Reopen PowerShell

**Important:** Close your current PowerShell window and open a new one.

### Step 4: Verify Installation

```powershell
mvn -version
```

You should see something like:
```
Apache Maven 3.9.x
Maven home: C:\ProgramData\chocolatey\lib\maven\...
Java version: 21.0.9
```

### Step 5: Run Spring Boot

```powershell
cd C:\Users\HP\OneDrive\Documents\mobile\car-rental-backend
mvn spring-boot:run
```

---

## 📥 Manual Installation (Alternative)

If you prefer manual installation:

### Step 1: Download Maven
1. Visit: https://maven.apache.org/download.cgi
2. Download: **apache-maven-3.9.6-bin.zip** (or latest)

### Step 2: Extract
1. Extract to: `C:\Program Files\Apache\maven\`
2. You should have: `C:\Program Files\Apache\maven\apache-maven-3.9.6\`

### Step 3: Add to PATH
1. Press `Win + X` → **System** → **Advanced system settings**
2. Click **Environment Variables**
3. Under **System variables**, find **Path** → Click **Edit**
4. Click **New** → Add: `C:\Program Files\Apache\maven\apache-maven-3.9.6\bin`
5. Click **OK** on all dialogs

### Step 4: Restart PowerShell
Close and reopen PowerShell, then test:
```powershell
mvn -version
```

---

## ✅ After Installation

Once Maven is installed, you can run:

```powershell
cd C:\Users\HP\OneDrive\Documents\mobile\car-rental-backend
mvn clean install
mvn spring-boot:run
```

The application will start on: **http://localhost:8080**

---

## 🆘 Still Having Issues?

**Option 1: Use IntelliJ IDEA** (No Maven needed)
- Download: https://www.jetbrains.com/idea/download/
- Open `car-rental-backend` folder
- Click Run ▶️

**Option 2: Use Eclipse**
- Download: https://www.eclipse.org/downloads/
- Import as Maven project
- Run as Spring Boot App

See `RUN_WITHOUT_MAVEN.md` for more IDE options.
