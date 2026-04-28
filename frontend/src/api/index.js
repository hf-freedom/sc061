import axios from 'axios';

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.response.use(
  (response) => {
    const { data } = response;
    if (data.code === 200) {
      return data;
    }
    return Promise.reject(new Error(data.message || '请求失败'));
  },
  (error) => {
    return Promise.reject(error);
  }
);

export const departmentApi = {
  getAll: () => api.get('/departments'),
  getById: (id) => api.get(`/departments/${id}`),
  create: (data) => api.post('/departments', data),
  update: (id, data) => api.put(`/departments/${id}`, data),
  delete: (id) => api.delete(`/departments/${id}`),
};

export const positionApi = {
  getAll: () => api.get('/positions'),
  getByDepartment: (deptId) => api.get(`/positions/department/${deptId}`),
  getById: (id) => api.get(`/positions/${id}`),
  create: (data) => api.post('/positions', data),
  update: (id, data) => api.put(`/positions/${id}`, data),
  delete: (id) => api.delete(`/positions/${id}`),
};

export const roleApi = {
  getAll: () => api.get('/roles'),
  getById: (id) => api.get(`/roles/${id}`),
  create: (data) => api.post('/roles', data),
  update: (id, data) => api.put(`/roles/${id}`, data),
  delete: (id) => api.delete(`/roles/${id}`),
  assignPermissions: (id, permissionIds) => 
    api.put(`/roles/${id}/permissions`, { permissionIds }),
};

export const permissionApi = {
  getAll: () => api.get('/permissions'),
  getById: (id) => api.get(`/permissions/${id}`),
  create: (data) => api.post('/permissions', data),
  update: (id, data) => api.put(`/permissions/${id}`, data),
  delete: (id) => api.delete(`/permissions/${id}`),
};

export const employeeApi = {
  getAll: () => api.get('/employees'),
  getById: (id) => api.get(`/employees/${id}`),
  getByNo: (no) => api.get(`/employees/no/${no}`),
  create: (data) => api.post('/employees', data),
  update: (id, data) => api.put(`/employees/${id}`, data),
  confirmProbation: (id) => api.post(`/employees/${id}/confirm-probation`),
  getTransfers: (id) => api.get(`/employees/${id}/transfers`),
  getAllTransfers: () => api.get('/employees/transfers'),
  initiateTransfer: (data) => api.post('/employees/transfers', data),
  approveTransfer: (id) => api.post(`/employees/transfers/${id}/approve`),
};

export const assetApi = {
  getAll: () => api.get('/assets'),
  getAvailable: () => api.get('/assets/available'),
  getById: (id) => api.get(`/assets/${id}`),
  getByEmployee: (employeeId) => api.get(`/assets/employee/${employeeId}`),
  create: (data) => api.post('/assets', data),
  update: (id, data) => api.put(`/assets/${id}`, data),
  assign: (id, employeeId, expectedReturnDate) => 
    api.post(`/assets/${id}/assign`, { employeeId, expectedReturnDate }),
  returnAsset: (id) => api.post(`/assets/${id}/return`),
  delete: (id) => api.delete(`/assets/${id}`),
};

export const attendanceApi = {
  getByEmployee: (employeeId, year, month) => 
    api.get(`/attendance/employee/${employeeId}?year=${year}&month=${month}`),
  getByMonth: (year, month) => 
    api.get(`/attendance/month?year=${year}&month=${month}`),
  checkIn: (employeeId, time) => 
    api.post('/attendance/check-in', { employeeId, time }),
  checkOut: (employeeId, time) => 
    api.post('/attendance/check-out', { employeeId, time }),
};

export const leaveApi = {
  getAll: () => api.get('/leaves'),
  getById: (id) => api.get(`/leaves/${id}`),
  getByEmployee: (employeeId) => api.get(`/leaves/employee/${employeeId}`),
  apply: (data) => api.post('/leaves', data),
  approve: (id, approverId) => api.post(`/leaves/${id}/approve`, { approverId }),
  reject: (id, remark) => api.post(`/leaves/${id}/reject`, { remark }),
};

export const salaryApi = {
  getAll: () => api.get('/salaries'),
  getByEmployee: (employeeId) => api.get(`/salaries/employee/${employeeId}`),
  getByMonth: (year, month) => api.get(`/salaries/month?year=${year}&month=${month}`),
  calculate: (employeeId, year, month) => 
    api.post(`/salaries/calculate?employeeId=${employeeId}&year=${year}&month=${month}`),
  settleResignation: (employeeId, compensation) => 
    api.post(`/salaries/settle-resignation?employeeId=${employeeId}&compensation=${compensation || 0}`),
};

export const resignationApi = {
  getAll: () => api.get('/resignations'),
  getById: (id) => api.get(`/resignations/${id}`),
  getByEmployee: (employeeId) => api.get(`/resignations/employee/${employeeId}`),
  apply: (data) => api.post('/resignations', data),
  approve: (id, approverId) => 
    api.post(`/resignations/${id}/approve`, { approverId }),
  checkHandover: (id) => api.get(`/resignations/${id}/check-handover`),
  complete: (id, compensation) => 
    api.post(`/resignations/${id}/complete`, { compensation }),
  getTasks: (id) => api.get(`/resignations/${id}/tasks`),
  completeTask: (taskId) => api.post(`/resignations/tasks/${taskId}/complete`),
};

export const auditLogApi = {
  getAll: () => api.get('/audit-logs'),
  getByTarget: (targetType, targetId) => 
    api.get(`/audit-logs/target/${targetType}/${targetId}`),
  getByModule: (module) => api.get(`/audit-logs/module/${module}`),
  getByOperator: (operatorId) => api.get(`/audit-logs/operator/${operatorId}`),
};

export default api;
