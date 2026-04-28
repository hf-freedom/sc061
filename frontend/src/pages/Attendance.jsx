import React, { useState, useEffect } from 'react';
import { Table, Button, DatePicker, Select, message, Card, Space, Statistic, Row, Col, Tag } from 'antd';
import { ClockCircleOutlined, CheckCircleOutlined, LoginOutlined, LogoutOutlined } from '@ant-design/icons';
import { attendanceApi, employeeApi } from '../api';
import dayjs from 'dayjs';

const { Option } = Select;

const Attendance = () => {
  const [attendanceRecords, setAttendanceRecords] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [loading, setLoading] = useState(false);
  const [selectedYear, setSelectedYear] = useState(dayjs().year());
  const [selectedMonth, setSelectedMonth] = useState(dayjs().month() + 1);
  const [selectedEmployee, setSelectedEmployee] = useState(null);

  useEffect(() => {
    loadEmployees();
  }, []);

  useEffect(() => {
    if (selectedEmployee) {
      loadAttendance();
    }
  }, [selectedEmployee, selectedYear, selectedMonth]);

  const loadEmployees = async () => {
    try {
      const res = await employeeApi.getAll();
      setEmployees(res.data || []);
    } catch (error) {
      message.error('加载员工失败: ' + error.message);
    }
  };

  const loadAttendance = async () => {
    if (!selectedEmployee) return;
    setLoading(true);
    try {
      const res = await attendanceApi.getByEmployee(selectedEmployee, selectedYear, selectedMonth);
      setAttendanceRecords(res.data || []);
    } catch (error) {
      message.error('加载考勤失败: ' + error.message);
    } finally {
      setLoading(false);
    }
  };

  const handleCheckIn = async () => {
    if (!selectedEmployee) {
      message.warning('请先选择员工');
      return;
    }
    try {
      await attendanceApi.checkIn(selectedEmployee, dayjs().format('HH:mm:ss'));
      message.success('打卡上班成功');
      loadAttendance();
    } catch (error) {
      message.error('打卡失败: ' + error.message);
    }
  };

  const handleCheckOut = async () => {
    if (!selectedEmployee) {
      message.warning('请先选择员工');
      return;
    }
    try {
      await attendanceApi.checkOut(selectedEmployee, dayjs().format('HH:mm:ss'));
      message.success('打卡下班成功');
      loadAttendance();
    } catch (error) {
      message.error('打卡失败: ' + error.message);
    }
  };

  const stats = {
    present: attendanceRecords.filter((r) => r.status === 'PRESENT').length,
    late: attendanceRecords.filter((r) => r.status === 'LATE').length,
    earlyLeave: attendanceRecords.filter((r) => r.status === 'EARLY_LEAVE').length,
    leave: attendanceRecords.filter((r) => r.status === 'LEAVE').length,
    absent: attendanceRecords.filter((r) => r.status === 'ABSENT').length,
  };

  const getStatusTag = (status) => {
    const statusMap = {
      PRESENT: { text: '正常', color: 'success' },
      LATE: { text: '迟到', color: 'warning' },
      EARLY_LEAVE: { text: '早退', color: 'orange' },
      ABSENT: { text: '缺勤', color: 'error' },
      LEAVE: { text: '请假', color: 'blue' },
      HOLIDAY: { text: '假期', color: 'default' },
      BUSINESS_TRIP: { text: '出差', color: 'purple' },
      WORK_FROM_HOME: { text: '居家', color: 'cyan' },
    };
    const s = statusMap[status] || { text: status, color: 'default' };
    return <Tag color={s.color}>{s.text}</Tag>;
  };

  const columns = [
    {
      title: '日期',
      dataIndex: 'attendanceDate',
      key: 'attendanceDate',
      render: (date) => dayjs(date).format('YYYY-MM-DD'),
    },
    {
      title: '上班打卡',
      dataIndex: 'checkInTime',
      key: 'checkInTime',
      render: (time) => time || '-',
    },
    {
      title: '下班打卡',
      dataIndex: 'checkOutTime',
      key: 'checkOutTime',
      render: (time) => time || '-',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: getStatusTag,
    },
    {
      title: '备注',
      dataIndex: 'remark',
      key: 'remark',
      render: (val) => val || '-',
    },
  ];

  const yearOptions = Array.from({ length: 5 }, (_, i) => dayjs().year() - i);
  const monthOptions = Array.from({ length: 12 }, (_, i) => i + 1);

  return (
    <div>
      <div className="page-header">
        <h2>考勤管理</h2>
      </div>

      <Card size="small" style={{ marginBottom: 16 }}>
        <Space>
          <Select
            style={{ width: 200 }}
            placeholder="选择员工"
            value={selectedEmployee}
            onChange={(val) => setSelectedEmployee(val)}
            showSearch
            optionFilterProp="children"
          >
            {employees.map((emp) => (
              <Option key={emp.id} value={emp.id}>
                {emp.name} ({emp.employeeNo})
              </Option>
            ))}
          </Select>
          <Select
            style={{ width: 120 }}
            value={selectedYear}
            onChange={(val) => setSelectedYear(val)}
          >
            {yearOptions.map((y) => (
              <Option key={y} value={y}>
                {y}年
              </Option>
            ))}
          </Select>
          <Select
            style={{ width: 100 }}
            value={selectedMonth}
            onChange={(val) => setSelectedMonth(val)}
          >
            {monthOptions.map((m) => (
              <Option key={m} value={m}>
                {m}月
              </Option>
            ))}
          </Select>
          <Button icon={<LoginOutlined />} type="primary" onClick={handleCheckIn}>
            上班打卡
          </Button>
          <Button icon={<LogoutOutlined />} onClick={handleCheckOut}>
            下班打卡
          </Button>
        </Space>
      </Card>

      {selectedEmployee && (
        <>
          <Row gutter={[16, 16]} style={{ marginBottom: 16 }}>
            <Col span={4}>
              <Card size="small">
                <Statistic
                  title="正常出勤"
                  value={stats.present}
                  valueStyle={{ color: '#52c41a' }}
                  prefix={<CheckCircleOutlined />}
                />
              </Card>
            </Col>
            <Col span={4}>
              <Card size="small">
                <Statistic
                  title="迟到"
                  value={stats.late}
                  valueStyle={{ color: '#faad14' }}
                  prefix={<ClockCircleOutlined />}
                />
              </Card>
            </Col>
            <Col span={4}>
              <Card size="small">
                <Statistic
                  title="早退"
                  value={stats.earlyLeave}
                  valueStyle={{ color: '#fa8c16' }}
                  prefix={<ClockCircleOutlined />}
                />
              </Card>
            </Col>
            <Col span={4}>
              <Card size="small">
                <Statistic
                  title="请假"
                  value={stats.leave}
                  valueStyle={{ color: '#1890ff' }}
                  prefix={<ClockCircleOutlined />}
                />
              </Card>
            </Col>
            <Col span={4}>
              <Card size="small">
                <Statistic
                  title="缺勤"
                  value={stats.absent}
                  valueStyle={{ color: '#f5222d' }}
                  prefix={<ClockCircleOutlined />}
                />
              </Card>
            </Col>
          </Row>

          <Table
            columns={columns}
            dataSource={attendanceRecords}
            rowKey="id"
            loading={loading}
          />
        </>
      )}
    </div>
  );
};

export default Attendance;
