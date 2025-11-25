# Healthcare Management System - Runbook

## Quick Start Guide

### Prerequisites
- Docker and Docker Compose installed
- Ports 5432, 8080, 3000 available

### Start the Application

```bash
docker-compose up --build
```

Wait for all services to start (approximately 2-3 minutes). You'll see:
- PostgreSQL ready on port 5432
- Backend API ready on port 8080
- Frontend ready on port 3000

### Access the Application

- **Frontend**: http://localhost:3000
- **Backend API**: http://localhost:8080/api
- **Swagger UI**: http://localhost:8080/swagger-ui.html

### Demo Credentials

| Role | Email | Password |
|------|-------|----------|
| Admin | admin@example.com | AdminPass123 |
| Doctor 1 | doctor1@example.com | DoctorPass123 |
| Doctor 2 | doctor2@example.com | DoctorPass123 |
| Patient 1 | patient1@example.com | PatientPass123 |
| Patient 2 | patient2@example.com | PatientPass123 |

## Testing the Application

### Demo Walkthrough

1. **Register as New Patient**
   - Navigate to http://localhost:3000/register
   - Fill in the form with role "Patient"
   - Submit to create account and auto-login

2. **Book an Appointment**
   - Click "Book New Appointment"
   - Select a doctor from the dropdown
   - Choose a future date and time
   - Enter reason for visit
   - Submit booking

3. **Doctor Confirms Appointment**
   - Logout and login as doctor1@example.com
   - View appointments in the dashboard
   - Update appointment status to "CONFIRMED"

4. **Admin Views Analytics**
   - Logout and login as admin@example.com
   - View analytics dashboard showing:
     - Total users, doctors, patients
     - Total appointments
     - Pending and completed appointments

### API Testing with cURL

#### 1. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "patient1@example.com",
    "password": "PatientPass123"
  }'
```

Save the token from the response.

#### 2. Get Available Doctors
```bash
curl -X GET http://localhost:8080/api/doctors \
  -H "Authorization: Bearer YOUR_TOKEN"
```

#### 3. Book Appointment
```bash
curl -X POST http://localhost:8080/api/appointments \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "doctorId": 1,
    "appointmentDate": "2025-11-30T10:00:00",
    "reason": "Regular checkup"
  }'
```

#### 4. View My Appointments
```bash
curl -X GET http://localhost:8080/api/appointments/patient \
  -H "Authorization: Bearer YOUR_TOKEN"
```

## Running Tests

### Backend Tests

```bash
cd backend
mvn test
```

Tests include:
- `AuthServiceTest` - Registration and login
- `AppointmentServiceTest` - Appointment booking and conflict detection
- `UserServiceTest` - User CRUD operations
- `AppointmentControllerIntegrationTest` - Full appointment flow

### Frontend Tests

```bash
cd frontend
npm install
npm test
```

Tests include:
- `Login.test.jsx` - Login form validation
- `AppointmentBooking.test.jsx` - Booking flow
- `Dashboard.test.jsx` - Dashboard rendering

## Development Mode

### Backend (Local)
```bash
cd backend
mvn spring-boot:run
```

### Frontend (Local)
```bash
cd frontend
npm install
npm run dev
```

## Troubleshooting

### Port Conflicts
If ports are already in use:
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Linux/Mac
lsof -ti:8080 | xargs kill -9
```

### Database Issues
Reset the database:
```bash
docker-compose down -v
docker-compose up --build
```

### View Logs
```bash
# All services
docker-compose logs

# Specific service
docker-compose logs backend
docker-compose logs frontend
docker-compose logs postgres
```

## API Endpoints Summary

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login

### Appointments
- `POST /api/appointments` - Create appointment (Patient)
- `GET /api/appointments/patient` - Get patient appointments
- `GET /api/appointments/doctor` - Get doctor appointments
- `GET /api/appointments` - Get all appointments (Admin)
- `PUT /api/appointments/{id}/status` - Update status
- `PUT /api/appointments/{id}/reschedule` - Reschedule

### Doctors
- `GET /api/doctors` - Get all doctors
- `POST /api/doctors/availability` - Create availability slot
- `GET /api/doctors/availability` - Get doctor's slots
- `GET /api/doctors/{id}/available-slots` - Get available slots by date
- `DELETE /api/doctors/availability/{id}` - Delete slot

### Patients
- `GET /api/patients/medical-records` - Get own medical records
- `GET /api/patients/{id}/medical-records` - Get patient records (Doctor/Admin)

### Medical Records
- `POST /api/medical-records` - Create medical record (Doctor/Admin)

### Admin
- `GET /api/admin/users` - Get all users
- `GET /api/admin/users/{id}` - Get user by ID
- `PUT /api/admin/users/{id}` - Update user
- `DELETE /api/admin/users/{id}` - Delete user
- `GET /api/admin/analytics` - Get system analytics

## Architecture Overview

### Backend Stack
- Java 17
- Spring Boot 3.2.0
- Spring Security with JWT
- PostgreSQL 15
- Flyway migrations
- JPA/Hibernate

### Frontend Stack
- React 18
- Vite
- React Router
- Tailwind CSS
- Axios

### Security
- JWT-based stateless authentication
- Role-based access control (RBAC)
- Password encryption with BCrypt
- CORS configuration for frontend

### Database Schema
- Users (with roles: ADMIN, DOCTOR, PATIENT)
- Doctor Profiles
- Patient Profiles
- Appointments
- Availability Slots
- Medical Records
- System Settings

## Production Considerations

### Environment Variables
Update `.env` file with production values:
- Strong JWT secret (min 256 bits)
- Secure database credentials
- Appropriate CORS origins

### Security Enhancements
- Enable HTTPS
- Implement rate limiting
- Add input sanitization
- Enable audit logging
- Implement password reset flow

### Scaling
- Add Redis for session management
- Implement caching layer
- Use connection pooling
- Add load balancer
- Implement CDN for frontend

## Support

For issues or questions:
1. Check logs: `docker-compose logs`
2. Verify all services are running: `docker ps`
3. Check database connectivity
4. Review API documentation at `/swagger-ui.html`
