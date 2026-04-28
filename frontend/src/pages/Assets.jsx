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
import { PlusOutlined, EditOutlined, DeleteOutlined, SyncOutlined, InboxOutlined } from '@ant-design/icons';
import { assetApi, employeeApi } from '../api';
import dayjs from 'dayjs';

const { Option } = Select;
const { TextArea } = Input;

const Assets = () => {
  const [assets, setAssets] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalVisible, setModalVisible] = useState(false);
  const [assignModalVisible, setAssignModalVisible] = useState(false);
  const [editingAsset, setEditingAsset] = useState(null);
  const [selectedAsset, setSelectedAsset] = useState(null);
  const [form] = Form.useForm();
  const [assignForm] = Form.useForm();

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const [assetRes, empRes] = await Promise.all([
        assetApi.getAll(),
        employeeApi.getAll(),
      ]);
      setAssets(assetRes.data || []);
      setEmployees(empRes.data || []);
    } catch (error) {
      message.error('加载数据失败: ' + error.message);
    } finally {
      setLoading(false);
    }
  };

  const handleAdd = () => {
    setEditingAsset(null);
    form.resetFields();
    setModalVisible(true);
  };

  const handleEdit = (record) => {
    setEditingAsset(record);
    form.setFieldsValue({
      ...record,
      purchaseDate: record.purchaseDate ? dayjs(record.purchaseDate) : null,
    });
    setModalVisible(true);
  };

  const handleAssign = (record) => {
    setSelectedAsset(record);
    assignForm.resetFields();
    setAssignModalVisible(true);
  };

  const handleReturn = async (id) => {
    try {
      await assetApi.returnAsset(id);
      message.success('归还成功');
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const handleSubmit = async (values) => {
    try {
      const formattedValues = {
        ...values,
        purchaseDate: values.purchaseDate?.format('YYYY-MM-DD'),
      };

      if (editingAsset) {
        await assetApi.update(editingAsset.id, formattedValues);
        message.success('更新成功');
      } else {
        await assetApi.create(formattedValues);
        message.success('创建成功');
      }
      setModalVisible(false);
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const handleAssignSubmit = async (values) => {
    try {
      await assetApi.assign(
        selectedAsset.id,
        values.employeeId,
        values.expectedReturnDate?.format('YYYY-MM-DD')
      );
      message.success('分配成功');
      setAssignModalVisible(false);
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const handleDelete = async (id) => {
    try {
      await assetApi.delete(id);
      message.success('删除成功');
      loadData();
    } catch (error) {
      message.error('删除失败: ' + error.message);
    }
  };

  const getStatusTag = (status) => {
    const statusMap = {
      AVAILABLE: { text: '可用', color: 'success' },
      ASSIGNED: { text: '已分配', color: 'processing' },
      REPAIRING: { text: '维修中', color: 'warning' },
      SCRAPPED: { text: '已报废', color: 'default' },
      LOST: { text: '丢失', color: 'error' },
    };
    const s = statusMap[status] || { text: status, color: 'default' };
    return <Tag color={s.color}>{s.text}</Tag>;
  };

  const getEmployeeName = (employeeId) => {
    const emp = employees.find((e) => e.id === employeeId);
    return emp ? emp.name : employeeId;
  };

  const columns = [
    {
      title: '资产编号',
      dataIndex: 'assetNo',
      key: 'assetNo',
    },
    {
      title: '资产名称',
      dataIndex: 'name',
      key: 'name',
    },
    {
      title: '分类',
      dataIndex: 'category',
      key: 'category',
    },
    {
      title: '品牌',
      dataIndex: 'brand',
      key: 'brand',
    },
    {
      title: '型号',
      dataIndex: 'model',
      key: 'model',
    },
    {
      title: '价值',
      dataIndex: 'value',
      key: 'value',
      render: (val) => val ? `¥${val}` : '-',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: getStatusTag,
    },
    {
      title: '领用人',
      dataIndex: 'employeeId',
      key: 'employeeId',
      render: (id) => id ? getEmployeeName(id) : '-',
    },
    {
      title: '领用日期',
      dataIndex: 'assignDate',
      key: 'assignDate',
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
          {record.status === 'AVAILABLE' && (
            <Button type="link" size="small" onClick={() => handleAssign(record)}>
              分配
            </Button>
          )}
          {record.status === 'ASSIGNED' && (
            <Popconfirm title="确定归还吗?" onConfirm={() => handleReturn(record.id)}>
              <Button type="link" size="small" style={{ color: '#52c41a' }}>
                归还
              </Button>
            </Popconfirm>
          )}
          {record.status === 'AVAILABLE' && (
            <Popconfirm title="确定删除吗?" onConfirm={() => handleDelete(record.id)}>
              <Button type="link" size="small" danger>
                删除
              </Button>
            </Popconfirm>
          )}
        </Space>
      ),
    },
  ];

  return (
    <div>
      <div className="page-header">
        <h2>资产管理</h2>
        <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
          新增资产
        </Button>
      </div>

      <Table
        columns={columns}
        dataSource={assets}
        rowKey="id"
        loading={loading}
      />

      <Modal
        title={editingAsset ? '编辑资产' : '新增资产'}
        open={modalVisible}
        onCancel={() => setModalVisible(false)}
        onOk={() => form.submit()}
        width={600}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
        >
          <Form.Item name="name" label="资产名称" rules={[{ required: true, message: '请输入资产名称' }]}>
            <Input placeholder="请输入资产名称" />
          </Form.Item>
          <Form.Item name="category" label="分类">
            <Select placeholder="请选择分类">
              <Option value="电脑">电脑</Option>
              <Option value="外设">外设</Option>
              <Option value="家具">家具</Option>
              <Option value="其他">其他</Option>
            </Select>
          </Form.Item>
          <Form.Item name="brand" label="品牌">
            <Input placeholder="请输入品牌" />
          </Form.Item>
          <Form.Item name="model" label="型号">
            <Input placeholder="请输入型号" />
          </Form.Item>
          <Form.Item name="specification" label="规格">
            <Input placeholder="请输入规格" />
          </Form.Item>
          <Form.Item name="value" label="价值">
            <InputNumber
              min={0}
              precision={2}
              style={{ width: '100%' }}
              placeholder="请输入价值"
              prefix="¥"
            />
          </Form.Item>
          <Form.Item name="purchaseDate" label="购买日期">
            <DatePicker style={{ width: '100%' }} placeholder="请选择购买日期" />
          </Form.Item>
          <Form.Item name="serialNumber" label="序列号">
            <Input placeholder="请输入序列号" />
          </Form.Item>
          <Form.Item name="description" label="描述">
            <TextArea rows={2} placeholder="请输入描述" />
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="分配资产"
        open={assignModalVisible}
        onCancel={() => setAssignModalVisible(false)}
        onOk={() => assignForm.submit()}
      >
        <Form
          form={assignForm}
          layout="vertical"
          onFinish={handleAssignSubmit}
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
          <Form.Item name="expectedReturnDate" label="预计归还日期">
            <DatePicker style={{ width: '100%' }} placeholder="请选择预计归还日期" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default Assets;
