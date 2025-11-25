-- Insert admin user (password: AdminPass123)
INSERT INTO users (email, password, first_name, last_name, role, active) VALUES
('admin@example.com', '$2a$10$8K1p/a0dL3.HNPWSnFStUe6gE.b0.bAO.8/GaVQ9T4pyqOwRt.H3i', 'Admin', 'User', 'ADMIN', true);

-- Insert doctor users (password: DoctorPass123)
INSERT INTO users (email, password, first_name, last_name, role, active) VALUES
('doctor1@example.com', '$2a$10$8K1p/a0dL3.HNPWSnFStUe6gE.b0.bAO.8/GaVQ9T4pyqOwRt.H3i', 'John', 'Smith', 'DOCTOR', true),
('doctor2@example.com', '$2a$10$8K1p/a0dL3.HNPWSnFStUe6gE.b0.bAO.8/GaVQ9T4pyqOwRt.H3i', 'Sarah', 'Johnson', 'DOCTOR', true);

-- Insert patient users (password: PatientPass123)
INSERT INTO users (email, password, first_name, last_name, role, active) VALUES
('patient1@example.com', '$2a$10$8K1p/a0dL3.HNPWSnFStUe6gE.b0.bAO.8/GaVQ9T4pyqOwRt.H3i', 'Michael', 'Brown', 'PATIENT', true),
('patient2@example.com', '$2a$10$8K1p/a0dL3.HNPWSnFStUe6gE.b0.bAO.8/GaVQ9T4pyqOwRt.H3i', 'Emily', 'Davis', 'PATIENT', true);

-- Insert doctor profiles
INSERT INTO doctor_profiles (user_id, specialization, license_number, phone_number, bio) VALUES
((SELECT id FROM users WHERE email = 'doctor1@example.com'), 'Cardiology', 'MD-12345', '+1-555-0101', 'Experienced cardiologist with 15 years of practice'),
((SELECT id FROM users WHERE email = 'doctor2@example.com'), 'Pediatrics', 'MD-67890', '+1-555-0102', 'Specialized in child healthcare and development');

-- Insert patient profiles
INSERT INTO patient_profiles (user_id, date_of_birth, phone_number, address) VALUES
((SELECT id FROM users WHERE email = 'patient1@example.com'), '1985-03-15', '+1-555-0201', '123 Main St, City, State 12345'),
((SELECT id FROM users WHERE email = 'patient2@example.com'), '1990-07-22', '+1-555-0202', '456 Oak Ave, City, State 12345');

-- Insert availability slots for doctors (next 7 days, 9 AM to 5 PM)
INSERT INTO availability_slots (doctor_id, start_time, end_time, is_available) VALUES
((SELECT id FROM doctor_profiles WHERE user_id = (SELECT id FROM users WHERE email = 'doctor1@example.com')), 
 CURRENT_DATE + INTERVAL '1 day' + TIME '09:00:00', CURRENT_DATE + INTERVAL '1 day' + TIME '17:00:00', true),
((SELECT id FROM doctor_profiles WHERE user_id = (SELECT id FROM users WHERE email = 'doctor1@example.com')), 
 CURRENT_DATE + INTERVAL '2 days' + TIME '09:00:00', CURRENT_DATE + INTERVAL '2 days' + TIME '17:00:00', true),
((SELECT id FROM doctor_profiles WHERE user_id = (SELECT id FROM users WHERE email = 'doctor2@example.com')), 
 CURRENT_DATE + INTERVAL '1 day' + TIME '09:00:00', CURRENT_DATE + INTERVAL '1 day' + TIME '17:00:00', true),
((SELECT id FROM doctor_profiles WHERE user_id = (SELECT id FROM users WHERE email = 'doctor2@example.com')), 
 CURRENT_DATE + INTERVAL '3 days' + TIME '09:00:00', CURRENT_DATE + INTERVAL '3 days' + TIME '17:00:00', true);

-- Insert sample appointments
INSERT INTO appointments (patient_id, doctor_id, appointment_date, status, reason) VALUES
((SELECT id FROM patient_profiles WHERE user_id = (SELECT id FROM users WHERE email = 'patient1@example.com')),
 (SELECT id FROM doctor_profiles WHERE user_id = (SELECT id FROM users WHERE email = 'doctor1@example.com')),
 CURRENT_DATE + INTERVAL '1 day' + TIME '10:00:00', 'CONFIRMED', 'Regular checkup'),
((SELECT id FROM patient_profiles WHERE user_id = (SELECT id FROM users WHERE email = 'patient2@example.com')),
 (SELECT id FROM doctor_profiles WHERE user_id = (SELECT id FROM users WHERE email = 'doctor2@example.com')),
 CURRENT_DATE + INTERVAL '2 days' + TIME '14:00:00', 'PENDING', 'Consultation');

-- Insert system settings
INSERT INTO system_settings (setting_key, setting_value, description) VALUES
('appointment_duration', '60', 'Default appointment duration in minutes'),
('max_appointments_per_day', '10', 'Maximum appointments per doctor per day'),
('system_email', 'noreply@healthcare.com', 'System email for notifications');
