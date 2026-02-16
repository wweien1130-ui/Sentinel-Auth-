<template>
  <el-dialog
    v-model="dialogVisible"
    title="新增/编辑管理员"
    width="500"
  >
    <el-form ref="formDefault" :model="form" :rules="rules" label-width="auto" style="max-width: 600px">
      <el-form-item label="用户名" prop="username">
        <el-input v-model="form.username" style="width: 50%" />
      </el-form-item>
      <el-form-item label="密码" prop="userpwd">
        <el-input v-model="form.userpwd" type="password" style="width: 50%"/>
      </el-form-item>
      <el-form-item label="姓名" prop="name">
        <el-input v-model="form.name" style="width: 50%"/>
      </el-form-item>
      <el-form-item label="性别" prop="sex">
        <el-select v-model="form.sex" placeholder="请选择性别" style="width: 50%">
          <el-option label="男" value="男" />
          <el-option label="女" value="女" />
        </el-select>
      </el-form-item>
      <el-form-item label="电话" prop="tel">
        <el-input v-model="form.tel" style="width: 50%"/>
      </el-form-item>
      <el-form-item label="头像" prop="headurl">
        <el-input v-model="form.headurl" style="width: 50%"/>
      </el-form-item>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="onSubmit">
          确认
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '@/api/admin-api'

// 是否显示窗口
const dialogVisible = ref(false)

// 是否为编辑模式(弹框)
const isEditMode = ref(false)

// 表单数据
const form = reactive({
  id: null,
  username: '',
  userpwd: '',
  name: '',
  sex: '',
  tel: '',
  headurl: ''
})

// 表单验证规则
const rules = reactive({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度应在3-20个字符之间', trigger: 'blur' },
  ],
  userpwd: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6个字符', trigger: 'blur' },
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
  ],
  sex: [
    { required: true, message: '请选择性别', trigger: 'change' },
  ],
  tel: [
    { required: true, message: '请输入电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' },
  ],
  headurl: [
    { required: true, message: '请输入头像URL', trigger: 'blur' },
  ],
})

// 表单引用
const formDefault = ref()

// 显示对话框  - 支持新增和编辑模式
function showModel(data = null) {
  if (data) {
    // 编辑模式
    isEditMode.value = true
    // 填充表单数据
    Object.assign(form, data)
  } else {
    // 新增模式
    isEditMode.value = false
    // 重置表单
    resetForm()
  }
  dialogVisible.value = true
}

//  重置表单
function resetForm(){
     Object.keys(form).forEach(key => {
    form[key] = key === 'id' ? null : ''
  })
}



// 提交表单
function onSubmit(){
  if (formDefault.value) {
    formDefault.value.validate((valid : any) => {
      if (valid) {
        // 验证通过，提交数据
        // adminApi.add(form).then(response => {
        //   ElMessage.success('添加成功')
        // 验证通过，根据模式提交数据
        const apiCall = isEditMode.value ? adminApi.update(form) : adminApi.add(form)
        
        apiCall.then(response => {
          ElMessage.success(isEditMode.value ? '编辑成功' : '添加成功')
          dialogVisible.value = false
          // // 重置表单
          // Object.keys(form).forEach(key => {
          //   form[key] = ''
          // })
          // 通知父组件刷新数据
          // emit('refresh') // 如果需要的话
        }).catch(error => {
          // ElMessage.error('添加失败：' + error.message)
                    ElMessage.error((isEditMode.value ? '编辑' : '添加') + '失败：' + error.message)

        })
      } else {
        ElMessage.error('请填写完整的表单信息')
      }
    })
  } else {
    console.error('表单引用未找到')
  }
}

// 公开父组件方法可以调用的方法
defineExpose({
    showModel
})
</script>