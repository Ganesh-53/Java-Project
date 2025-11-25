import { describe, it, expect, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import { BrowserRouter } from 'react-router-dom'
import AdminDashboard from '../pages/AdminDashboard'
import { AuthProvider } from '../context/AuthContext'

vi.mock('../services/api', () => ({
  userAPI: {
    getAllUsers: vi.fn(() => Promise.resolve({ data: [] })),
  },
  appointmentAPI: {
    getAllAppointments: vi.fn(() => Promise.resolve({ data: [] })),
  },
  adminAPI: {
    getAnalytics: vi.fn(() => Promise.resolve({ 
      data: {
        totalUsers: 10,
        totalDoctors: 3,
        totalPatients: 7,
        totalAppointments: 15,
        pendingAppointments: 5,
        completedAppointments: 8
      }
    })),
  },
}))

describe('Dashboard Component', () => {
  it('renders admin dashboard with analytics', async () => {
    render(
      <BrowserRouter>
        <AuthProvider>
          <AdminDashboard />
        </AuthProvider>
      </BrowserRouter>
    )

    expect(await screen.findByText('Admin Dashboard')).toBeInTheDocument()
    expect(await screen.findByText('Total Users')).toBeInTheDocument()
    expect(await screen.findByText('10')).toBeInTheDocument()
  })

  it('shows tab navigation', async () => {
    render(
      <BrowserRouter>
        <AuthProvider>
          <AdminDashboard />
        </AuthProvider>
      </BrowserRouter>
    )

    expect(await screen.findByText('Analytics')).toBeInTheDocument()
    expect(screen.getByText('Users')).toBeInTheDocument()
    expect(screen.getByText('Appointments')).toBeInTheDocument()
  })
})
