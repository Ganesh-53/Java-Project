# 🚀 INSTRUCTIONS TO RUN THE HEALTHCARE MANAGEMENT SYSTEM

## ⚠️ CRITICAL: Docker Desktop Must Be Running!

**Current Status**: Docker Desktop is NOT running on your system.

---

## 📋 STEP-BY-STEP INSTRUCTIONS

### STEP 1: Start Docker Desktop (REQUIRED)

1. **Find Docker Desktop**:
   - Look for "Docker Desktop" in your Windows Start Menu
   - Or search for "Docker" in Windows search bar

2. **Launch Docker Desktop**:
   - Double-click to open Docker Desktop
   - Wait for it to fully start (this may take 1-2 minutes)

3. **Verify Docker is Running**:
   - Look for the Docker whale icon in your system tray (bottom-right corner)
   - The icon should be steady (not animated)
   - You may see a notification "Docker Desktop is running"

4. **Test Docker**:
   - Open a new terminal/PowerShell window
   - Run: `docker --version`
   - You should see: `Docker version 29.0.1, build eedd969`
   - Run: `docker ps`
   - You should see a table (even if empty) - NOT an error

---

### STEP 2: Start the Application

Once Docker Desktop is running, you have 2 options:

#### **Option A: Using the Batch Script (Easiest)**

1. Navigate to the project folder: `D:\Java Project`
2. Double-click `start.bat`
3. A terminal window will open and show the startup process
4. Wait for the build to complete (5-10 minutes first time)

#### **Option B: Using Command Line**

1. Open PowerShell or Command Prompt
2. Navigate to project folder:
   ```bash
   cd "D:\Java Project"
   ```
3. Run the command:
   ```bash
   docker-compose up --build -d
   ```
4. Wait for the build to complete

---

### STEP 3: Monitor the Startup

**Watch the logs** to see progress:

```bash
docker-compose logs -f
```

Or double-click `logs.bat`

**Check container status**:

```bash
docker-compose ps
```

You should see 3 services running:
- `healthcare-postgres` - Database
- `healthcare-backend` - Spring Boot API
- `healthcare-frontend` - React UI

All should show status: `Up`

---

### STEP 4: Access the Application

Once all services are running (wait 2-3 minutes after build completes):

**Open your web browser and go to**:
- **Frontend**: http://localhost:3000
- **Backend API**: http://localhost:8080/api
- **API Documentation**: http://localhost:8080/swagger-ui.html
- **Health Check**: http://localhost:8080/actuator/health

---

### STEP 5: Login and Test

Use these credentials to login:

| Role | Email | Password |
|------|-------|----------|
| **Admin** | admin@example.com | AdminPass123 |
| **Doctor** | doctor1@example.com | DoctorPass123 |
| **Patient** | patient1@example.com | PatientPass123 |

**Test the workflows**:
1. Login as Patient → Book an appointment
2. Login as Doctor → View appointments → Update status
3. Login as Admin → View analytics and user management

---

## 🛠️ TROUBLESHOOTING

### Problem: "Docker Desktop is unable to start"

**Solutions**:
1. **Restart your computer** - This often fixes Docker issues
2. **Check Windows Features**:
   - Open "Turn Windows features on or off"
   - Enable: "Hyper-V" and "Windows Subsystem for Linux"
   - Restart computer
3. **Update WSL 2**:
   - Open PowerShell as Administrator
   - Run: `wsl --update`
4. **Reinstall Docker Desktop**:
   - Download from: https://www.docker.com/products/docker-desktop
   - Uninstall current version
   - Install fresh copy

### Problem: "Port already in use"

**Solution**:
```bash
# Stop all containers
docker-compose down

# Find what's using the port
netstat -ano | findstr :8080
netstat -ano | findstr :3000
netstat -ano | findstr :5432

# Kill the process (replace <PID> with actual number)
taskkill /PID <PID> /F
```

### Problem: "Build fails" or "Container won't start"

**Solution**:
```bash
# Clean everything and start fresh
docker-compose down -v
docker system prune -a
docker-compose up --build -d
```

### Problem: "Can't access http://localhost:3000"

**Solutions**:
1. Wait 2-3 minutes after containers start
2. Check if all containers are running: `docker-compose ps`
3. Check frontend logs: `docker-compose logs frontend`
4. Try accessing backend first: http://localhost:8080/actuator/health

