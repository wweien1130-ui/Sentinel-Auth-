<template>
  <div class="permission-container">
    <div class="page-header">
      <h2>权限设置</h2>
      <p>配置系统各模块的访问权限</p>
    </div>

    <div class="permission-content">
      <!-- 角色选择 -->
      <el-card class="role-selector-card">
        <template #header>
          <div class="card-header">
            <span>选择角色</span>
          </div>
        </template>
        <el-select
          v-model="selectedRoleId"
          placeholder="请选择要设置权限的角色"
          style="width: 100%"
          @change="handleRoleChange"
        >
          <el-option
            v-for="role in roleList"
            :key="role.id"
            :label="role.roleName"
            :value="role.id"
          >
            <span style="float: left">{{ role.roleName }}</span>
            <span style="float: right; color: #8492a6; font-size: 13px">
              {{ role.roleCode }}
            </span>
          </el-option>
        </el-select>
      </el-card>

      <!-- 权限树 -->
      <el-card class="permission-tree-card" v-if="selectedRoleId">
        <template #header>
          <div class="card-header">
            <span>权限配置</span>
            <el-button type="primary" size="small" @click="handleExpandAll">
              展开全部
            </el-button>
            <el-button size="small" @click="handleCollapseAll">
              折叠全部
            </el-button>
          </div>
        </template>

        <div class="permission-toolbar">
          <el-checkbox
            v-model="checkAll"
            :indeterminate="isIndeterminate"
            @change="handleCheckAllChange"
          >
            全选/全不选
          </el-checkbox>
          <el-button type="primary" @click="handleSavePermission" :loading="saveLoading">
            保存权限
          </el-button>
        </div>

        <el-tree
          ref="treeRef"
          :data="permissionTree"
          :props="defaultProps"
          show-checkbox
          node-key="id"
          default-expand-all
          :expand-on-click-node="false"
        >
          <template #default="{ node, data }">
            <span class="custom-tree-node">
              <el-icon v-if="data.icon" :size="16" style="margin-right: 5px; vertical-align: middle">
                <component :is="data.icon" />
              </el-icon>
              <span>{{ node.label }}</span>
              <el-tag v-if="data.type" size="small" style="margin-left: 10px">
                {{ getPermissionTypeName(data.type) }}
              </el-tag>
            </span>
          </template>
        </el-tree>
      </el-card>

      <!-- 已选权限列表 -->
      <el-card class="selected-permission-card" v-if="selectedRoleId">
        <template #header>
          <div class="card-header">
            <span>已选权限</span>
            <el-button type="danger" size="small" @click="handleClearSelected">
              清空已选
            </el-button>
          </div>
        </template>

        <el-table :data="selectedPermissions" border style="width: 100%">
          <el-table-column prop="name" label="权限名称" />
          <el-table-column prop="code" label="权限编码" />
          <el-table-column prop="type" label="类型" width="100">
            <template #default="scope">
              <el-tag :type="getPermissionTypeTag(scope.row.type)">
                {{ getPermissionTypeName(scope.row.type) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100" align="center">
            <template #default="scope">
              <el-button
                type="danger"
                size="small"
                @click="handleRemovePermission(scope.row)"
              >
                移除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import type { ElTree } from 'element-plus'
import {
  User,
  Setting,
  Document,
  Menu,
  Lock,
  Key,
  List,
  Plus,
  Delete,
  Edit,
  Search,
  Upload,
  Download,
  Refresh
} from '@element-plus/icons-vue'
import {roleApi} from "@/api/role-api.ts";
import {permissionApi} from "@/api/permission-api.ts";

//角色类型接口
interface Role {
  id:number,
  roleName:string,
  roleCode:string,
}

// 角色列表
/*const roleList = ref([

 /!* { id: 1, roleName: '超级管理员', roleCode: 'super_admin' },
  { id: 2, roleName: '管理员', roleCode: 'admin' },
  { id: 3, roleName: '普通用户', roleCode: 'user' },
  { id: 4, roleName: '访客', roleCode: 'guest' }*!/
])*/
const roleList = ref<Role[]>([])

// 获取角色列表
const loadRoleList = async () => {
  try {
    const res = await roleApi.queryAllList()
    roleList.value = res.data || []
  } catch (error) {
    ElMessage.error('获取角色列表失败')
  }
}

// 获取权限树
const loadPermissionTree = async () => {
  try {
    const res = await permissionApi.queryTreeList()
    permissionTree.value = res.data || []
  } catch (error) {
    ElMessage.error('获取权限树失败')
  }
}


// 选中的角色 ID
const selectedRoleId = ref<number | null>(null)

// 权限树数据
/*
const permissionTree = ref([
  {
    id: 1,
    label: '用户管理',
    icon: 'User',
    type: '菜单',
    children: [
      {
        id: 11,
        label: '用户列表',
        icon: 'List',
        type: '菜单',
        children: [
          { id: 111, label: '查看', type: '按钮' },
          { id: 112, label: '新增', type: '按钮' },
          { id: 113, label: '编辑', type: '按钮' },
          { id: 114, label: '删除', type: '按钮' }
        ]
      },
      {
        id: 12,
        label: '角色管理',
        icon: 'Lock',
        type: '菜单',
        children: [
          { id: 121, label: '查看', type: '按钮' },
          { id: 122, label: '新增', type: '按钮' },
          { id: 123, label: '编辑', type: '按钮' },
          { id: 124, label: '删除', type: '按钮' },
          { id: 125, label: '权限分配', type: '按钮' }
        ]
      },
      {
        id: 13,
        label: '权限设置',
        icon: 'Key',
        type: '菜单',
        children: [
          { id: 131, label: '查看', type: '按钮' },
          { id: 132, label: '配置', type: '按钮' }
        ]
      }
    ]
  },
  {
    id: 2,
    label: '组织管理',
    icon: 'OfficeBuilding',
    type: '菜单',
    children: [
      {
        id: 21,
        label: '组织架构',
        icon: 'User',
        type: '菜单',
        children: [
          { id: 211, label: '查看', type: '按钮' },
          { id: 212, label: '新增', type: '按钮' },
          { id: 213, label: '编辑', type: '按钮' },
          { id: 214, label: '删除', type: '按钮' }
        ]
      },
      {
        id: 22,
        label: '部门管理',
        icon: 'Suitcase',
        type: '菜单',
        children: [
          { id: 221, label: '查看', type: '按钮' },
          { id: 222, label: '新增', type: '按钮' },
          { id: 223, label: '编辑', type: '按钮' },
          { id: 224, label: '删除', type: '按钮' }
        ]
      }
    ]
  },
  {
    id: 3,
    label: '系统设置',
    icon: 'Setting',
    type: '菜单',
    children: [
      {
        id: 31,
        label: '基础设置',
        icon: 'Tools',
        type: '菜单',
        children: [
          { id: 311, label: '查看', type: '按钮' },
          { id: 312, label: '修改', type: '按钮' }
        ]
      },
      {
        id: 32,
        label: '数据备份',
        icon: 'DataBoard',
        type: '菜单',
        children: [
          { id: 321, label: '查看', type: '按钮' },
          { id: 322, label: '备份', type: '按钮' },
          { id: 323, label: '恢复', type: '按钮' },
          { id: 324, label: '删除', type: '按钮' }
        ]
      },
      {
        id: 33,
        label: '系统日志',
        icon: 'Notebook',
        type: '菜单',
        children: [
          { id: 331, label: '查看', type: '按钮' },
          { id: 332, label: '导出', type: '按钮' },
          { id: 333, label: '清理', type: '按钮' }
        ]
      }
    ]
  },
  {
    id: 4,
    label: '管理员信息',
    icon: 'Monitor',
    type: '菜单',
    children: [
      {
        id: 41,
        label: '个人信息',
        icon: 'User',
        type: '菜单',
        children: [
          { id: 411, label: '查看', type: '按钮' },
          { id: 412, label: '修改', type: '按钮' }
        ]
      },
      {
        id: 42,
        label: '操作日志',
        icon: 'Document',
        type: '菜单',
        children: [
          { id: 421, label: '查看', type: '按钮' },
          { id: 422, label: '导出', type: '按钮' }
        ]
      },
      {
        id: 43,
        label: '安全设置',
        icon: 'Lock',
        type: '菜单',
        children: [
          { id: 431, label: '修改密码', type: '按钮' },
          { id: 432, label: '设备管理', type: '按钮' }
        ]
      }
    ]
  }
])
  */
const permissionTree = ref([])




// 树配置
const defaultProps = {
  children: 'children',
  label: 'label'
}

// 树引用
const treeRef = ref<InstanceType<typeof ElTree>>()

// 全选状态
const checkAll = ref(false)
// 半选状态
const isIndeterminate = ref(false)
// 保存加载状态
const saveLoading = ref(false)
// 已选权限列表
const selectedPermissions = ref<any[]>([])

// 获取权限类型标签
const getPermissionTypeTag = (type: string) => {
  const typeMap: Record<string, any> = {
    '菜单': '',
    '按钮': 'warning'
  }
  return typeMap[type] || ''
}


// 获取权限类型中文名称
const getPermissionTypeName = (type: string) => {
  const typeNameMap: Record<string, string> = {
    'MENU': '菜单',
    'menu': '菜单',
    'BUTTON': '按钮',
    'button': '按钮',
    'API': '接口',
    'api': '接口'
  }
  return typeNameMap[type] || type
}

// 处理角色变化
const handleRoleChange = (roleId: number) => {
  ElMessage.success(`已选择角色：${roleList.value.find(r => r.id === roleId)?.roleName}`)
  // 这里应该调用后端接口加载该角色的权限
  loadRolePermissions(roleId)
}

// 加载角色权限
const loadRolePermissions = async(roleId: number) => {
  // 模拟加载权限

 /* selectedPermissions.value = [
    { id: 111, name: '查看', code: 'user:view', type: '按钮' },
    { id: 112, name: '新增', code: 'user:add', type: '按钮' }
  ]*/

  //从后端获取角色的真实权限
  const response =await roleApi.getRolePermissions(roleId)
  const permissionIds = response.data

  // 设置树的选中状态
  if (treeRef.value) {
    treeRef.value.setCheckedKeys(permissionIds)
    // 更新已选权限列表
    updateSelectedPermissions()
  }
}

// 全选/全不选
const handleCheckAllChange = (val: boolean) => {
  if (treeRef.value) {
    if (val) {
      // 获取所有节点
      const allKeys = getAllNodeKeys(permissionTree.value)
      treeRef.value.setCheckedKeys(allKeys)
    } else {
      treeRef.value.setCheckedKeys([])
    }
  }
  updateCheckStatus()
}

// 获取所有节点 ID
const getAllNodeKeys = (nodes: any[]): number[] => {
  let keys: number[] = []
  nodes.forEach(node => {
    keys.push(node.id)
    if (node.children && node.children.length > 0) {
      keys = keys.concat(getAllNodeKeys(node.children))
    }
  })
  return keys
}

// 更新选中状态
const updateCheckStatus = () => {
  if (treeRef.value) {
    const checkedKeys = treeRef.value.getCheckedKeys()
    const halfCheckedKeys = treeRef.value.getHalfCheckedKeys()
    checkAll.value = checkedKeys.length === getAllNodeKeys(permissionTree.value).length
    isIndeterminate.value = checkedKeys.length > 0 && !checkAll.value

    // 更新已选权限列表
    updateSelectedPermissions()
  }
}

// 更新已选权限列表
// 更新已选权限列表
const updateSelectedPermissions = () => {
  if (treeRef.value) {
    const checkedKeys = treeRef.value.getCheckedKeys()
    // 这里应该根据选中的节点 ID 获取对应的权限信息
    selectedPermissions.value = checkedKeys.map((key:any) => {
      const node = findNodeById(permissionTree.value, key)
      return {
        id: node?.id,
        name: node?.name,  // 使用 label 作为显示名称
        code: node?.code,
        type: node?.type
      }
    }).filter(item => item.id)
  }
}

// 根据 ID 查找节点
const findNodeById = (nodes: any[], id: number): any => {
  for (const node of nodes) {
    if (node.id === id) return node
    if (node.children) {
      const found = findNodeById(node.children, id)
      if (found) return found
    }
  }
  return null
}

// 展开全部
const handleExpandAll = () => {
  if (treeRef.value && treeRef.value.store && treeRef.value.store.nodesMap) {
    Object.values(treeRef.value.store.nodesMap).forEach((node: any) => {
      node.expanded = true
    })
  }
}

// 折叠全部
const handleCollapseAll = () => {
  if (treeRef.value && treeRef.value.store && treeRef.value.store.nodesMap) {
    Object.values(treeRef.value.store.nodesMap).forEach((node: any) => {
      node.expanded = false
    })
  }
}
// 保存权限
const handleSavePermission = async  () => {
  if (!selectedRoleId.value) {
    ElMessage.warning('请先选择角色')
    return
  }

  if (treeRef.value) {
    const checkedKeys = treeRef.value.getCheckedKeys()
    // 转换为 number 数组
    const permissionIds = checkedKeys.map(key => Number(key))
    saveLoading.value = true

    // // 模拟保存
    // setTimeout(() => {
    //   saveLoading.value = false
    //   ElMessage.success('权限保存成功')
    // }, 1000)
    try {
      // 调用后端接口保存权限分配
      const response = await roleApi.assignPermissions(selectedRoleId.value, permissionIds)
      if (response.code === 200) {
        ElMessage.success('权限保存成功')
      } else {
        ElMessage.error(response.message || '权限保存失败')
      }
    } catch (error) {
      console.error('保存权限失败:', error)
      ElMessage.error('权限保存失败')
    } finally {
      saveLoading.value = false
    }
  }
}


// 清空已选
const handleClearSelected = () => {
  if (treeRef.value) {
    treeRef.value.setCheckedKeys([])
    updateCheckStatus()
    ElMessage.success('已清空已选权限')
  }
}

// 移除单个权限
const handleRemovePermission = (permission: any) => {
  if (treeRef.value) {
    const checkedKeys = treeRef.value.getCheckedKeys()
    const index = checkedKeys.indexOf(permission.id)
    if (index > -1) {
      checkedKeys.splice(index, 1)
      treeRef.value.setCheckedKeys(checkedKeys)
      updateCheckStatus()
      ElMessage.success('已移除该权限')
    }
  }
}

// 应该是这样获取数据
onMounted(async () => {
  await Promise.all([
    loadRoleList(),
    loadPermissionTree()
  ])
})
</script>

<style scoped>
.permission-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0 0 10px 0;
  font-size: 24px;
  color: #303133;
}

.page-header p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.permission-content {
  display: grid;
  grid-template-columns: 1fr;
  gap: 20px;
}

.role-selector-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.permission-tree-card {
  margin-bottom: 20px;
}

.permission-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.custom-tree-node {
  flex: 1;
  display: flex;
  align-items: center;
  font-size: 14px;
}

.selected-permission-card {
  margin-bottom: 20px;
}
</style>
