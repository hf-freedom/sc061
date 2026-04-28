import React, { useState, useEffect } from 'react';
import {
  Table,
  Button,
  Modal,
  Form,
  Input,
  Select,
  DatePicker,
  InputNumber,
  Tag,
  Space,
  message,
  Popconfirm,
  Steps,
  Card,
  Descriptions,
} from 'antd';
import { PlusOutlined, CheckOutlined, EyeOutlined } from '@ant-design/icons';
import { resignationApi, employeeApi, assetApi } from '../api';
import dayjs from 'dayjs';

const { Option } = Select;
const { TextArea } = Input;

const Resignations = () => {
  const [applications, setApplications] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalVisible, setModalVisible] = useState(false);
  const [detailVisible, setDetailVisible] = useState(false);
  const [selectedApplication, setSelectedApplication] = useState(null);
  const [tasks, setTasks] = useState([]);
  const [form] = Form.useForm();

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const [appRes, empRes] = await Promise.all([
        resignationApi.getAll(),
        employeeApi.getAll(),
      ]);
      setApplications(appRes.data || []);
      setEmployees(empRes.data || []);
    } catch (error) {
      message.error('加载数据失败: ' + error.message);
    } finally {
      setLoading(false);
    }
  };

  const handleAdd = () => {
    form.resetFields();
    setModalVisible(true);
  };

  const handleView = async (record) => {
    setSelectedApplication(record);
    try {
      const res = await resignationApi.getTasks(record.id);
      setTasks(res.data || []);
    } catch (error) {
      message.error('加载交接任务失败: ' + error.message);
    }
    setDetailVisible(true);
  };

  const handleSubmit = async (values) => {
    try {
      await resignationApi.apply({
        ...values,
        expectedLastDate: values.expectedLastDate?.format('YYYY-MM-DD'),
      });
      message.success('申请成功');
      setModalVisible(false);
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const handleApprove = async (id) => {
    try {
      await resignationApi.approve(id, 'system');
      message.success('批准成功');
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const handleCompleteTask = async (taskId) => {
    try {
      await resignationApi.completeTask(taskId);
      message.success('任务完成');
      if (selectedApplication) {
        const res = await resignationApi.getTasks(selectedApplication.id);
        setTasks(res.data || []);
      }
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const handleCompleteResignation = async (id, compensation) => {
    try {
      await resignationApi.complete(id, compensation);
      message.success('离职完成');
      setDetailVisible(false);
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const getStatusTag = (status) => {
    const statusMap = {
      PENDING: { text: '待审批', color: 'warning' },
      APPROVED: { text: '已批准', color: 'processing' },
      IN_HANDOVER: { text: '交接中', color: 'orange' },
      COMPLETED: { text: '已完成', color: 'success' },
      REJECTED: { text: '已拒绝', color: 'error' },
      CANCELLED: { text: '已取消', color: 'default' },
    };
    const s = statusMap[status] || { text: status, color: 'default' };
    return <Tag color={s.color}>{s.text}</Tag>;
  };

  const getTypeTag = (type) => {
    const typeMap = {
      VOLUNTARY: { text: '主动离职', color: 'blue' },
      INVOLUNTARY: { text: '被动离职', color: 'orange' },
      RETIREMENT: { text: '退休', color: 'green' },
      CONTRACT_EXPIRY: { text: '合同到期', color: 'default' },
    };
    const t = typeMap[type] || { text: type, color: 'default' };
    return <Tag color={t.color}>{t.text}</Tag>;
  };

  const getEmployeeName = (employeeId) => {
    const emp = employees.find((e) => e.id === employeeId);
    return emp ? emp.name : employeeId;
  };

  const columns = [
    {
      title: '员工',
      dataIndex: 'employeeId',
      key: 'employeeId',
      render: getEmployeeName,
    },
    {
      title: '离职类型',
      dataIndex: 'type',
      key: 'type',
      render: getTypeTag,
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: getStatusTag,
    },
    {
      title: '申请日期',
      dataIndex: 'applicationDate',
      key: 'applicationDate',
      render: (date) => date ? dayjs(date).format('YYYY-MM-DD') : '-',
    },
    {
      title: '预计最后工作日',
      dataIndex: 'expectedLastDate',
      key: 'expectedLastDate',
      render: (date) => date ? dayjs(date).format('YYYY-MM-DD') : '-',
    },
    {
      title: '资产归还',
      dataIndex: 'assetsReturned',
      key: 'assetsReturned',
      render: (val) => (
        <Tag color={val ? 'success' : 'warning'}>
          {val ? '已归还' : '未归还'}
        </Tag>
      ),
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          <Button type="link" size="small" icon={<EyeOutlined />} onClick={() => handleView(record)}>
            详情
          </Button>
          {record.status === 'PENDING' && (
            <Popconfirm title="确定批准吗?" onConfirm={() => handleApprove(record.id)}>
              <Button type="link" size="small" style={{ color: '#52c41a' }}>
                批准
              </Button>
            </Popconfirm>
          )}
        </Space>
      ),
    },
  ];

  const stepStatus = (app) => {
    if (app.status === 'COMPLETED') return 3;
    if (app.status === 'APPROVED' || app.status === 'IN_HANDOVER') return 1;
    if (app.status === 'PENDING') return 0;
    return 0;
  };

  return (
    <div>
      <div className="page-header">
        <h2>离职管理</h2>
        <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
          发起离职申请
        </Button>
      </div>

      <Table
        columns={columns}
        dataSource={applications}
        rowKey="id"
        loading={loading}
      />

      <Modal
        title="发起离职申请"
        open={modalVisible}
        onCancel={() => setModalVisible(false)}
        onOk={() => form.submit()}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
        >
          <Form.Item name="employeeId" label="选择员工" rules={[{ required: true, message: '请选择员工' }]}>
            <Select placeholder="请选择员工">
              {employees
                .filter((e) => ['FORMAL', 'PROBATION'].includes(e.status))
                .map((emp) => (
                  <Option key={emp.id} value={emp.id}>
                    {emp.name} ({emp.employeeNo})
                  </Option>
                ))}
            </Select>
          </Form.Item>
          <Form.Item name="type" label="离职类型" rules={[{ required: true, message: '请选择离职类型' }]}>
            <Select placeholder="请选择离职类型">
              <Option value="VOLUNTARY">主动离职</Option>
              <Option value="INVOLUNTARY">被动离职</Option>
              <Option value="RETIREMENT">退休</Option>
              <Option value="CONTRACT_EXPIRY">合同到期</Option>
            </Select>
          </Form.Item>
          <Form.Item name="expectedLastDate" label="预计最后工作日">
            <DatePicker style={{ width: '100%' }} placeholder="请选择预计最后工作日" />
          </Form.Item>
          <Form.Item name="reason" label="离职原因">
            <TextArea rows={3} placeholder="请输入离职原因" />
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="离职详情"
        open={detailVisible}
        onCancel={() => setDetailVisible(false)}
        footer={null}
        width={800}
      >
        {selectedApplication && (
          <div>
            <Steps
              current={stepStatus(selectedApplication)}
              items={[
                { title: '申请提交' },
                { title: '审批通过' },
                { title: '交接完成' },
                { title: '离职完成' },
              ]}
              style={{ marginBottom: 24 }}
            />

            <Descriptions bordered column={2} size="small" style={{ marginBottom: 24 }}>
              <Descriptions.Item label="员工">{getEmployeeName(selectedApplication.employeeId)}</Descriptions.Item>
              <Descriptions.Item label="类型">{getTypeTag(selectedApplication.type)}</Descriptions.Item>
              <Descriptions.Item label="状态">{getStatusTag(selectedApplication.status)}</Descriptions.Item>
              <Descriptions.Item label="申请日期">
                {selectedApplication.applicationDate ? dayjs(selectedApplication.applicationDate).format('YYYY-MM-DD') : '-'}
              </Descriptions.Item>
              <Descriptions.Item label="预计最后工作日">
                {selectedApplication.expectedLastDate ? dayjs(selectedApplication.expectedLastDate).format('YYYY-MM-DD') : '-'}
              </Descriptions.Item>
              <Descriptions.Item label="补偿金">
                {selectedApplication.compensation ? `¥${selectedApplication.compensation}` : '-'}
              </Descriptions.Item>
              <Descriptions.Item label="资产归还" span={2}>
                {selectedApplication.assetsReturned ? (
                  <Tag color="success">已归还</Tag>
                ) : (
                  <Tag color="warning">未归还</Tag>
                )}
              </Descriptions.Item>
            </Descriptions>

            <Card title="交接任务" size="small">
              <Table
                dataSource={tasks}
                rowKey="id"
                pagination={false}
                columns={[
                  {
                    title: '任务类型',
                    dataIndex: 'type',
                    key: 'type',
                  },
                  {
                    title: '描述',
                    dataIndex: 'description',
                    key: 'description',
                  },
                  {
                    title: '状态',
                    dataIndex: 'status',
                    key: 'status',
                    render: (status) => (
                      <Tag color={status === 'COMPLETED' ? 'success' : 'warning'}>
                        {status === 'COMPLETED' ? '已完成' : '待完成'}
                      </Tag>
                    ),
                  },
                  {
                    title: '操作',
                    key: 'action',
                    render: (_, record) =>
                      record.status !== 'COMPLETED' ? (
                        <Button
                          type="link"
                          size="small"
                          icon={<CheckOutlined />}
                          onClick={() => handleCompleteTask(record.id)}
                        >
                          完成
                        </Button>
                      ) : null,
                  },
                ]}
              />
            </Card>

            {selectedApplication.status !== 'COMPLETED' && (
              <div style={{ marginTop: 24, textAlign: 'right' }}>
                <Form layout="inline" onFinish={(values) => handleCompleteResignation(selectedApplication.id, values.compensation)}>
                  <Form.Item name="compensation" label="补偿金">
                    <InputNumber min={0} precision={2} prefix="¥" placeholder="请输入补偿金" />
                  </Form.Item>
                  <Form.Item>
                    <Button type="primary" htmlType="submit">
                      完成离职
                    </Button>
                  </Form.Item>
                </Form>
              </div>
            )}
          </div>
        )}
      </Modal>
    </div>
  );
};

export default Resignations;
