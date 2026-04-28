import React, { useState, useEffect } from 'react';
import { Row, Col, Card, Statistic, Table, Tag, message } from 'antd';
import {
  TeamOutlined,
  InboxOutlined,
  MoneyCollectOutlined,
  CalendarOutlined,
  ClockCircleOutlined,
  CheckCircleOutlined,
  ExclamationCircleOutlined,
} from '@ant-design/icons';
import { employeeApi, assetApi, salaryApi } from '../api';
import dayjs from 'dayjs';

const Dashboard = () => {
  const [employees, setEmployees] = useState([]);
  const [assets, setAssets] = useState([]);
  const [salaries, setSalaries] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const [empRes, assetRes, salaryRes] = await Promise.all([
        employeeApi.getAll(),
        assetApi.getAll(),
        salaryApi.getAll(),
      ]);
      setEmployees(empRes.data || []);
      setAssets(assetRes.data || []);
      setSalaries(salaryRes.data || []);
    } catch (error) {
      message.error('加载数据失败: ' + error.message);
    } finally {
      setLoading(false);
    }
  };

  const stats = {
    totalEmployees: employees.length,
    formalEmployees: employees.filter(e => e.status === 'FORMAL').length,
    probationEmployees: employees.filter(e => e.status === 'PROBATION').length,
    resigningEmployees: employees.filter(e => e.status === 'RESIGNING').length,
    totalAssets: assets.length,
    assignedAssets: assets.filter(a => a.status === 'ASSIGNED').length,
    availableAssets: assets.filter(a => a.status === 'AVAILABLE').length,
    totalSalaries: salaries.length,
  };

  const recentEmployees = employees
    .sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
    .slice(0, 5);

  const employeeColumns = [
    {
      title: '员工编号',
      dataIndex: 'employeeNo',
      key: 'employeeNo',
    },
    {
      title: '姓名',
      dataIndex: 'name',
      key: 'name',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        const statusMap = {
          FORMAL: { text: '正式', color: 'success' },
          PROBATION: { text: '试用期', color: 'warning' },
          RESIGNING: { text: '离职中', color: 'orange' },
          RESIGNED: { text: '已离职', color: 'default' },
          TRANSFERRING: { text: '调岗中', color: 'processing' },
        };
        const s = statusMap[status] || { text: status, color: 'default' };
        return <Tag color={s.color}>{s.text}</Tag>;
      },
    },
    {
      title: '入职日期',
      dataIndex: 'entryDate',
      key: 'entryDate',
      render: (date) => dayjs(date).format('YYYY-MM-DD'),
    },
  ];

  return (
    <div>
      <Row gutter={[16, 16]}>
        <Col xs={24} sm={12} md={6}>
          <Card loading={loading}>
            <Statistic
              title="员工总数"
              value={stats.totalEmployees}
              prefix={<TeamOutlined style={{ color: '#1890ff' }} />}
              valueStyle={{ color: '#1890ff' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} md={6}>
          <Card loading={loading}>
            <Statistic
              title="正式员工"
              value={stats.formalEmployees}
              prefix={<CheckCircleOutlined style={{ color: '#52c41a' }} />}
              valueStyle={{ color: '#52c41a' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} md={6}>
          <Card loading={loading}>
            <Statistic
              title="试用期员工"
              value={stats.probationEmployees}
              prefix={<ClockCircleOutlined style={{ color: '#faad14' }} />}
              valueStyle={{ color: '#faad14' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} md={6}>
          <Card loading={loading}>
            <Statistic
              title="离职中"
              value={stats.resigningEmployees}
              prefix={<ExclamationCircleOutlined style={{ color: '#fa8c16' }} />}
              valueStyle={{ color: '#fa8c16' }}
            />
          </Card>
        </Col>
      </Row>

      <Row gutter={[16, 16]} style={{ marginTop: 16 }}>
        <Col xs={24} sm={12} md={6}>
          <Card loading={loading}>
            <Statistic
              title="资产总数"
              value={stats.totalAssets}
              prefix={<InboxOutlined style={{ color: '#722ed1' }} />}
              valueStyle={{ color: '#722ed1' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} md={6}>
          <Card loading={loading}>
            <Statistic
              title="已分配"
              value={stats.assignedAssets}
              prefix={<InboxOutlined style={{ color: '#1890ff' }} />}
              valueStyle={{ color: '#1890ff' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} md={6}>
          <Card loading={loading}>
            <Statistic
              title="可用"
              value={stats.availableAssets}
              prefix={<InboxOutlined style={{ color: '#52c41a' }} />}
              valueStyle={{ color: '#52c41a' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} md={6}>
          <Card loading={loading}>
            <Statistic
              title="薪资记录"
              value={stats.totalSalaries}
              prefix={<MoneyCollectOutlined style={{ color: '#13c2c2' }} />}
              valueStyle={{ color: '#13c2c2' }}
            />
          </Card>
        </Col>
      </Row>

      <Row gutter={[16, 16]} style={{ marginTop: 16 }}>
        <Col span={24}>
          <Card title="最近入职员工" loading={loading}>
            <Table
              columns={employeeColumns}
              dataSource={recentEmployees}
              rowKey="id"
              pagination={false}
            />
          </Card>
        </Col>
      </Row>
    </div>
  );
};

export default Dashboard;
