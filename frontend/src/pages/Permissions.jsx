import React, { useState, useEffect } from 'react';
import { Tree, Button, Modal, Form, Input, Select, InputNumber, message, Space, Card } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons';
import { permissionApi } from '../api';

const { Option } = Select;
const { TextArea } = Input;

const Permissions = () => {
  const [permissions, setPermissions] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalVisible, setModalVisible] = useState(false);
  const [editingPermission, setEditingPermission] = useState(null);
  const [selectedKey, setSelectedKey] = useState(null);
  const [form] = Form.useForm();

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const res = await permissionApi.getAll();
      setPermissions(res.data || []);
    } catch (error) {
      message.error('加载数据失败: ' + error.message);
    } finally {
      setLoading(false);
    }
  };

  const convertToTreeData = (perms) => {
    return perms?.map((p) => ({
      key: p.id,
      title: p.name,
      children: p.children?.length > 0 ? convertToTreeData(p.children) : undefined,
    })) || [];
  };

  const findPermissionById = (perms, id) => {
    for (const p of perms) {
      if (p.id === id) return p;
      if (p.children?.length > 0) {
        const found = findPermissionById(p.children, id);
        if (found) return found;
      }
    }
    return null;
  };

  const flattenPermissions = (perms, result = []) => {
    perms?.forEach((p) => {
      result.push(p);
      if (p.children?.length > 0) {
        flattenPermissions(p.children, result);
      }
    });
    return result;
  };

  const treeData = convertToTreeData(permissions);
  const flatPerms = flattenPermissions(permissions);

  const handleSelect = (selectedKeys) => {
    if (selectedKeys?.length > 0) {
      setSelectedKey(selectedKeys[0]);
    }
  };

  const handleAdd = () => {
    setEditingPermission(null);
    form.resetFields();
    form.setFieldsValue({
      parentId: selectedKey || '',
      enabled: true,
    });
    setModalVisible(true);
  };

  const handleEdit = () => {
    if (!selectedKey) {
      message.warning('请先选择一个权限');
      return;
    }
    const perm = findPermissionById(permissions, selectedKey);
    if (perm) {
      setEditingPermission(perm);
      form.setFieldsValue(perm);
      setModalVisible(true);
    }
  };

  const handleDelete = () => {
    if (!selectedKey) {
      message.warning('请先选择一个权限');
      return;
    }
    Modal.confirm({
      title: '确认删除',
      content: '确定要删除该权限吗？',
      onOk: async () => {
        try {
          await permissionApi.delete(selectedKey);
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
      if (editingPermission) {
        await permissionApi.update(editingPermission.id, values);
        message.success('更新成功');
      } else {
        await permissionApi.create(values);
        message.success('创建成功');
      }
      setModalVisible(false);
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  return (
    <div>
      <div className="page-header">
        <h2>权限管理</h2>
        <Space>
          <Button icon={<PlusOutlined />} onClick={handleAdd}>
            新增权限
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
          <h3 style={{ marginBottom: 16 }}>权限树</h3>
          <Tree
            treeData={treeData}
            defaultExpandAll
            onSelect={handleSelect}
            selectedKeys={selectedKey ? [selectedKey] : []}
          />
        </div>

        {selectedKey && (
          <div style={{ flex: 1, padding: 16, border: '1px solid #f0f0f0', borderRadius: 8 }}>
            <h3 style={{ marginBottom: 16 }}>权限详情</h3>
            {(() => {
              const perm = findPermissionById(permissions, selectedKey);
              if (perm) {
                return (
                  <div>
                    <p><strong>权限名称:</strong> {perm.name}</p>
                    <p><strong>权限编码:</strong> {perm.code || '-'}</p>
                    <p><strong>类型:</strong> {perm.type || '-'}</p>
                    <p><strong>路径:</strong> {perm.path || '-'}</p>
                    <p><strong>排序:</strong> {perm.sort || '-'}</p>
                    <p><strong>启用状态:</strong> {perm.enabled ? '启用' : '禁用'}</p>
                    <p><strong>描述:</strong> {perm.description || '-'}</p>
                  </div>
                );
              }
              return null;
            })()}
          </div>
        )}
      </div>

      <Modal
        title={editingPermission ? '编辑权限' : '新增权限'}
        open={modalVisible}
        onCancel={() => setModalVisible(false)}
        onOk={() => form.submit()}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
        >
          <Form.Item name="name" label="权限名称" rules={[{ required: true, message: '请输入权限名称' }]}>
            <Input placeholder="请输入权限名称" />
          </Form.Item>
          <Form.Item name="code" label="权限编码">
            <Input placeholder="请输入权限编码" />
          </Form.Item>
          <Form.Item name="parentId" label="上级权限">
            <Select placeholder="请选择上级权限">
              <Option value="">根级</Option>
              {flatPerms.map((perm) => (
                <Option key={perm.id} value={perm.id}>
                  {perm.name}
                </Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item name="type" label="类型">
            <Select placeholder="请选择类型">
              <Option value="menu">菜单</Option>
              <Option value="button">按钮</Option>
              <Option value="api">接口</Option>
            </Select>
          </Form.Item>
          <Form.Item name="path" label="路径">
            <Input placeholder="请输入路径" />
          </Form.Item>
          <Form.Item name="sort" label="排序">
            <InputNumber min={0} style={{ width: '100%' }} placeholder="请输入排序" />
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

export default Permissions;