### Problem: "Database connection error"

**Solution**:
```bash
# Reset database
docker-compose down -v
docker-compose up -d postgres
# Wait 30 seconds
docker-compose up -d backend frontend
```

---

## 📊 WHAT HAPPENS DURING STARTUP

### First Time (5-10 minutes):
1. **Downloads base images** (Maven, Node, PostgreSQL, Nginx)
2. **Backend build**:
   - Downloads Java dependencies
   - Compiles Spring Boot application
   - Runs Flyway migrations
3. **Frontend build**:
   - Downloads Node modules
   - Builds React application
   - Creates production bundle
4. **Database setup**:
   - Creates tables
   - Inserts seed data (5 users, sample appointments)

### Subsequent Starts (30-60 seconds):
- Uses cached images
- Just starts the containers
- Much faster!

---

## 🧪 RUNNING TESTS

### Backend Tests (6 unit tests + 1 integration test)

**Option 1: Inside Docker**
```bash
docker-compose run backend mvn test
```

**Option 2: Local (requires Maven)**
```bash
cd backend
mvn test
```

### Frontend Tests (3 component tests)

**Option 1: Inside Docker**
```bash
docker-compose run frontend npm test
```

**Option 2: Local (requires Node.js)**
```bash
cd frontend
npm install
npm test
```

---

## 📁 USEFUL COMMANDS

```bash
# Start services
docker-compose up -d

# Stop services
docker-compose down

# Restart services
docker-compose restart

# View all logs
docker-compose logs -f

# View specific service logs
docker-compose logs -f backend
docker-compose logs -f frontend
docker-compose logs -f postgres

# Check running containers
docker-compose ps

# Execute command in container
docker-compose exec backend bash
docker-compose exec postgres psql -U healthcare_user -d healthcare_db

# Remove everything (including data)
docker-compose down -v

# Rebuild specific service
docker-compose up --build backend
```

---

## ✅ VERIFICATION CHECKLIST

Before considering the application "running", verify:

- [ ] Docker Desktop is running (check system tray icon)
- [ ] Ran `docker-compose up --build -d`
- [ ] All 3 containers show "Up" status: `docker-compose ps`
- [ ] Backend health check works: http://localhost:8080/actuator/health
- [ ] Frontend loads: http://localhost:3000
- [ ] Can login with: patient1@example.com / PatientPass123
- [ ] Can see patient dashboard
- [ ] Can book an appointment
- [ ] Can logout and login as doctor
- [ ] Can see doctor dashboard

---

## 🎯 QUICK REFERENCE

### URLs
- Frontend: http://localhost:3000
- Backend: http://localhost:8080/api
- Swagger: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health

### Credentials
- Admin: admin@example.com / AdminPass123
- Doctor: doctor1@example.com / DoctorPass123
- Patient: patient1@example.com / PatientPass123

### Scripts
- `start.bat` - Start everything
- `stop.bat` - Stop everything
- `logs.bat` - View logs

### Key Commands
- Start: `docker-compose up -d`
- Stop: `docker-compose down`
- Logs: `docker-compose logs -f`
- Status: `docker-compose ps`

---

## 🆘 STILL HAVING ISSUES?

1. **Check Docker Desktop is actually running**
   - Look for whale icon in system tray
   - Open Docker Desktop app - should show "Engine running"

2. **Check the logs**
   ```bash
   docker-compose logs -f
   ```
   Look for error messages

3. **Try a complete reset**
   ```bash
   docker-compose down -v
   docker system prune -a
   docker-compose up --build -d
   ```

4. **Verify system requirements**
   - Windows 10/11 Pro, Enterprise, or Education
   - Hyper-V enabled
   - WSL 2 installed
   - At least 4GB RAM available
   - At least 10GB disk space

---

## 📞 NEXT STEPS

1. **START DOCKER DESKTOP** ← Most important step!
2. Wait for Docker to fully start
3. Run `start.bat` or `docker-compose up --build -d`
4. Wait 5-10 minutes for first build
5. Open http://localhost:3000
6. Login and explore!

---

**Remember**: The application is fully built and ready. You just need Docker Desktop running to start it!

Good luck! 🚀
