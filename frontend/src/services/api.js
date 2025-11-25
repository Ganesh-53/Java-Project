import axios from 'axios'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
})

api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

// Auth APIs
export const authAPI = {
  login: (credentials) => api.post('/auth/login', credentials),
  register: (userData) => api.post('/auth/register', userData),
}

// User APIs
export const userAPI = {
  getAllUsers: () => api.get('/admin/users'),
  getUserById: (id) => api.get(`/admin/users/${id}`),
  updateUser: (id, data) => api.put(`/admin/users/${id}`, data),
  deleteUser: (id) => api.delete(`/admin/users/${id}`),
}

// Appointment APIs
export const appointmentAPI = {
  createAppointment: (data) => api.post('/appointments', data),
  getPatientAppointments: () => api.get('/appointments/patient'),
  getDoctorAppointments: () => api.get('/appointments/doctor'),
  getAllAppointments: () => api.get('/appointments'),
  updateAppointmentStatus: (id, status) => api.put(`/appointments/${id}/status`, null, { params: { status } }),
  rescheduleAppointment: (id, newDate) => api.put(`/appointments/${id}/reschedule`, null, { params: { newDate } }),
}

// Doctor APIs
export const doctorAPI = {
  getAllDoctors: () => api.get('/doctors'),
  createAvailabilitySlot: (data) => api.post('/doctors/availability', data),
  getDoctorAvailabilitySlots: () => api.get('/doctors/availability'),
  getAvailableSlots: (doctorId, date) => api.get(`/doctors/${doctorId}/available-slots`, { params: { date } }),
  deleteAvailabilitySlot: (slotId) => api.delete(`/doctors/availability/${slotId}`),
}

// Patient APIs
export const patientAPI = {
  getMedicalRecords: () => api.get('/patients/medical-records'),
  getMedicalRecordsByPatientId: (patientId) => api.get(`/patients/${patientId}/medical-records`),
}

// Medical Record APIs
export const medicalRecordAPI = {
  createMedicalRecord: (data) => api.post('/medical-records', data),
}

// Admin APIs
export const adminAPI = {
  getAnalytics: () => api.get('/admin/analytics'),
}

export default api
