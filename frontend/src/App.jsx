import React, { useState, useMemo } from 'react';
import { Layout, Menu, theme } from 'antd';
import {
  HomeOutlined,
  TeamOutlined,
  ApartmentOutlined,
  InboxOutlined,
  CalendarOutlined,
  MoneyCollectOutlined,
  LogoutOutlined,
  FileTextOutlined,
  SafetyOutlined,
} from '@ant-design/icons';
import { Routes, Route, useNavigate, useLocation, Navigate } from 'react-router-dom';
import { useUser } from './contexts/UserContext';
import UserSwitcher from './components/UserSwitcher';
import Dashboard from './pages/Dashboard';
import Employees from './pages/Employees';
import Departments from './pages/Departments';
import Positions from './pages/Positions';
import Roles from './pages/Roles';
import Permissions from './pages/Permissions';
import Assets from './pages/Assets';
import Attendance from './pages/Attendance';
import Salaries from './pages/Salaries';
import Resignations from './pages/Resignations';
import AuditLogs from './pages/AuditLogs';

const { Header, Sider, Content } = Layout;

function App() {
  const [collapsed, setCollapsed] = useState(false);
  const {
    token: { colorBgContainer, borderRadiusLG },
  } = theme.useToken();
  const navigate = useNavigate();
  const location = useLocation();
  const { hasPermission } = useUser();

  // 所有菜单项配置
  const allMenuItems = [
    {
      key: '/',
      icon: <HomeOutlined />,
      label: '仪表盘',
    },
    {
      key: '/employees',
      icon: <TeamOutlined />,
      label: '员工管理',
    },
    {
      key: '/departments',
      icon: <ApartmentOutlined />,
      label: '组织架构',
    },
    {
      key: '/positions',
      icon: <SafetyOutlined />,
      label: '岗位管理',
    },
    {
      key: '/roles',
      icon: <SafetyOutlined />,
      label: '角色管理',
    },
    {
      key: '/permissions',
      icon: <SafetyOutlined />,
      label: '权限管理',
    },
    {
      key: '/assets',
      icon: <InboxOutlined />,
      label: '资产管理',
    },
    {
      key: '/attendance',
      icon: <CalendarOutlined />,
      label: '考勤管理',
    },
    {
      key: '/salaries',
      icon: <MoneyCollectOutlined />,
      label: '薪资管理',
    },
    {
      key: '/resignations',
      icon: <LogoutOutlined />,
      label: '离职管理',
    },
    {
      key: '/audit-logs',
      icon: <FileTextOutlined />,
      label: '审计日志',
    },
  ];

  // 根据用户权限过滤菜单项
  const visibleMenuItems = useMemo(() => {
    return allMenuItems.filter(item => hasPermission(item.key));
  }, [hasPermission]);

  const handleMenuClick = ({ key }) => {
    navigate(key);
  };

  // 获取当前选中的菜单key
  const getSelectedKey = () => {
    if (location.pathname === '/') return '/';
    // 排除根路径，精确匹配其他菜单项
    const matchedItem = visibleMenuItems
      .filter(item => item.key !== '/')
      .find(item => location.pathname.startsWith(item.key));
    return matchedItem?.key || '/';
  };

  // 权限保护的路由组件
  const ProtectedRoute = ({ path, element }) => {
    if (!hasPermission(path)) {
      // 如果没有权限，重定向到首页
      return <Navigate to="/" replace />;
    }
    return element;
  };

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider
        collapsible
        collapsed={collapsed}
        onCollapse={(value) => setCollapsed(value)}
        theme="dark"
      >
        <div
          style={{
            height: 64,
            margin: 16,
            background: 'rgba(255, 255, 255, 0.2)',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            color: 'white',
            fontSize: collapsed ? 12 : 16,
            fontWeight: 'bold',
            borderRadius: 4,
          }}
        >
          {collapsed ? 'EMS' : '员工管理系统'}
        </div>
        <Menu
          theme="dark"
          mode="inline"
          selectedKeys={[getSelectedKey()]}
          items={visibleMenuItems}
          onClick={handleMenuClick}
        />
      </Sider>
      <Layout>
        <Header
          style={{
            padding: '0 24px',
            background: colorBgContainer,
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
          }}
        >
          <h2 style={{ margin: 0, color: '#1890ff' }}>员工入转调离管理系统</h2>
          <UserSwitcher />
        </Header>
        <Content
          style={{
            margin: '24px 16px',
            padding: 24,
            minHeight: 280,
            background: colorBgContainer,
            borderRadius: borderRadiusLG,
            overflow: 'auto',
          }}
        >
          <Routes>
            <Route path="/" element={<ProtectedRoute path="/" element={<Dashboard />} />} />
            <Route path="/employees" element={<ProtectedRoute path="/employees" element={<Employees />} />} />
            <Route path="/departments" element={<ProtectedRoute path="/departments" element={<Departments />} />} />
            <Route path="/positions" element={<ProtectedRoute path="/positions" element={<Positions />} />} />
            <Route path="/roles" element={<ProtectedRoute path="/roles" element={<Roles />} />} />
            <Route path="/permissions" element={<ProtectedRoute path="/permissions" element={<Permissions />} />} />
            <Route path="/assets" element={<ProtectedRoute path="/assets" element={<Assets />} />} />
            <Route path="/attendance" element={<ProtectedRoute path="/attendance" element={<Attendance />} />} />
            <Route path="/salaries" element={<ProtectedRoute path="/salaries" element={<Salaries />} />} />
            <Route path="/resignations" element={<ProtectedRoute path="/resignations" element={<Resignations />} />} />
            <Route path="/audit-logs" element={<ProtectedRoute path="/audit-logs" element={<AuditLogs />} />} />
          </Routes>
        </Content>
      </Layout>
    </Layout>
  );
}

export default App;
