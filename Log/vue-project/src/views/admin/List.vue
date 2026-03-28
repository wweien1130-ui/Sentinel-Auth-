<template>
    <div>
        <el-form :inline="true">


            <el-form-item label="姓名">
                <el-input v-model="queryForm.name" placeholder="姓名" />
            </el-form-item>

            <el-form-item label="电话">
                <el-input v-model="queryForm.tel" placeholder="电话" />
            </el-form-item>

            <el-form-item>
                <el-button @click="onSearch()" type="primary">查询</el-button>
<!--                <el-button @click="add()" type="danger">新增</el-button>-->
                <el-button type="danger" @click="batchDelete()"  :disabled="selectedRows.length === 0">批量删除</el-button>
            </el-form-item>



            <el-divider border-style="dashed" />


              <el-table
                border
                style="width: 100%"
                :header-cell-style="{background: '#f5f7fa'}"
                :data="tableData"
                v-loading="listLoading"
                @selection-change="handleSelectionChange"
              >


              <el-table-column type="selection" width="55" />
                <el-table-column header-align="center" prop="username" align="center" label="用户 名" />
                <el-table-column header-align="center" prop="name" align="center" label="姓名" />
                <el-table-column header-align="center" prop="sex" align="center" label="性别" />
                <el-table-column header-align="center" prop="tel"  align="center"label="电话" />
<!--                <el-table-column header-align="center" prop="headurl" align="center" label="头像" />-->
                <el-table-column header-align="center" align="center" label="角色" width="150">
                  <template #default="scope">
                    <el-tag v-for="role in scope.row.roles" :key="role" size="small" style="margin-right: 4px">
                      {{ role }}
                    </el-tag>
                    <span v-if="!scope.row.roles || scope.row.roles.length === 0" style="color: #999">暂无</span>
                  </template>
                </el-table-column>

              <el-table-column header-align="center" align="center" label="头像">
                <template #default="scope">
                  <el-image
                    v-if="scope.row.headurl"
                    :src="scope.row.headurl"
                    :preview-src-list="[scope.row.headurl]"
                    style="width: 40px; height: 40px; border-radius: 50%; object-fit: cover;"
                    fit="cover"
                    :preview-teleported="true"
                  >
                    <template #error>
                      <div class="image-slot" style="display: flex; align-items: center; justify-content: center; width: 40px; height: 40px; background: #f5f7fa; border-radius: 50%;">
                        <el-icon><Picture /></el-icon>
                      </div>
                    </template>
                  </el-image>
                  <span v-else>暂无头像</span>
                </template>
              </el-table-column>



                <el-table-column header-align="center" label="操作" width="180">
                    <template #default="scope">
                        <div style="display: flex; gap: 8px; justify-content: center">
                            <el-button type="primary" size="small" @click="Edit(scope.row)">编辑</el-button>
                            <el-button type="danger" size="small" @click="deleteItem(scope.row.id)">删除</el-button>
                        </div>
                    </template>
                </el-table-column>
            </el-table>

           <div style="display: flex; justify-content: flex-end; margin-top: 10px;">
                <el-pagination
                    v-model:current-page="queryForm.pagenum"
                    :page-size="queryForm.pafesize"
                    :total="total"
                    layout="prev, pager, next"
                    @current-change="handleCurrentChange"

                />
            </div>
        </el-form>

        <AddorUpdate ref="operateRef" @operation-completed="getList"/>
    </div>
</template>

<script setup lang="ts">
import { adminApi } from '@/api/admin-api'
import { ref,reactive } from 'vue'
import { onMounted } from 'vue'
import { ElMessage, ElMessageBox,ElIcon  } from 'element-plus'
import { Picture } from '@element-plus/icons-vue'

import Constants from '@/utils/constants'
import AddorUpdate from './AddorUpdate.vue'


// 定义管理员类型
interface Admin {
  id: number;
  username: string;
  userpwd: string;
  name: string;
  sex: string;
  tel: string;
  headurl: string;
  roles?:string;
}



// 列表数据
const tableData = ref<Admin[]>([])
// 列表加载状态
const listLoading = ref(false)
// 列表总条数
const total = ref(0)
//定义引用新增或修改组件的响应式变量
const operateRef = ref();


// 选中的行数据
const selectedRows = ref<Admin[]>([]);

// // 当前页码
// const currentPage = ref(1)
// // 每页显示条数
// const pageSize = ref(10)

//表单初始值
const queryFormState={
    name:'',
    tel:'',
    pagenum:1,
    pafesize:Constants.PAGE_SIZE,
}

//表单查询条件对象
const queryForm = reactive({...queryFormState})

async function getList() {
    try {
        listLoading.value = true
        let responseModel = await adminApi.queryPageList(queryForm, queryForm.pagenum,queryForm.pafesize)
        tableData.value = responseModel.data.list
        total.value = Number(responseModel.data.total) || 0

      // 获取每个用户的角色信息
      for (const admin of tableData.value) {
        try {
          const rolesRes = await adminApi.getUserRoles(admin.id)
          admin.roles = rolesRes.data?.map((r: any) => r.roleName) || []
        } catch (e) {
          admin.roles = []
        }
      }

    } catch(err) {
        console.error('获取列表数据失败:', err)
    } finally {
        listLoading.value = false
    }
}

// 分页查询
function onSearch(){
    queryForm.pagenum = 1;
    getList()
}

// 新增
// function add(){
//     operateRef.value.showModel()
// }

// 编辑
function Edit(row : any){
    operateRef.value.showModel(row)
}

// 删除
async function deleteItem(id : number) {
  try {
    // 显示确认对话框
    await ElMessageBox.confirm(
      '此操作将永久删除该管理员, 是否继续?',
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )

    // 调用API删除
    await adminApi.delete(id)
    ElMessage.success('删除成功')

    // 重新获取列表数据
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败：' + (error as Error).message || '未知错误')
    }
    // 用户取消删除，不做任何操作
  }
}

// // 每页显示条数变化
// function handleSizeChange(val: number) {
//     pageSize.value = val
//     // currentPage.value = 1  // 重置到第一页
//     queryForm.pagenum = 1
//     getList()
// }

// 当前页码变化
function handleCurrentChange() {
    // v-model 已经自动更新了 currentPage，直接调用 getList 即可
    getList()
}

function handleSelectionChange(selection : any){
  selectedRows.value=selection;
}

async function batchDelete(){
  if(selectedRows.value.length === 0){
    ElMessage.error('请选择要删除的管理员')
    return;
  }

  try { // 获取选中项的ID数组
    const ids = selectedRows.value.map(item => item.id);

    // 显示确认对话框
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedRows.value.length} 条记录吗？`,
      '警告',
      {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      }
    );

    // 调用API批量删除
    await adminApi.batchDelete(ids);
    ElMessage.success(`成功删除${selectedRows.value.length}条记录`)

    // 清空选择并刷新列表
    selectedRows.value = [];
    getList();
  } catch (e) {
    if(e != 'cancel'){
      console.error('批量删除失败:', e)
      ElMessage.error('批量删除失败：' + (e as Error).message || '未知错误')
    }
    // 用户取消删除，不做任何操作

  }



}

onMounted(getList)
</script>

<style scoped>
.admin-list-page {
    padding: 20px;
}

.admin-content {
    padding: 10px 0;
}
</style>
