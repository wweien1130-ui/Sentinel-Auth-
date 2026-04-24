<template>
  <el-dialog
    v-model="dialogVisible"
    :title="dialogTitle"
    width="600px"
    :close-on-click-modal="false"
    @closed="handleClosed"
  >
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="100px"
    >
      <el-form-item label="用户名" prop="username" v-if="!isEditMode">
        <el-input
          v-model="formData.username"
          placeholder="请输入用户名"
        />
      </el-form-item>
      <!-- 编辑模式下显示用户名，但不允许修改 -->
      <el-form-item label="用户名" v-if="isEditMode">
        <div>{{ formData.username }}</div>
      </el-form-item>

      <el-form-item label="密码" prop="userpwd" v-if="!isEditMode">
        <el-input
          v-model="formData.userpwd"
          type="password"
          placeholder="请输入密码"
          show-password
        />
      </el-form-item>
      <!-- 编辑模式下显示提示信息 -->
      <el-form-item label="密码" v-if="isEditMode">
        <div style="font-size: 12px; color: #999;">
          编辑模式下不能修改密码，如需修改请在个人设置中进行
        </div>
      </el-form-item>

      <el-form-item label="姓名" prop="name">
        <el-input
          v-model="formData.name"
          placeholder="请输入姓名"
        />
      </el-form-item>




      <el-form-item label="性别" prop="sex">
        <el-radio-group v-model="formData.sex">
          <el-radio label="男">男</el-radio>
          <el-radio label="女">女</el-radio>
        </el-radio-group>
      </el-form-item>


      <el-form-item label="角色" prop="roleIds">
      <el-select
        v-model="formData.roleIds"
        multiple

        placeholder="请选择角色"
        style="width: 100%"
      >
        <el-option
          v-for="role in roleList"
          :key="role.id"
          :label="role.roleName"
          :value="role.id"
        />
      </el-select>
      </el-form-item>

      <el-form-item label="电话" prop="tel">
        <el-input
          v-model="formData.tel"
          placeholder="请输入电话"
          maxlength="11"
        />
      </el-form-item>

      <el-form-item label="头像">
        <el-upload
          class="avatar-uploader"
          :action="uploadAction"
          :show-file-list="false"
          :http-request="customUpload"
          :on-success="handleAvatarSuccess"
          :before-upload="beforeAvatarUpload"
          accept="image/jpeg,image/png"
        >
          <img
            v-if="formData.headurl"
            :src="formData.headurl"
            class="avatar"
          />
          <el-icon v-else class="avatar-uploader-icon">
            <Plus />
          </el-icon>
        </el-upload>
        <div style="font-size: 12px; color: #999; margin-top: 5px">
          支持 JPG、PNG 格式，大小不超过 2MB
        </div>
      </el-form-item>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
          确定
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { userApi } from '@/api/user-api'
import type { UploadProps } from 'element-plus'
import type { UploadAjaxError } from 'element-plus/es/components/upload/src/ajax'
import { roleApi } from '@/api/role-api'  // 引入角色 API
import { tr } from 'element-plus/es/locales.mjs'
// 定义 emits
const emit = defineEmits(['operation-completed'])

// 对话框显示状态
const dialogVisible = ref(false)
// 是否为编辑模式
const isEditMode = ref(false)
// 提交加载状态
const submitLoading = ref(false)
// 表单引用
const formRef = ref<FormInstance>()
// 头像上传地址
const uploadAction = ref('/myAPI/admin/uploadAvatar')
// 待上传的文件
let pendingFile: File | null = null

// 角色列表
const roleList = ref<any[]>([])


// 表单数据
const formData = reactive({
  id: null as number | null,
  username: '',
  userpwd: '',
  name: '',
  sex: '男',
  tel: '',
  headurl: '',
  roleIds: [] as number[]
})

