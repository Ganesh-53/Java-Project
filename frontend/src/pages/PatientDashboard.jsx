import React, { useState, useEffect } from 'react'
import Layout from '../components/Layout'
import { appointmentAPI, doctorAPI, patientAPI } from '../services/api'

const PatientDashboard = () => {
  const [appointments, setAppointments] = useState([])
  const [medicalRecords, setMedicalRecords] = useState([])
  const [doctors, setDoctors] = useState([])
  const [loading, setLoading] = useState(true)
  const [activeTab, setActiveTab] = useState('appointments')
  const [showBooking, setShowBooking] = useState(false)
  const [bookingData, setBookingData] = useState({
    doctorId: '',
    appointmentDate: '',
    reason: ''
  })

  useEffect(() => {
    fetchData()
  }, [])

  const fetchData = async () => {
    try {
      const [appointmentsRes, recordsRes, doctorsRes] = await Promise.all([
        appointmentAPI.getPatientAppointments(),
        patientAPI.getMedicalRecords(),
        doctorAPI.getAllDoctors()
      ])
      setAppointments(appointmentsRes.data)
      setMedicalRecords(recordsRes.data)
      setDoctors(doctorsRes.data)
    } catch (error) {
      console.error('Error fetching data:', error)
    } finally {
      setLoading(false)
    }
  }

  const handleBookAppointment = async (e) => {
    e.preventDefault()
    try {
      await appointmentAPI.createAppointment(bookingData)
      setShowBooking(false)
      setBookingData({ doctorId: '', appointmentDate: '', reason: '' })
      fetchData()
      alert('Appointment booked successfully!')
    } catch (error) {
      alert(error.response?.data?.message || 'Error booking appointment')
    }
  }

  if (loading) {
    return <Layout title="Patient Dashboard"><div>Loading...</div></Layout>
  }

  return (
    <Layout title="Patient Dashboard">
      <div className="mb-6">
        <div className="flex space-x-4 border-b">
          <button
            onClick={() => setActiveTab('appointments')}
            className={`px-4 py-2 ${activeTab === 'appointments' ? 'border-b-2 border-blue-600 text-blue-600' : 'text-gray-600'}`}
          >
            My Appointments
          </button>
          <button
            onClick={() => setActiveTab('records')}
            className={`px-4 py-2 ${activeTab === 'records' ? 'border-b-2 border-blue-600 text-blue-600' : 'text-gray-600'}`}
          >
            Medical Records
          </button>
        </div>
      </div>

      {activeTab === 'appointments' && (
        <div>
          <div className="mb-4">
            <button
              onClick={() => setShowBooking(!showBooking)}
              className="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700"
            >
              {showBooking ? 'Cancel' : 'Book New Appointment'}
            </button>
          </div>

          {showBooking && (
            <div className="bg-white rounded-lg shadow p-6 mb-6">
              <h3 className="text-lg font-semibold mb-4">Book Appointment</h3>
              <form onSubmit={handleBookAppointment} className="space-y-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">Select Doctor</label>
                  <select
                    value={bookingData.doctorId}
                    onChange={(e) => setBookingData({ ...bookingData, doctorId: e.target.value })}
                    className="w-full px-3 py-2 border rounded"
                    required
                  >
                    <option value="">Choose a doctor...</option>
                    {doctors.map((doctor) => (
                      <option key={doctor.id} value={doctor.id}>
                        Dr. {doctor.user.firstName} {doctor.user.lastName} - {doctor.specialization}
                      </option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">Appointment Date & Time</label>
                  <input
                    type="datetime-local"
                    value={bookingData.appointmentDate}
                    onChange={(e) => setBookingData({ ...bookingData, appointmentDate: e.target.value })}
                    className="w-full px-3 py-2 border rounded"
                    required
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">Reason for Visit</label>
                  <textarea
                    value={bookingData.reason}
                    onChange={(e) => setBookingData({ ...bookingData, reason: e.target.value })}
                    className="w-full px-3 py-2 border rounded"
                    rows="3"
                  />
                </div>
                <button
                  type="submit"
                  className="bg-green-600 text-white px-6 py-2 rounded hover:bg-green-700"
                >
                  Book Appointment
                </button>
              </form>
            </div>
          )}

          <div className="bg-white rounded-lg shadow overflow-hidden">
            <table className="min-w-full">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Doctor</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Specialization</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Date & Time</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Status</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Reason</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {appointments.map((apt) => (
                  <tr key={apt.id}>
                    <td className="px-6 py-4 whitespace-nowrap">{apt.doctorName}</td>
                    <td className="px-6 py-4 whitespace-nowrap">{apt.doctorSpecialization}</td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      {new Date(apt.appointmentDate).toLocaleString()}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span className={`px-2 py-1 text-xs rounded ${
                        apt.status === 'CONFIRMED' ? 'bg-green-100 text-green-800' :
                        apt.status === 'PENDING' ? 'bg-yellow-100 text-yellow-800' :
                        apt.status === 'COMPLETED' ? 'bg-blue-100 text-blue-800' :
                        'bg-red-100 text-red-800'
                      }`}>
                        {apt.status}
                      </span>
                    </td>
                    <td className="px-6 py-4">{apt.reason}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {activeTab === 'records' && (
        <div className="bg-white rounded-lg shadow overflow-hidden">
          {medicalRecords.length === 0 ? (
            <div className="p-6 text-center text-gray-500">
              No medical records found
            </div>
          ) : (
            <table className="min-w-full">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Date</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Doctor</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Diagnosis</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Prescription</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Notes</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {medicalRecords.map((record) => (
                  <tr key={record.id}>
                    <td className="px-6 py-4 whitespace-nowrap">
                      {new Date(record.createdAt).toLocaleDateString()}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">{record.doctorName}</td>
                    <td className="px-6 py-4">{record.diagnosis}</td>
                    <td className="px-6 py-4">{record.prescription}</td>
                    <td className="px-6 py-4">{record.notes}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      )}
    </Layout>
  )
}

export default PatientDashboard
