<template>
  <el-dialog
    v-model="dialogVisible"
    title="编辑管理员"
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

      <el-form-item label="角色" prop="roles">
        <el-select v-model="form.roles" multiple placeholder="请选择角色" style="width: 50%">
          <el-option
            v-for="role in roleList"
            :key="role.id"
            :label="role.roleName"
            :value="role.id"
          />
        </el-select>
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
          <img v-if="imageUrl" :src="imageUrl" class="avatar" />
          <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
        </el-upload>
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
import { Plus } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/userStore'
// 图像只保存在前端，不上传到后端临时目录，确认时才上传到OSS
// import { uploadAvatar, uploadFile } from '@/api/Upload-api'
import type { UploadProps, UploadRawFile } from 'element-plus'
import type {UploadAjaxError} from "element-plus/es/components/upload/src/ajax";
import { roleApi } from '@/api/role-api'

// 定义 emits
const emit = defineEmits(['operationCompleted']);


// 是否显示窗口
const dialogVisible = ref(false)

// 是否为编辑模式(弹框)
const isEditMode = ref(false)

// 用户状态管理
const userStore = useUserStore()

// 头像上传相关状态
const imageUrl = ref('')
const uploadLoading = ref(false)

// 上传配置（不再使用，图像只保存在前端，确认时才上传到OSS）
const uploadAction = ref('/myAPI/admin/uploadAvatar')

// 定义表单数据类型
interface FormData {
  id: number | null
  username: string
  userpwd: string
  name: string
  sex: string
  tel: string
  headurl: string
  roles: number[]
}

// 表单数据
const form = reactive<FormData>({
  id: null,
  username: '',
  userpwd: '',
  name: '',
  sex: '',
  tel: '',
  headurl: '',
  roles: []
})


// 角色列表
const roleList = ref<{ id: number; roleName: string }[]>([])

// 存储待上传的文件
let pendingFile: File | null = null

// 自定义上传方法
const customUpload: UploadProps['httpRequest'] = async (options) => {
  try {
    /*
    // 使用uploadAvatar API函数
    const response = await uploadAvatar(options.file as File)

    // 处理响应
    if (response.status === 200) {
      // 触发success回调
      options.onSuccess?.(response.data)
    } else {
      options.onError?.(<UploadAjaxError>new Error(response.statusText || '上传失败'))
    }*/

    // 不立即上传，而是保存文件到本地状态
    pendingFile = options.file as File

    // 创建预览URL
    const previewUrl = URL.createObjectURL(pendingFile)

    // 更新表单和预览
    form.headurl = previewUrl
    imageUrl.value = previewUrl

    // 触发success回调
    options.onSuccess?.(previewUrl)

    ElMessage.success('头像已选择，将在提交表单时上传')

  } catch (error) {
    options.onError?.(error as UploadAjaxError)
    ElMessage.error('选择头像失败')

  }


}

// 头像上传成功处理
const handleAvatarSuccess: UploadProps['onSuccess'] = (response, uploadFile) => {

  /*
  // 检查响应结构，可能需要根据实际后端返回调整
  if (response && response.data) {
    form.headurl = response.data
    imageUrl.value = response.data
    ElMessage.success('头像上传成功')
    */

  // 现在只是更新UI
  if (typeof response === 'string') {
    form.headurl = response
    imageUrl.value = response
  } else {
    // 如果响应格式不同，尝试直接使用response
    // form.headurl = typeof response === 'string' ? response : URL.createObjectURL(uploadFile.raw!)

    form.headurl = URL.createObjectURL(uploadFile.raw!)
    imageUrl.value = form.headurl
    ElMessage.success('头像上传成功')
  }
  uploadLoading.value = false
}

// 上传前验证
const beforeAvatarUpload: UploadProps['beforeUpload'] = (rawFile) => {
  // 检查文件类型
  const isJPGOrPNG = rawFile.type === 'image/jpeg' || rawFile.type === 'image/png'
  if (!isJPGOrPNG) {
    ElMessage.error('头像必须是 JPG 或 PNG 格式!')
    return false
  }

  // 检查文件大小 (2MB)
  const isLt2M = rawFile.size / 1024 / 1024 < 10
  if (!isLt2M) {
    ElMessage.error('头像大小不能超过 2MB!')
    return false
  }

  uploadLoading.value = true
  return true
}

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
})

// 表单引用
const formDefault = ref()

// 重置表单
function resetForm(){
  Object.keys(form).forEach((key) => {
    const formKey = key as keyof FormData
    if (key === 'id') {
      form[formKey] = null
    } else if (key === 'roles') {
      form[formKey] = []
    } else {
      form[formKey] = ''
    }  })
  imageUrl.value = ''
}