// 表单验证规则
const formRules: FormRules = {
  username: [
    { required: !isEditMode.value, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  userpwd: [
    { required: !isEditMode.value, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于 6 个字符', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  sex: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ],
  tel: [
    { required: true, message: '请输入电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  roleIds:[
    {
      required:true ,message:'请选择角色',trigger:'blur'
    }
  ]
}

// 对话框标题
const dialogTitle = computed(() => {
  return isEditMode.value ? '编辑用户' : '新增用户'
})

// 打开对话框
const openDialog =async (row?: any) => {
  await loadRoles()
  if (row) {
    isEditMode.value = true
    // 编辑模式，填充表单数据
    formData.id = row.id
    formData.username = row.username
    formData.userpwd = row.userpwd
    formData.name = row.name
    formData.sex = row.sex
    formData.tel = row.tel
    formData.headurl = row.headurl || ''
    //加载用户角色
    await loadUserRoles(row.id)
  } else {
    isEditMode.value = false
    // 新增模式，重置表单
    resetForm()
  }
  dialogVisible.value = true
}


//加载用户的角色
const loadUserRoles = async(userId:number) =>{
  try{
    // TO DO: 调用 API 加载用户角色
    const response = await userApi.queryUserRoles(userId)
    if(response.data){
      // formData.roleIds = response.data.map((item: { id: any }) => Number(item.id))
    formData.roleIds = response.data.map((item: { id: any }) => Number(response.data[0].id))
    }
  }catch(error){
    ElMessage.error('加载用户角色失败'+error)
  }
}





// 重置表单
const resetForm = () => {
  formData.id = null
  formData.username = ''
  formData.userpwd = ''
  formData.name = ''
  formData.sex = '男'
  formData.tel = ''
  formData.headurl = ''
  pendingFile = null
  formRef.value?.clearValidate()
}

// 关闭对话框后处理
const handleClosed = () => {
  resetForm()
}

// 自定义上传方法
const customUpload: UploadProps['httpRequest'] = async (options) => {
  try {
    // 不立即上传，而是保存文件到本地状态
    pendingFile = options.file as File

    // 创建预览 URL
    const previewUrl = URL.createObjectURL(pendingFile)

    // 更新表单和预览
    formData.headurl = previewUrl

    // 触发 success 回调
    options.onSuccess?.(previewUrl)

    ElMessage.success('头像已选择，将在提交表单时上传')
  } catch (error) {
    options.onError?.(error as UploadAjaxError)
    ElMessage.error('选择头像失败')
  }
}

// 上传前验证
const beforeAvatarUpload: UploadProps['beforeUpload'] = (file) => {
  const isImage = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('头像图片只能是 JPG 或 PNG 格式!')
  }
  if (!isLt2M) {
    ElMessage.error('头像图片大小不能超过 2MB!')
  }

  return isImage && isLt2M
}

// 上传成功处理
const handleAvatarSuccess: UploadProps['onSuccess'] = (response, uploadFile) => {
  // 此处不需要处理，因为已经在 customUpload 中处理
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    try {
      submitLoading.value = true

      const params = {
        id: formData.id,
        ...(isEditMode.value ? {} : { username: formData.username }),  // 编辑模式下不包含用户名字段
        ...(isEditMode.value ? {} : { userpwd: formData.userpwd }),  // 编辑模式下不包含密码字段
        name: formData.name,
        sex: formData.sex,
        tel: formData.tel,
        headurl: formData.headurl
      }

      // if (isEditMode.value) {
      //   // 编辑模式
      //   await userApi.update(params, pendingFile || undefined)
      //   ElMessage.success('修改成功')
      // } else {
      //   // 新增模式
      //   await userApi.add(params, pendingFile || undefined)
      //   ElMessage.success('新增成功')
      // }
      let  userId:number
      if(isEditMode.value){
        //编辑模式
        await userApi.update(params,pendingFile || undefined)
        userId = formData.id as number
        ElMessage.success('修改成功')
      }else{
        //新增模式
        const response = await userApi.add(params,pendingFile || undefined)
        userId = response.data //假设返回的是用户id
        ElMessage.success('新增成功')
      }

      //分配角色
      await userApi.assignRoles(userId,formData.roleIds)
      ElMessage.success('分配角色成功')


      dialogVisible.value = false
      emit('operation-completed')
    } catch (error) {
      ElMessage.error(isEditMode.value ? '修改失败' : '新增失败')
      console.error(error)
    } finally {
      submitLoading.value = false
    }
  })
}



//加载角色列表
const loadRoles = async()=>{
  try {
    const response = await roleApi.queryAllList()
    if(response.data){
      roleList.value = response.data
    }
  }catch(error){
    ElMessage.error('加载角色列表失败'+error)
  }
}

onMounted(()=>{
  loadRoles()
})

// 暴露方法给父组件
defineExpose({
  openDialog
})
</script>

<style scoped>
.avatar-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
  width: 150px;
  height: 150px;
}

.avatar-uploader:hover {
  border-color: var(--el-color-primary);
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 150px;
  height: 150px;
  text-align: center;
  line-height: 150px;
}

.avatar {
  width: 150px;
  height: 150px;
  display: block;
  object-fit: cover;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
