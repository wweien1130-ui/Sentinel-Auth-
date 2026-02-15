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
                <el-button type="danger">新增</el-button>
                <el-button type="danger">批量删除</el-button>
            </el-form-item>

            <el-divider border-style="dashed" />

            <el-table border style="width: 100%" :header-cell-style="{background: '#f5f7fa'}" :data="tableData" v-loading="listLoading">
                <el-table-column type="selection" width="55" />
                <el-table-column header-align="center" prop="username" align="center" label="用户名" />
                <el-table-column header-align="center" prop="name" align="center" label="姓名" />
                <el-table-column header-align="center" prop="sex" align="center" label="性别" />
                <el-table-column header-align="center" prop="tel"  align="center"label="电话" />
                <el-table-column header-align="center" prop="headurl" align="center" label="头像" />

                <el-table-column header-align="center" label="操作" width="180">
                    <template #default="scope">
                        <div style="display: flex; gap: 8px; justify-content: center">
                            <el-button type="primary" size="mini">编辑</el-button>
                            <el-button type="danger" size="mini">删除</el-button>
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
                />
            </div>
        </el-form>

        <!-- <AddorUpdate /> -->
    </div>
</template> 

<script setup lang="ts">
import { adminApi } from '@/api/admin-api'
import { ref,reactive } from 'vue'
import { onMounted } from 'vue'


import Constants from '@/utils/constants'
// import AddorUpdate from './AddorUpdate.vue'

// 列表数据
const tableData = ref([])
// 列表加载状态
const listLoading = ref(false)
// 列表总条数
const total = ref(0)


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

// // 新增
// function add(){
//     AddorUpdate.dialogVisible = true
// }

// // 每页显示条数变化
// function handleSizeChange(val: number) {
//     pageSize.value = val
//     // currentPage.value = 1  // 重置到第一页
//     queryForm.pagenum = 1
//     getList()
// }

// // 当前页码变化
// function handleCurrentChange() {
//     // v-model 已经自动更新了 currentPage，直接调用 getList 即可
//     getList()
// }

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