async function showModel(data: any = null) {
  // 1. 无论新增还是编辑，先确保全量角色列表加载完成
  try {
    const rolesRes = await roleApi.queryAllList()
    // 关键点：检查这里是 rolesRes.data 还是 rolesRes.data.list
    roleList.value = rolesRes.data || []
    console.log('1. 全量角色列表加载成功:', roleList.value)
  } catch (e) {
    ElMessage.error('获取角色列表失败')
    return
  }

  if (data) {
    // 编辑模式
    isEditMode.value = true

    // 2. 基础数据回显（先不处理 roles）
    const { roles: rawRoles, ...restData } = data
    Object.assign(form, restData)

    // 3. 关键：将字符串数组 ["访客"] 转换为 ID 数组 [5]
    if (rawRoles && Array.isArray(rawRoles)) {
      console.log('2. 正在处理用户原始角色名称:', rawRoles)

      // 在加载好的全量 roleList 中寻找名称匹配的 ID
      const matchedIds = roleList.value
        .filter(r => rawRoles.includes(r.roleName))
        .map(r => r.id)

      form.roles = matchedIds
      console.log('3. 转换后的角色 ID 列表:', form.roles)
    }

    if (data.headurl) {
      imageUrl.value = data.headurl
    }
  } else {
    // 新增模式
    isEditMode.value = false
    resetForm()
  }
  dialogVisible.value = true

}

// 提交表单
function onSubmit(){
  if (formDefault.value) {
    formDefault.value.validate((valid : any) => {
      if (valid) {

        /*
         验证通过，根据模式提交数据
         编辑模式仍然使用update接口
         新增模式使用addWithAvatar接口，传入当前的头像文件（如果有的话）
         注意：由于我们在上传成功后已将头像路径存储在form.headurl中，
         这里不再需要额外的文件参数，因为头像已经在之前的上传步骤中处理了
         但如果需要在提交时一起上传，可以使用adminApi.add：
      */
        // const apiCall = isEditMode.value ? adminApi.update(form) : adminApi.add(form, pendingFile || undefined)

        /**
         * 编辑模式：如果有新上传的头像文件，和用户信息一起提交，确认时才上传到OSS
         * 新增模式：图像和用户信息一起提交，确认时才上传到OSS
         * **/
        let apiCall;
        if (isEditMode.value) {
          // 编辑模式：如果有新上传的头像文件，和用户信息一起提交
          if (pendingFile) {
            apiCall = adminApi.updateWithAvatar(form, pendingFile);
          } else {
            // 没有新头像，直接更新其他信息
            apiCall = adminApi.update(form);
          }
        } else {
          // 新增模式：图像和用户信息一起提交
          apiCall = adminApi.add(form, pendingFile || undefined);
        }

        apiCall.then(async response => {
          // 清除待上传的文件
          pendingFile = null;

          // 保存用户角色
          try {
            const userId = isEditMode.value ? form.id : response.data
            await adminApi.assignRoles(userId, form.roles)
          } catch (roleError) {
            console.error('保存角色失败:', roleError)
          }

          ElMessage.success(isEditMode.value ? '编辑成功' : '添加成功')
          dialogVisible.value = false
          // 重置表单
          resetForm()
          // 触发操作完成事件，通知父组件刷新列表
          // 延迟发出刷新信号，确保对话框先关闭
          setTimeout(() => {
            emit('operationCompleted')
          }, 100);
        }).catch(error => {

          let errorMessage = '未知错误';

          // 处理响应拦截器 reject 的情况
          // 如果 error.data 存在，说明是业务错误（响应拦截器 reject 的）
          if (error.data) {
            errorMessage = error.data.message || error.data.msg || '操作失败';
          }
          // 标准的 axios 错误格式
          else if (error.response) {
            const responseData = error.response.data;
            if (responseData && typeof responseData === 'object') {
              errorMessage = responseData.message || responseData.msg || `服务器错误 ${error.response.status}`;
            } else {
              errorMessage = `服务器错误 ${error.response.status}`;
            }
          }
          // 网络错误
          else if (error.request) {
            errorMessage = '网络错误，请检查连接';
          }
          // 其他错误
          else {
            errorMessage = error.message || '请求发送失败';
          }

          ElMessage.error((isEditMode.value ? '编辑' : '添加') + '失败：' + errorMessage)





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


import { onMounted } from 'vue'

onMounted(async () => {
  const rolesRes = await roleApi.queryAllList()
  roleList.value = rolesRes.data || [] // 或者是 rolesRes.data.list
})
</script>

<style lang="less" scoped>
.avatar-uploader {
  .el-upload {
    border: 1px dashed var(--el-border-color);
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    transition: var(--el-transition-duration-fast);
  }

  .el-upload:hover {
    border-color: var(--el-color-primary);
  }

  .avatar {
    width: 178px;
    height: 178px;
    display: block;
  }
}
</style>
