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
} from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, UserAddOutlined } from '@ant-design/icons';
import { employeeApi, departmentApi, positionApi, roleApi } from '../api';
import dayjs from 'dayjs';

const { Option } = Select;
const { TextArea } = Input;

const Employees = () => {
  const [employees, setEmployees] = useState([]);
  const [departments, setDepartments] = useState([]);
  const [positions, setPositions] = useState([]);
  const [roles, setRoles] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalVisible, setModalVisible] = useState(false);
  const [transferModalVisible, setTransferModalVisible] = useState(false);
  const [editingEmployee, setEditingEmployee] = useState(null);
  const [form] = Form.useForm();
  const [transferForm] = Form.useForm();

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const [empRes, deptRes, roleRes] = await Promise.all([
        employeeApi.getAll(),
        departmentApi.getAll(),
        roleApi.getAll(),
      ]);
      setEmployees(empRes.data || []);
      setDepartments(deptRes.data || []);
      setRoles(roleRes.data || []);
    } catch (error) {
      message.error('加载数据失败: ' + error.message);
    } finally {
      setLoading(false);
    }
  };

  const loadPositions = async (deptId) => {
    try {
      const res = await positionApi.getByDepartment(deptId);
      setPositions(res.data || []);
    } catch (error) {
      message.error('加载岗位失败: ' + error.message);
    }
  };

  const handleDepartmentChange = (deptId) => {
    loadPositions(deptId);
  };

  const handleAdd = () => {
    setEditingEmployee(null);
    form.resetFields();
    setModalVisible(true);
  };

  const handleEdit = (record) => {
    setEditingEmployee(record);
    form.setFieldsValue({
      ...record,
      entryDate: record.entryDate ? dayjs(record.entryDate) : null,
      probationEndDate: record.probationEndDate ? dayjs(record.probationEndDate) : null,
    });
    if (record.departmentId) {
      loadPositions(record.departmentId);
    }
    setModalVisible(true);
  };

  const handleSubmit = async (values) => {
    try {
      const formattedValues = {
        ...values,
        entryDate: values.entryDate?.format('YYYY-MM-DD'),
        probationEndDate: values.probationEndDate?.format('YYYY-MM-DD'),
      };

      if (editingEmployee) {
        await employeeApi.update(editingEmployee.id, formattedValues);
        message.success('更新成功');
      } else {
        await employeeApi.create(formattedValues);
        message.success('入职成功');
      }
      setModalVisible(false);
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const handleConfirmProbation = async (id) => {
    try {
      await employeeApi.confirmProbation(id);
      message.success('转正成功');
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const handleInitiateTransfer = (record) => {
    setEditingEmployee(record);
    transferForm.resetFields();
    setTransferModalVisible(true);
  };

  const handleTransferSubmit = async (values) => {
    try {
      await employeeApi.initiateTransfer({
        employeeId: editingEmployee.id,
        ...values,
        effectiveDate: values.effectiveDate?.format('YYYY-MM-DD'),
      });
      message.success('调岗申请已提交');
      setTransferModalVisible(false);
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const handleApproveTransfer = async (employeeId) => {
    try {
      // 获取该员工的调岗记录
      const res = await employeeApi.getTransfers(employeeId);
      const pendingTransfers = (res.data || []).filter(t => t.status === 'PENDING');
      
      if (pendingTransfers.length === 0) {
        message.warning('没有待批准的调岗申请');
        return;
      }

      // 批准最新的调岗申请
      const transferToApprove = pendingTransfers[0];
      await employeeApi.approveTransfer(transferToApprove.id);
      message.success('调岗已批准，员工信息已更新');
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const getStatusTag = (status) => {
    const statusMap = {
      FORMAL: { text: '正式', color: 'success' },
      PROBATION: { text: '试用期', color: 'warning' },
      RESIGNING: { text: '离职中', color: 'orange' },
      RESIGNED: { text: '已离职', color: 'default' },
      TRANSFERRING: { text: '调岗中', color: 'processing' },
      INACTIVE: { text: '非活跃', color: 'default' },
    };
    const s = statusMap[status] || { text: status, color: 'default' };
    return <Tag color={s.color}>{s.text}</Tag>;
  };

  const columns = [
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
      title: '性别',
      dataIndex: 'gender',
      key: 'gender',
      width: 80,
    },
    {
      title: '电话',
      dataIndex: 'phone',
      key: 'phone',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: getStatusTag,
    },
    {
      title: '入职日期',
      dataIndex: 'entryDate',
      key: 'entryDate',
      render: (date) => date ? dayjs(date).format('YYYY-MM-DD') : '-',
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(record)}>
            编辑
          </Button>
          {record.status === 'PROBATION' && (
            <Popconfirm title="确定转正吗?" onConfirm={() => handleConfirmProbation(record.id)}>
              <Button type="link" size="small" style={{ color: '#52c41a' }}>
                转正
              </Button>
            </Popconfirm>
          )}
          {record.status === 'TRANSFERRING' && (
            <Popconfirm title="确定批准调岗吗?" onConfirm={() => handleApproveTransfer(record.id)}>
              <Button type="link" size="small" style={{ color: '#1890ff' }}>
                批准调岗
              </Button>
            </Popconfirm>
          )}
          {['FORMAL', 'PROBATION'].includes(record.status) && (
            <Button type="link" size="small" onClick={() => handleInitiateTransfer(record)}>
              调岗
            </Button>
          )}
        </Space>
      ),
    },
  ];

  const flattenDepartments = (depts, result = []) => {
    depts?.forEach((dept) => {
      result.push(dept);
      if (dept.children?.length > 0) {
        flattenDepartments(dept.children, result);
      }
    });
    return result;
  };

  const flatDepartments = flattenDepartments(departments);

  return (
    <div>
      <div className="page-header">
        <h2>员工管理</h2>
        <Button type="primary" icon={<UserAddOutlined />} onClick={handleAdd}>
          新员工入职
        </Button>
      </div>

      <Table
        columns={columns}
        dataSource={employees}
        rowKey="id"
        loading={loading}
      />

      <Modal
        title={editingEmployee ? '编辑员工信息' : '新员工入职'}
        open={modalVisible}
        onCancel={() => setModalVisible(false)}
        onOk={() => form.submit()}
        width={800}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
        >
          <Form.Item name="name" label="姓名" rules={[{ required: true, message: '请输入姓名' }]}>
            <Input placeholder="请输入姓名" />
          </Form.Item>
          <Form.Item name="gender" label="性别">
            <Select placeholder="请选择性别">
              <Option value="男">男</Option>
              <Option value="女">女</Option>
            </Select>
          </Form.Item>
          <Form.Item name="phone" label="电话">
            <Input placeholder="请输入电话" />
          </Form.Item>
          <Form.Item name="email" label="邮箱">
            <Input placeholder="请输入邮箱" />
          </Form.Item>
          <Form.Item name="idCard" label="身份证号">
            <Input placeholder="请输入身份证号" />
          </Form.Item>
          <Form.Item name="address" label="地址">
            <TextArea rows={2} placeholder="请输入地址" />
          </Form.Item>
          <Form.Item name="departmentId" label="部门">
            <Select placeholder="请选择部门" onChange={handleDepartmentChange}>
              {flatDepartments.map((dept) => (
                <Option key={dept.id} value={dept.id}>
                  {dept.name}
                </Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item name="positionId" label="岗位">
            <Select placeholder="请选择岗位">
              {positions.map((pos) => (
                <Option key={pos.id} value={pos.id}>
                  {pos.name}
                </Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item name="roleId" label="角色">
            <Select placeholder="请选择角色">
              {roles.map((role) => (
                <Option key={role.id} value={role.id}>
                  {role.name}
                </Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item name="entryDate" label="入职日期">
            <DatePicker style={{ width: '100%' }} placeholder="请选择入职日期" />
          </Form.Item>
          <Form.Item name="probationMonths" label="试用期(月)">
            <InputNumber min={0} max={6} style={{ width: '100%' }} placeholder="请输入试用期月数" />
          </Form.Item>
          <Form.Item name="baseSalary" label="基本工资">
            <InputNumber
              min={0}
              precision={2}
              style={{ width: '100%' }}
              placeholder="请输入基本工资"
              prefix="¥"
            />
          </Form.Item>
          <Form.Item name="probationBaseSalary" label="试用期工资">
            <InputNumber
              min={0}
              precision={2}
              style={{ width: '100%' }}
              placeholder="请输入试用期工资"
              prefix="¥"
            />
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="调岗申请"
        open={transferModalVisible}
        onCancel={() => setTransferModalVisible(false)}
        onOk={() => transferForm.submit()}
      >
        <Form
          form={transferForm}
          layout="vertical"
          onFinish={handleTransferSubmit}
        >
          <Form.Item name="reason" label="调岗原因" rules={[{ required: true, message: '请输入调岗原因' }]}>
            <TextArea rows={3} placeholder="请输入调岗原因" />
          </Form.Item>
          <Form.Item name="newDepartmentId" label="新部门" rules={[{ required: true, message: '请选择新部门' }]}>
            <Select placeholder="请选择新部门">
              {flatDepartments.map((dept) => (
                <Option key={dept.id} value={dept.id}>
                  {dept.name}
                </Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item name="newPositionId" label="新岗位" rules={[{ required: true, message: '请选择新岗位' }]}>
            <Select placeholder="请选择新岗位">
              {positions.map((pos) => (
                <Option key={pos.id} value={pos.id}>
                  {pos.name}
                </Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item name="effectiveDate" label="生效日期">
            <DatePicker style={{ width: '100%' }} placeholder="请选择生效日期" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default Employees;
