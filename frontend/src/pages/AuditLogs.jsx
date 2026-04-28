import React, { useState, useEffect } from 'react';
import { Table, Tag, Card, Select, message, Descriptions } from 'antd';
import { auditLogApi } from '../api';
import dayjs from 'dayjs';

const { Option } = Select;

const AuditLogs = () => {
  const [logs, setLogs] = useState([]);
  const [loading, setLoading] = useState(false);
  const [selectedModule, setSelectedModule] = useState(null);

  useEffect(() => {
    loadLogs();
  }, [selectedModule]);

  const loadLogs = async () => {
    setLoading(true);
    try {
      let res;
      if (selectedModule) {
        res = await auditLogApi.getByModule(selectedModule);
      } else {
        res = await auditLogApi.getAll();
      }
      setLogs(res.data || []);
    } catch (error) {
      message.error('加载日志失败: ' + error.message);
    } finally {
      setLoading(false);
    }
  };

  const moduleOptions = [
    { value: 'DEPARTMENT', label: '部门' },
    { value: 'POSITION', label: '岗位' },
    { value: 'EMPLOYEE', label: '员工' },
    { value: 'ROLE', label: '角色' },
    { value: 'PERMISSION', label: '权限' },
    { value: 'ASSET', label: '资产' },
    { value: 'ATTENDANCE', label: '考勤' },
    { value: 'LEAVE', label: '请假' },
    { value: 'SALARY', label: '薪资' },
    { value: 'TRANSFER', label: '调岗' },
    { value: 'RESIGNATION', label: '离职' },
    { value: 'HANDOVER', label: '交接' },
    { value: 'SYSTEM', label: '系统' },
  ];

  const getModuleTag = (module) => {
    const colors = {
      DEPARTMENT: 'blue',
      POSITION: 'cyan',
      EMPLOYEE: 'green',
      ROLE: 'purple',
      PERMISSION: 'magenta',
      ASSET: 'orange',
      ATTENDANCE: 'gold',
      LEAVE: 'lime',
      SALARY: 'green',
      TRANSFER: 'geekblue',
      RESIGNATION: 'volcano',
      HANDOVER: 'orange',
      SYSTEM: 'red',
    };
    const moduleMap = {
      DEPARTMENT: '部门',
      POSITION: '岗位',
      EMPLOYEE: '员工',
      ROLE: '角色',
      PERMISSION: '权限',
      ASSET: '资产',
      ATTENDANCE: '考勤',
      LEAVE: '请假',
      SALARY: '薪资',
      TRANSFER: '调岗',
      RESIGNATION: '离职',
      HANDOVER: '交接',
      SYSTEM: '系统',
    };
    return <Tag color={colors[module] || 'default'}>{moduleMap[module] || module}</Tag>;
  };

  const getActionTag = (action) => {
    const colors = {
      CREATE: 'green',
      UPDATE: 'blue',
      DELETE: 'red',
      QUERY: 'default',
      APPROVE: 'purple',
      REJECT: 'orange',
      ENABLE: 'cyan',
      DISABLE: 'gold',
      ASSIGN: 'geekblue',
      REVOKE: 'volcano',
      TRANSFER: 'lime',
      RESIGN: 'magenta',
      SETTLE: 'green',
      LOGIN: 'blue',
      LOGOUT: 'default',
    };
    return <Tag color={colors[action] || 'default'}>{action}</Tag>;
  };

  const columns = [
    {
      title: '操作时间',
      dataIndex: 'createTime',
      key: 'createTime',
      width: 180,
      render: (time) => (time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : '-'),
    },
    {
      title: '模块',
      dataIndex: 'module',
      key: 'module',
      width: 100,
      render: getModuleTag,
    },
    {
      title: '操作',
      dataIndex: 'action',
      key: 'action',
      width: 100,
      render: getActionTag,
    },
    {
      title: '操作人',
      dataIndex: 'operatorName',
      key: 'operatorName',
      width: 120,
      render: (name) => name || '-',
    },
    {
      title: '目标类型',
      dataIndex: 'targetType',
      key: 'targetType',
      width: 100,
    },
    {
      title: '描述',
      dataIndex: 'description',
      key: 'description',
      ellipsis: true,
    },
  ];

  const expandedRowRender = (record) => {
    return (
      <Descriptions column={1} size="small" bordered>
        <Descriptions.Item label="操作人ID">{record.operatorId || '-'}</Descriptions.Item>
        <Descriptions.Item label="操作人名称">{record.operatorName || '-'}</Descriptions.Item>
        <Descriptions.Item label="目标类型">{record.targetType || '-'}</Descriptions.Item>
        <Descriptions.Item label="目标ID">{record.targetId || '-'}</Descriptions.Item>
        <Descriptions.Item label="描述">{record.description || '-'}</Descriptions.Item>
        <Descriptions.Item label="旧值">{record.oldValue || '-'}</Descriptions.Item>
        <Descriptions.Item label="新值">{record.newValue || '-'}</Descriptions.Item>
        <Descriptions.Item label="IP地址">{record.ipAddress || '-'}</Descriptions.Item>
        <Descriptions.Item label="用户代理">{record.userAgent || '-'}</Descriptions.Item>
      </Descriptions>
    );
  };

  return (
    <div>
      <div className="page-header">
        <h2>审计日志</h2>
      </div>

      <Card size="small" style={{ marginBottom: 16 }}>
        <Select
          style={{ width: 200 }}
          placeholder="筛选模块"
          allowClear
          value={selectedModule}
          onChange={(val) => setSelectedModule(val)}
        >
          {moduleOptions.map((opt) => (
            <Option key={opt.value} value={opt.value}>
              {opt.label}
            </Option>
          ))}
        </Select>
      </Card>

      <Table
        columns={columns}
        dataSource={logs}
        rowKey="id"
        loading={loading}
        expandable={{
          expandedRowRender,
          rowExpandable: () => true,
        }}
        pagination={{
          pageSize: 20,
          showTotal: (total) => `共 ${total} 条记录`,
        }}
      />
    </div>
  );
};

export default AuditLogs;
