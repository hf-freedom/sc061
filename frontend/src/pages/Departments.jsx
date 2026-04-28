import React, { useState, useEffect } from 'react';
import {
  Tree,
  Button,
  Modal,
  Form,
  Input,
  InputNumber,
  Switch,
  Select,
  message,
  Space,
} from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons';
import { departmentApi } from '../api';

const { TextArea } = Input;
const { Option } = Select;

const Departments = () => {
  const [departments, setDepartments] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalVisible, setModalVisible] = useState(false);
  const [editingDept, setEditingDept] = useState(null);
  const [selectedKey, setSelectedKey] = useState(null);
  const [form] = Form.useForm();

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const res = await departmentApi.getAll();
      setDepartments(res.data || []);
    } catch (error) {
      message.error('加载数据失败: ' + error.message);
    } finally {
      setLoading(false);
    }
  };

  const convertToTreeData = (depts) => {
    return depts?.map((dept) => ({
      key: dept.id,
      title: dept.name,
      children: dept.children?.length > 0 ? convertToTreeData(dept.children) : undefined,
    })) || [];
  };

  const findDeptById = (depts, id) => {
    for (const dept of depts) {
      if (dept.id === id) return dept;
      if (dept.children?.length > 0) {
        const found = findDeptById(dept.children, id);
        if (found) return found;
      }
    }
    return null;
  };

  const handleSelect = (selectedKeys) => {
    if (selectedKeys?.length > 0) {
      setSelectedKey(selectedKeys[0]);
    }
  };

  const handleAdd = () => {
    setEditingDept(null);
    form.resetFields();
    form.setFieldsValue({
      parentId: selectedKey || 'dept_root',
      enabled: true,
    });
    setModalVisible(true);
  };

  const handleEdit = () => {
    if (!selectedKey) {
      message.warning('请先选择一个部门');
      return;
    }
    const dept = findDeptById(departments, selectedKey);
    if (dept) {
      setEditingDept(dept);
      form.setFieldsValue(dept);
      setModalVisible(true);
    }
  };

  const handleDelete = () => {
    if (!selectedKey) {
      message.warning('请先选择一个部门');
      return;
    }
    Modal.confirm({
      title: '确认删除',
      content: '确定要删除该部门吗？如果有子部门或员工将无法删除。',
      onOk: async () => {
        try {
          await departmentApi.delete(selectedKey);
          message.success('删除成功');
          setSelectedKey(null);
          loadData();
        } catch (error) {
          message.error('删除失败: ' + error.message);
        }
      },
    });
  };

  const handleSubmit = async (values) => {
    try {
      if (editingDept) {
        await departmentApi.update(editingDept.id, values);
        message.success('更新成功');
      } else {
        await departmentApi.create(values);
        message.success('创建成功');
      }
      setModalVisible(false);
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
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

  const treeData = convertToTreeData(departments);
  const flatDepts = flattenDepartments(departments);

  return (
    <div>
      <div className="page-header">
        <h2>组织架构</h2>
        <Space>
          <Button icon={<PlusOutlined />} onClick={handleAdd}>
            新增部门
          </Button>
          <Button icon={<EditOutlined />} onClick={handleEdit}>
            编辑
          </Button>
          <Button icon={<DeleteOutlined />} danger onClick={handleDelete}>
            删除
          </Button>
        </Space>
      </div>

      <div style={{ display: 'flex', gap: 24 }}>
        <div style={{ width: 300, padding: 16, border: '1px solid #f0f0f0', borderRadius: 8 }}>
          <h3 style={{ marginBottom: 16 }}>部门树</h3>
          <Tree
            treeData={treeData}
            defaultExpandAll
            onSelect={handleSelect}
            selectedKeys={selectedKey ? [selectedKey] : []}
          />
        </div>

        {selectedKey && (
          <div style={{ flex: 1, padding: 16, border: '1px solid #f0f0f0', borderRadius: 8 }}>
            <h3 style={{ marginBottom: 16 }}>部门详情</h3>
            {(() => {
              const dept = findDeptById(departments, selectedKey);
              if (dept) {
                return (
                  <div>
                    <p><strong>部门名称:</strong> {dept.name}</p>
                    <p><strong>部门编码:</strong> {dept.code || '-'}</p>
                    <p><strong>排序:</strong> {dept.sort || '-'}</p>
                    <p><strong>启用状态:</strong> {dept.enabled ? '启用' : '禁用'}</p>
                    <p><strong>描述:</strong> {dept.description || '-'}</p>
                    <p><strong>创建时间:</strong> {dept.createTime}</p>
                  </div>
                );
              }
              return null;
            })()}
          </div>
        )}
      </div>

      <Modal
        title={editingDept ? '编辑部门' : '新增部门'}
        open={modalVisible}
        onCancel={() => setModalVisible(false)}
        onOk={() => form.submit()}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
        >
          <Form.Item name="name" label="部门名称" rules={[{ required: true, message: '请输入部门名称' }]}>
            <Input placeholder="请输入部门名称" />
          </Form.Item>
          <Form.Item name="code" label="部门编码">
            <Input placeholder="请输入部门编码" />
          </Form.Item>
          <Form.Item name="parentId" label="上级部门">
            <Select placeholder="请选择上级部门">
              {flatDepts.map((dept) => (
                <Option key={dept.id} value={dept.id}>
                  {dept.name}
                </Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item name="sort" label="排序">
            <InputNumber min={0} style={{ width: '100%' }} placeholder="请输入排序" />
          </Form.Item>
          <Form.Item name="description" label="描述">
            <TextArea rows={3} placeholder="请输入描述" />
          </Form.Item>
          <Form.Item name="enabled" label="是否启用" valuePropName="checked">
            <Switch />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default Departments;
