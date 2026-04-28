import React, { createContext, useState, useContext } from 'react';

const UserContext = createContext();

// 预置用户数据（与后端一致）
const mockUsers = [
  {
    id: 'emp_admin',
    employeeNo: 'EMP000001',
    name: '系统管理员',
    roleId: 'role_admin',
    roleName: '系统管理员',
    departmentId: 'dept_root',
    departmentName: '总公司',
    status: 'FORMAL',
    permissions: [
      'system', 'department', 'position', 'role', 'permission',
      'employee', 'employee_list', 'employee_entry', 'employee_transfer', 'employee_resign',
      'asset', 'asset_list', 'asset_assign', 'asset_return',
      'attendance', 'attendance_record', 'attendance_leave',
      'salary', 'salary_record', 'salary_calculate',
      'audit'
    ]
  },
  {
    id: 'emp_hr_1',
    employeeNo: 'EMP000002',
    name: '张三',
    roleId: 'role_manager',
    roleName: '人力资源经理',
    departmentId: 'dept_hr',
    departmentName: '人力资源部',
    status: 'FORMAL',
    permissions: [
      'employee', 'employee_list', 'employee_entry', 'employee_transfer', 'employee_resign',
      'attendance', 'attendance_record', 'attendance_leave',
      'salary', 'salary_record'
    ]
  },
  {
    id: 'emp_tech_1',
    employeeNo: 'EMP000003',
    name: '李四',
    roleId: 'role_manager',
    roleName: '技术总监',
    departmentId: 'dept_tech',
    departmentName: '技术部',
    status: 'FORMAL',
    permissions: [
      'employee', 'employee_list',
      'attendance', 'attendance_record', 'attendance_leave'
    ]
  },
  {
    id: 'emp_dev_1',
    employeeNo: 'EMP000004',
    name: '王五',
    roleId: 'role_staff',
    roleName: '普通员工',
    departmentId: 'dept_dev',
    departmentName: '开发组',
    status: 'FORMAL',
    permissions: [
      'attendance_record', 'attendance_leave'
    ]
  },
  {
    id: 'emp_dev_2',
    employeeNo: 'EMP000005',
    name: '赵六',
    roleId: 'role_staff',
    roleName: '普通员工(试用期)',
    departmentId: 'dept_dev',
    departmentName: '开发组',
    status: 'PROBATION',
    permissions: [
      'attendance_record', 'attendance_leave'
    ]
  }
];

// 菜单权限映射
const menuPermissions = {
  '/': ['system'],  // 仪表盘 - 所有用户可见
  '/employees': ['employee', 'employee_list'],
  '/departments': ['system', 'department'],
  '/positions': ['system', 'position'],
  '/roles': ['system', 'role'],
  '/permissions': ['system', 'permission'],
  '/assets': ['asset', 'asset_list'],
  '/attendance': ['attendance', 'attendance_record', 'attendance_leave'],
  '/salaries': ['salary', 'salary_record'],
  '/resignations': ['employee_resign'],
  '/audit-logs': ['audit']
};

export const UserProvider = ({ children }) => {
  const [currentUser, setCurrentUser] = useState(mockUsers[0]);

  // 检查用户是否有权限访问某个菜单
  const hasPermission = (menuKey) => {
    // 仪表盘对所有用户可见
    if (menuKey === '/') return true;
    
    // 管理员有所有权限
    if (currentUser.roleId === 'role_admin') return true;
    
    // 检查用户权限是否包含该菜单所需的权限
    const requiredPermissions = menuPermissions[menuKey] || [];
    return requiredPermissions.some(perm => 
      currentUser.permissions.includes(perm)
    );
  };

  // 切换用户
  const switchUser = (userId) => {
    const user = mockUsers.find(u => u.id === userId);
    if (user) {
      setCurrentUser(user);
    }
  };

  return (
    <UserContext.Provider value={{
      currentUser,
      switchUser,
      hasPermission,
      allUsers: mockUsers
    }}>
      {children}
    </UserContext.Provider>
  );
};

export const useUser = () => {
  const context = useContext(UserContext);
  if (!context) {
    throw new Error('useUser must be used within a UserProvider');
  }
  return context;
};

export default UserContext;
