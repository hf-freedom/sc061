import React, { useState, useEffect } from 'react';
import { Table, Button, Select, InputNumber, Modal, Form, message, Card, Tag, Descriptions } from 'antd';
import { PlusOutlined, CalculatorOutlined, EyeOutlined } from '@ant-design/icons';
import { salaryApi, employeeApi } from '../api';
import dayjs from 'dayjs';

const { Option } = Select;

const Salaries = () => {
  const [salaryRecords, setSalaryRecords] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [loading, setLoading] = useState(false);
  const [selectedYear, setSelectedYear] = useState(dayjs().year());
  const [selectedMonth, setSelectedMonth] = useState(dayjs().month() + 1);
  const [calculateModalVisible, setCalculateModalVisible] = useState(false);
  const [detailVisible, setDetailVisible] = useState(false);
  const [selectedRecord, setSelectedRecord] = useState(null);
  const [form] = Form.useForm();

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const [salaryRes, empRes] = await Promise.all([
        salaryApi.getAll(),
        employeeApi.getAll(),
      ]);
      setSalaryRecords(salaryRes.data || []);
      setEmployees(empRes.data || []);
    } catch (error) {
      message.error('加载数据失败: ' + error.message);
    } finally {
      setLoading(false);
    }
  };

  const getEmployeeName = (employeeId) => {
    const emp = employees.find((e) => e.id === employeeId);
    return emp ? emp.name : employeeId;
  };

  const handleCalculate = () => {
    form.resetFields();
    form.setFieldsValue({
      year: selectedYear,
      month: selectedMonth,
    });
    setCalculateModalVisible(true);
  };

  const handleView = (record) => {
    setSelectedRecord(record);
    setDetailVisible(true);
  };

  const handleCalculateSubmit = async (values) => {
    try {
      await salaryApi.calculate(values.employeeId, values.year, values.month);
      message.success('计算成功');
      setCalculateModalVisible(false);
      loadData();
    } catch (error) {
      message.error('计算失败: ' + error.message);
    }
  };

  const columns = [
    {
      title: '员工',
      dataIndex: 'employeeId',
      key: 'employeeId',
      render: getEmployeeName,
    },
    {
      title: '年月',
      key: 'yearMonth',
      render: (_, record) => `${record.year}年${record.month}月`,
    },
    {
      title: '基本工资',
      dataIndex: 'baseSalary',
      key: 'baseSalary',
      render: (val) => `¥${val || 0}`,
    },
    {
      title: '绩效工资',
      dataIndex: 'performanceSalary',
      key: 'performanceSalary',
      render: (val) => `¥${val || 0}`,
    },
    {
      title: '总收入',
      dataIndex: 'totalIncome',
      key: 'totalIncome',
      render: (val) => <span style={{ color: '#52c41a' }}>¥{val || 0}</span>,
    },
    {
      title: '总扣款',
      dataIndex: 'totalDeduction',
      key: 'totalDeduction',
      render: (val) => <span style={{ color: '#ff4d4f' }}>¥{val || 0}</span>,
    },
    {
      title: '实发工资',
      dataIndex: 'netSalary',
      key: 'netSalary',
      render: (val) => <strong style={{ color: '#1890ff' }}>¥{val || 0}</strong>,
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (val) => (
        <Tag color={val === 'CALCULATED' ? 'processing' : 'success'}>
          {val === 'CALCULATED' ? '已计算' : val}
        </Tag>
      ),
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Button type="link" size="small" icon={<EyeOutlined />} onClick={() => handleView(record)}>
          详情
        </Button>
      ),
    },
  ];

  const yearOptions = Array.from({ length: 5 }, (_, i) => dayjs().year() - i);
  const monthOptions = Array.from({ length: 12 }, (_, i) => i + 1);

  return (
    <div>
      <div className="page-header">
        <h2>薪资管理</h2>
        <Button type="primary" icon={<CalculatorOutlined />} onClick={handleCalculate}>
          计算薪资
        </Button>
      </div>

      <Card size="small" style={{ marginBottom: 16 }}>
        <Form layout="inline">
          <Form.Item label="年份">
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
          </Form.Item>
          <Form.Item label="月份">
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
          </Form.Item>
        </Form>
      </Card>

      <Table
        columns={columns}
        dataSource={salaryRecords}
        rowKey="id"
        loading={loading}
      />

      <Modal
        title="计算薪资"
        open={calculateModalVisible}
        onCancel={() => setCalculateModalVisible(false)}
        onOk={() => form.submit()}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleCalculateSubmit}
        >
          <Form.Item name="employeeId" label="选择员工" rules={[{ required: true, message: '请选择员工' }]}>
            <Select placeholder="请选择员工" showSearch optionFilterProp="children">
              {employees
                .filter((e) => ['FORMAL', 'PROBATION'].includes(e.status))
                .map((emp) => (
                  <Option key={emp.id} value={emp.id}>
                    {emp.name} ({emp.employeeNo})
                  </Option>
                ))}
            </Select>
          </Form.Item>
          <Form.Item name="year" label="年份" rules={[{ required: true, message: '请选择年份' }]}>
            <Select placeholder="请选择年份">
              {yearOptions.map((y) => (
                <Option key={y} value={y}>
                  {y}年
                </Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item name="month" label="月份" rules={[{ required: true, message: '请选择月份' }]}>
            <Select placeholder="请选择月份">
              {monthOptions.map((m) => (
                <Option key={m} value={m}>
                  {m}月
                </Option>
              ))}
            </Select>
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="薪资详情"
        open={detailVisible}
        onCancel={() => setDetailVisible(false)}
        footer={null}
        width={700}
      >
        {selectedRecord && (
          <div>
            <Descriptions bordered column={2} size="small">
              <Descriptions.Item label="员工">{getEmployeeName(selectedRecord.employeeId)}</Descriptions.Item>
              <Descriptions.Item label="年月">
                {selectedRecord.year}年{selectedRecord.month}月
              </Descriptions.Item>
              <Descriptions.Item label="计算日期">
                {selectedRecord.calculateDate ? dayjs(selectedRecord.calculateDate).format('YYYY-MM-DD') : '-'}
              </Descriptions.Item>
              <Descriptions.Item label="状态">
                <Tag color="processing">{selectedRecord.status}</Tag>
              </Descriptions.Item>
            </Descriptions>

            <h4 style={{ marginTop: 16, marginBottom: 8 }}>收入明细</h4>
            <Descriptions bordered column={2} size="small">
              <Descriptions.Item label="基本工资">¥{selectedRecord.baseSalary || 0}</Descriptions.Item>
              <Descriptions.Item label="绩效工资">¥{selectedRecord.performanceSalary || 0}</Descriptions.Item>
              <Descriptions.Item label="津贴">¥{selectedRecord.allowance || 0}</Descriptions.Item>
              <Descriptions.Item label="奖金">¥{selectedRecord.bonus || 0}</Descriptions.Item>
              <Descriptions.Item label="加班费">¥{selectedRecord.overtimePay || 0}</Descriptions.Item>
              <Descriptions.Item label="其他收入">¥{selectedRecord.otherIncome || 0}</Descriptions.Item>
              <Descriptions.Item label="总收入" span={2}>
                <span style={{ color: '#52c41a', fontWeight: 'bold' }}>¥{selectedRecord.totalIncome || 0}</span>
              </Descriptions.Item>
            </Descriptions>

            <h4 style={{ marginTop: 16, marginBottom: 8 }}>扣款明细</h4>
            <Descriptions bordered column={2} size="small">
              <Descriptions.Item label="社保(个人)">¥{selectedRecord.socialSecurityPersonal || 0}</Descriptions.Item>
              <Descriptions.Item label="社保(公司)">¥{selectedRecord.socialSecurityCompany || 0}</Descriptions.Item>
              <Descriptions.Item label="公积金(个人)">¥{selectedRecord.housingFundPersonal || 0}</Descriptions.Item>
              <Descriptions.Item label="公积金(公司)">¥{selectedRecord.housingFundCompany || 0}</Descriptions.Item>
              <Descriptions.Item label="个人所得税">¥{selectedRecord.individualIncomeTax || 0}</Descriptions.Item>
              <Descriptions.Item label="其他扣款">¥{selectedRecord.otherDeduction || 0}</Descriptions.Item>
              <Descriptions.Item label="总扣款(个人)" span={2}>
                <span style={{ color: '#ff4d4f', fontWeight: 'bold' }}>¥{selectedRecord.totalDeduction || 0}</span>
              </Descriptions.Item>
            </Descriptions>

            <h4 style={{ marginTop: 16, marginBottom: 8 }}>考勤信息</h4>
            <Descriptions bordered column={3} size="small">
              <Descriptions.Item label="标准工作日">{selectedRecord.workDays}天</Descriptions.Item>
              <Descriptions.Item label="实际出勤">{selectedRecord.actualWorkDays}天</Descriptions.Item>
              <Descriptions.Item label="请假天数">{selectedRecord.leaveDays}天</Descriptions.Item>
            </Descriptions>

            <Card
              style={{ marginTop: 16, background: '#f6ffed', border: '1px solid #b7eb8f' }}
              size="small"
            >
              <div style={{ textAlign: 'center' }}>
                <span style={{ fontSize: 16 }}>实发工资: </span>
                <span style={{ fontSize: 28, fontWeight: 'bold', color: '#52c41a' }}>
                  ¥{selectedRecord.netSalary || 0}
                </span>
              </div>
            </Card>
          </div>
        )}
      </Modal>
    </div>
  );
};

export default Salaries;
