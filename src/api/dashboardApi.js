
import apiClient from './apiClient';

export const dashboardApi = {
  // Current employee dashboard
  getMyDashboard: () => {
    return apiClient.get('/api/dashboard/employee/me');
  },

  // Specific employee dashboard
  getEmployeeDashboard: (employeeId) => {
    return apiClient.get(`/api/dashboard/employee/${employeeId}`);
  },

  // Admin dashboard
  getAdminDashboard: () => {
    return apiClient.get('/api/dashboard/admin');
  },
};

export default dashboardApi;
