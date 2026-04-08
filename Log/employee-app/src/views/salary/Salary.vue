<template>
  <div class="salary">
    <el-card class="salary-card">
      <template #header>
        <div class="card-header">
          <span>工资查询</span>
          <div class="header-actions">
            <el-date-picker
              v-model="selectedMonth"
              type="month"
              placeholder="选择月份"
              @change="getSalarySlip"
            />
          </div>
        </div>
      </template>
      <div class="salary-content" v-if="salarySlip">
        <div class="salary-header">
          <h3>{{ formatMonth(selectedMonth) }}工资条</h3>
          <el-tag :type="salarySlip.status === '已发放' ? 'success' : 'warning'">
            {{ salarySlip.status }}
          </el-tag>
        </div>
        <div class="salary-details">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="基本工资">
              ¥{{ salarySlip.baseSalary.toFixed(2) }}
            </el-descriptions-item>
            <el-descriptions-item label="奖金">
              ¥{{ salarySlip.bonus.toFixed(2) }}
            </el-descriptions-item>
            <el-descriptions-item label="津贴">
              ¥{{ salarySlip.allowance.toFixed(2) }}
            </el-descriptions-item>
            <el-descriptions-item label="扣除">
              ¥{{ salarySlip.deduction.toFixed(2) }}
            </el-descriptions-item>
            <el-descriptions-item label="实发工资" :span="2">
              <span class="total-salary">¥{{ salarySlip.total.toFixed(2) }}</span>
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
      <div class="salary-empty" v-else>
        <el-empty description="暂无工资数据" />
        <el-button type="primary" @click="generateSalarySlip">生成工资条</el-button>
      </div>
    </el-card>

    <el-card class="salary-history-card">
      <template #header>
        <div class="card-header">
          <span>工资历史</span>
          <div class="header-actions">
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始月份"
              end-placeholder="结束月份"
              @change="getSalaryHistory"
              value-format="YYYY-MM"
            />
          </div>
        </div>
      </template>
      <div class="salary-history">
        <el-table :data="salaryHistory" style="width: 100%">
          <el-table-column prop="salaryMonth" label="月份" width="120">
            <template #default="scope">
              {{ formatMonth(scope.row.salaryMonth) }}
            </template>
          </el-table-column>
          <el-table-column prop="baseSalary" label="基本工资" width="120">
            <template #default="scope">
              ¥{{ scope.row.baseSalary.toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column prop="bonus" label="奖金" width="100">
            <template #default="scope">
              ¥{{ scope.row.bonus.toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column prop="allowance" label="津贴" width="100">
            <template #default="scope">
              ¥{{ scope.row.allowance.toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column prop="deduction" label="扣除" width="100">
            <template #default="scope">
              ¥{{ scope.row.deduction.toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column prop="total" label="实发工资" width="120">
            <template #default="scope">
              <span class="table-total">¥{{ scope.row.total.toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.status === '已发放' ? 'success' : 'warning'">
                {{ scope.row.status }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

const selectedMonth = ref(new Date())
const dateRange = ref([])
const salarySlip = ref(null)
const salaryHistory = ref([])

const getSalarySlip = async () => {
  try {
    // 调用API获取工资条
    // const response = await getSalaryByMonth(selectedMonth.value)
    // if (response.code === 200) {
    //   salarySlip.value = response.data
    // }
    
    // 模拟数据
    salarySlip.value = {
      id: 1,
      baseSalary: 5000,
      bonus: 1000,
      allowance: 500,
      deduction: 200,
      total: 6300,
      status: '已发放'
    }
  } catch (error) {
    ElMessage.error('获取工资条失败')
  }
}

const generateSalarySlip = async () => {
  try {
    // 调用API生成工资条
    // const response = await generateSalary(selectedMonth.value)
    // if (response.code === 200) {
      ElMessage.success('工资条生成成功')
      getSalarySlip()
    // } else {
    //   ElMessage.error('生成失败，请重试')
    // }
  } catch (error) {
    ElMessage.error('生成失败，请重试')
  }
}

const getSalaryHistory = async () => {
  if (!dateRange.value || dateRange.value.length !== 2) return
  
  try {
    // 调用API获取工资历史
    // const response = await getSalaryList(dateRange.value[0], dateRange.value[1])
    // if (response.code === 200) {
    //   salaryHistory.value = response.data
    // }
    
    // 模拟数据
    salaryHistory.value = [
      { salaryMonth: '2026-03', baseSalary: 5000, bonus: 1200, allowance: 500, deduction: 200, total: 6500, status: '已发放' },
      { salaryMonth: '2026-02', baseSalary: 5000, bonus: 800, allowance: 500, deduction: 200, total: 6100, status: '已发放' },
      { salaryMonth: '2026-01', baseSalary: 5000, bonus: 1000, allowance: 500, deduction: 200, total: 6300, status: '已发放' }
    ]
  } catch (error) {
    ElMessage.error('获取工资历史失败')
  }
}

const formatMonth = (date: any) => {
  if (typeof date === 'string') {
    return date
  }
  const year = date.getFullYear()
  const month = date.getMonth() + 1
  return `${year}-${month.toString().padStart(2, '0')}`
}

onMounted(() => {
  getSalarySlip()
  // 初始化日期范围为最近3个月
  const end = new Date()
  const start = new Date()
  start.setMonth(start.getMonth() - 3)
  dateRange.value = [start, end]
  getSalaryHistory()
})
</script>

<style lang="less" scoped>
.salary {
  .salary-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .salary-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;

      h3 {
        margin: 0;
        color: #333;
      }
    }

    .total-salary {
      font-size: 20px;
      font-weight: bold;
      color: #409eff;
    }

    .salary-empty {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 40px 0;

      .el-button {
        margin-top: 20px;
      }
    }
  }

  .salary-history-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .table-total {
      font-weight: bold;
      color: #409eff;
    }
  }
}
</style>
