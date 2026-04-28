import React from 'react';
import { Dropdown, Avatar, Tag, Space } from 'antd';
import { UserOutlined, DownOutlined } from '@ant-design/icons';
import { useUser } from '../contexts/UserContext';

const UserSwitcher = () => {
  const { currentUser, switchUser, allUsers } = useUser();

  const getRoleColor = (roleId) => {
    switch (roleId) {
      case 'role_admin':
        return 'red';
      case 'role_manager':
        return 'blue';
      case 'role_hr':
        return 'purple';
      case 'role_staff':
        return 'green';
      default:
        return 'default';
    }
  };

  const menuItems = allUsers.map(user => ({
    key: user.id,
    label: (
      <div style={{ padding: '4px 0' }}>
        <div style={{ fontWeight: 'bold' }}>{user.name}</div>
        <div style={{ fontSize: '12px', color: '#8c8c8c' }}>
          {user.roleName} | {user.departmentName}
        </div>
        {currentUser.id === user.id && (
          <Tag color="green" style={{ marginTop: 4 }}>当前用户</Tag>
        )}
      </div>
    )
  }));

  const handleMenuClick = ({ key }) => {
    switchUser(key);
  };

  const dropdownMenu = {
    items: menuItems,
    onClick: handleMenuClick
  };

  return (
    <Dropdown menu={dropdownMenu} placement="bottomRight">
      <Space style={{ cursor: 'pointer', padding: '4px 8px', borderRadius: 4, transition: 'all 0.3s' }}>
        <Avatar icon={<UserOutlined />} size="small" />
        <div style={{ textAlign: 'left' }}>
          <div style={{ fontSize: 14, fontWeight: 500 }}>{currentUser.name}</div>
          <Tag color={getRoleColor(currentUser.roleId)} style={{ fontSize: 10, margin: 0 }}>
            {currentUser.roleName}
          </Tag>
        </div>
        <DownOutlined style={{ fontSize: 12 }} />
      </Space>
    </Dropdown>
  );
};

export default UserSwitcher;
