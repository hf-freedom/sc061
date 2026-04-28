import React, { useState, useEffect } from 'react';
import { Table, Button, Modal, Form, Input, Select, InputNumber, message, Space, Popconfirm, Tag } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons';
import { positionApi, departmentApi, roleApi } from '../api';

const { Option } = Select;
const { TextArea } = Input;

const Positions = () => {
  const [positions, setPositions] = useState([]);
  const [departments, setDepartments] = useState([]);
  const [roles, setRoles] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalVisible, setModalVisible] = useState(false);
  const [editingPosition, setEditingPosition] = useState(null);
  const [form] = Form.useForm();

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const [posRes, deptRes, roleRes] = await Promise.all([
        positionApi.getAll(),
        departmentApi.getAll(),
        roleApi.getAll(),
      ]);
      setPositions(posRes.data || []);
      setDepartments(deptRes.data || []);
      setRoles(roleRes.data || []);
    } catch (error) {
      message.error('加载数据失败: ' + error.message);
    } finally {
      setLoading(false);
    }
  };

  const flattenDepartments = (depts, result = []) => {
    depts?.forEach((dept) => {
      result.push(dept);
      if (dept.children?.length > 0) {
        flattenDepartments(dept.children, result);
      }
    });
    return result;
  };

  const flatDepts = flattenDepartments(departments);

  const handleAdd = () => {
    setEditingPosition(null);
    form.resetFields();
    setModalVisible(true);
  };

  const handleEdit = (record) => {
    setEditingPosition(record);
    form.setFieldsValue(record);
    setModalVisible(true);
  };

  const handleDelete = async (id) => {
    try {
      await positionApi.delete(id);
      message.success('删除成功');
      loadData();
    } catch (error) {
      message.error('删除失败: ' + error.message);
    }
  };

  const handleSubmit = async (values) => {
    try {
      if (editingPosition) {
        await positionApi.update(editingPosition.id, values);
        message.success('更新成功');
      } else {
        await positionApi.create(values);
        message.success('创建成功');
      }
      setModalVisible(false);
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const columns = [
    {
      title: '岗位名称',
      dataIndex: 'name',
      key: 'name',
    },
    {
      title: '编码',
      dataIndex: 'code',
      key: 'code',
    },
    {
      title: '级别',
      dataIndex: 'level',
      key: 'level',
    },
    {
      title: '薪资范围',
      key: 'salaryRange',
      render: (_, record) =>
        record.baseSalaryMin && record.baseSalaryMax
          ? `¥${record.baseSalaryMin} - ¥${record.baseSalaryMax}`
          : '-',
    },
    {
      title: '状态',
      dataIndex: 'enabled',
      key: 'enabled',
      render: (val) => (
        <Tag color={val ? 'success' : 'default'}>
          {val ? '启用' : '禁用'}
        </Tag>
      ),
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(record)}>
            编辑
          </Button>
          <Popconfirm title="确定删除吗?" onConfirm={() => handleDelete(record.id)}>
            <Button type="link" size="small" danger>
              删除
            </Button>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <div>
      <div className="page-header">
        <h2>岗位管理</h2>
        <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
          新增岗位
        </Button>
      </div>

      <Table
        columns={columns}
        dataSource={positions}
        rowKey="id"
        loading={loading}
      />

      <Modal
        title={editingPosition ? '编辑岗位' : '新增岗位'}
        open={modalVisible}
        onCancel={() => setModalVisible(false)}
        onOk={() => form.submit()}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
        >
          <Form.Item name="name" label="岗位名称" rules={[{ required: true, message: '请输入岗位名称' }]}>
            <Input placeholder="请输入岗位名称" />
          </Form.Item>
          <Form.Item name="code" label="岗位编码">
            <Input placeholder="请输入岗位编码" />
          </Form.Item>
          <Form.Item name="departmentId" label="所属部门">
            <Select placeholder="请选择部门">
              {flatDepts.map((dept) => (
                <Option key={dept.id} value={dept.id}>
                  {dept.name}
                </Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item name="level" label="级别">
            <InputNumber min={1} max={10} style={{ width: '100%' }} placeholder="请输入级别" />
          </Form.Item>
          <Form.Item name="baseSalaryMin" label="最低薪资">
            <InputNumber min={0} precision={2} style={{ width: '100%' }} placeholder="请输入最低薪资" prefix="¥" />
          </Form.Item>
          <Form.Item name="baseSalaryMax" label="最高薪资">
            <InputNumber min={0} precision={2} style={{ width: '100%' }} placeholder="请输入最高薪资" prefix="¥" />
          </Form.Item>
          <Form.Item name="defaultRoleId" label="默认角色">
            <Select placeholder="请选择默认角色">
              {roles.map((role) => (
                <Option key={role.id} value={role.id}>
                  {role.name}
                </Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item name="description" label="描述">
            <TextArea rows={3} placeholder="请输入描述" />
          </Form.Item>
          <Form.Item name="enabled" label="是否启用" valuePropName="checked" initialValue={true}>
            <Select placeholder="请选择">
              <Option value={true}>启用</Option>
              <Option value={false}>禁用</Option>
            </Select>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default Positions;
