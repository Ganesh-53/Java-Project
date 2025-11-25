import { describe, it, expect, vi } from 'vitest'
import { render, screen, fireEvent } from '@testing-library/react'
import { BrowserRouter } from 'react-router-dom'
import PatientDashboard from '../pages/PatientDashboard'
import { AuthProvider } from '../context/AuthContext'

vi.mock('../services/api', () => ({
  appointmentAPI: {
    getPatientAppointments: vi.fn(() => Promise.resolve({ data: [] })),
    createAppointment: vi.fn(() => Promise.resolve({ data: {} })),
  },
  doctorAPI: {
    getAllDoctors: vi.fn(() => Promise.resolve({ data: [] })),
  },
  patientAPI: {
    getMedicalRecords: vi.fn(() => Promise.resolve({ data: [] })),
  },
}))

describe('Appointment Booking', () => {
  it('shows booking form when button is clicked', async () => {
    render(
      <BrowserRouter>
        <AuthProvider>
          <PatientDashboard />
        </AuthProvider>
      </BrowserRouter>
    )

    const bookButton = await screen.findByText('Book New Appointment')
    fireEvent.click(bookButton)

    expect(screen.getByText('Book Appointment')).toBeInTheDocument()
    expect(screen.getByText('Select Doctor')).toBeInTheDocument()
  })

  it('hides booking form when cancel is clicked', async () => {
    render(
      <BrowserRouter>
        <AuthProvider>
          <PatientDashboard />
        </AuthProvider>
      </BrowserRouter>
    )

    const bookButton = await screen.findByText('Book New Appointment')
    fireEvent.click(bookButton)

    const cancelButton = screen.getByText('Cancel')
    fireEvent.click(cancelButton)

    expect(screen.queryByText('Book Appointment')).not.toBeInTheDocument()
  })
})
