# Installing Maven on Windows

## Option 1: Install Maven Manually (Recommended)

### Step 1: Download Maven
1. Go to: https://maven.apache.org/download.cgi
2. Download: **apache-maven-3.9.x-bin.zip** (latest version)
3. Extract the ZIP file to: `C:\Program Files\Apache\maven`
   - Example: `C:\Program Files\Apache\maven\apache-maven-3.9.6`

### Step 2: Set Environment Variables
1. **Open System Properties:**
   - Press `Win + R`
   - Type: `sysdm.cpl` and press Enter
   - Click "Environment Variables" button

2. **Add Maven to PATH:**
   - Under "System variables", find `Path` and click "Edit"
   - Click "New" and add: `C:\Program Files\Apache\maven\apache-maven-3.9.6\bin`
   - Click "OK" on all dialogs

3. **Create MAVEN_HOME variable (optional but recommended):**
   - Under "System variables", click "New"
   - Variable name: `MAVEN_HOME`
   - Variable value: `C:\Program Files\Apache\maven\apache-maven-3.9.6`
   - Click "OK"

### Step 3: Verify Installation
1. **Close and reopen PowerShell** (important!)
2. Run:
   ```powershell
   mvn -version
   ```
3. You should see Maven version information

---

## Option 2: Install Using Chocolatey (Easier)

If you have Chocolatey installed:

```powershell
choco install maven
```

Then close and reopen PowerShell.

---

## Option 3: Use IntelliJ IDEA or Eclipse IDE

If you prefer using an IDE:

### IntelliJ IDEA:
1. Open the `car-rental-backend` folder in IntelliJ
2. IntelliJ will detect it's a Maven project
3. Click "Run" → "Run 'CarRentalApplication'"

### Eclipse:
1. Open Eclipse
2. File → Import → Maven → Existing Maven Projects
3. Select `car-rental-backend` folder
4. Right-click project → Run As → Spring Boot App

---

## Quick Test After Installation

Once Maven is installed:

```powershell
cd car-rental-backend
mvn clean install
mvn spring-boot:run
```

---

## Troubleshooting

**"mvn is not recognized" after installation:**
- Close and reopen PowerShell/Command Prompt
- Verify PATH: `echo $env:Path` (PowerShell) or `echo %PATH%` (CMD)
- Make sure the Maven bin folder is in PATH

**Java version issues:**
- Maven requires Java. You have Java 21 installed ✅
- If issues persist, set JAVA_HOME:
  - Variable: `JAVA_HOME`
  - Value: `C:\Program Files\Java\jdk-21` (or your Java path)
