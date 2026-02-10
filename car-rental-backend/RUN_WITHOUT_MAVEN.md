# Running Spring Boot Without Maven (Alternative Methods)

If you can't install Maven right now, here are alternatives:

## Option 1: Use IntelliJ IDEA (Easiest)

1. **Download IntelliJ IDEA Community** (Free):
   - https://www.jetbrains.com/idea/download/

2. **Open the project:**
   - File → Open → Select `car-rental-backend` folder
   - IntelliJ will detect it's a Maven project automatically

3. **Wait for Maven to sync:**
   - IntelliJ will download dependencies automatically
   - Look for "Maven projects need to be imported" notification

4. **Run the application:**
   - Find `CarRentalApplication.java` in `src/main/java/com/carrental/`
   - Right-click → "Run 'CarRentalApplication'"
   - Or click the green play button ▶️

## Option 2: Use Eclipse IDE

1. **Download Eclipse IDE for Enterprise Java** (Free):
   - https://www.eclipse.org/downloads/

2. **Import the project:**
   - File → Import → Maven → Existing Maven Projects
   - Browse to `car-rental-backend` folder
   - Click Finish

3. **Run the application:**
   - Right-click project → Run As → Spring Boot App

## Option 3: Use Visual Studio Code

1. **Install VS Code extensions:**
   - Extension Pack for Java
   - Spring Boot Extension Pack

2. **Open the project:**
   - File → Open Folder → Select `car-rental-backend`

3. **Run:**
   - Press `F5` or click Run button
   - Select "Java" as environment

## Option 4: Download Pre-built JAR (Advanced)

If you have access to another computer with Maven:

1. Build the JAR on that computer:
   ```bash
   mvn clean package
   ```

2. Copy the JAR file from `target/car-rental-backend-1.0.0.jar`

3. Run on your computer:
   ```bash
   java -jar car-rental-backend-1.0.0.jar
   ```

## Recommended: Install Maven

The easiest long-term solution is to install Maven. See `INSTALL_MAVEN_WINDOWS.md` for instructions.

---

**Quick Maven Installation (Chocolatey):**
```powershell
# Install Chocolatey first (if not installed)
Set-ExecutionPolicy Bypass -Scope Process -Force; [System.Net.ServicePointManager]::SecurityProtocol = [System.Net.ServicePointManager]::SecurityProtocol -bor 3072; iex ((New-Object System.Net.WebClient).DownloadString('https://community.chocolatey.org/install.ps1'))

# Then install Maven
choco install maven
```
