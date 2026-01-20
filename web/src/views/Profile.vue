<template>
  <div class="page-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card>
          <div class="profile-header">
            <el-upload class="avatar-uploader" :show-file-list="false" :http-request="uploadAvatar">
              <el-avatar :size="100" :src="userInfo?.avatar ? `/association/file/view/${userInfo.avatar}` : ''">
                {{ userInfo?.name?.charAt(0) }}
              </el-avatar>
              <div class="avatar-mask"><el-icon><Camera /></el-icon></div>
            </el-upload>
            <h3>{{ userInfo?.name }}</h3>
            <p>{{ ['系统管理员', '社团管理员', '普通用户'][userInfo?.type] }}</p>
          </div>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="用户名">{{ userInfo?.userName }}</el-descriptions-item>
            <el-descriptions-item label="性别">{{ userInfo?.gender }}</el-descriptions-item>
            <el-descriptions-item label="年龄">{{ userInfo?.age }}</el-descriptions-item>
            <el-descriptions-item label="电话">{{ userInfo?.phone }}</el-descriptions-item>
            <el-descriptions-item label="地址">{{ userInfo?.address }}</el-descriptions-item>
            <el-descriptions-item label="注册时间">{{ userInfo?.createTime }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card>
          <template #header>修改个人信息</template>
          <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="form.name" />
            </el-form-item>
            <el-form-item label="性别">
              <el-radio-group v-model="form.gender">
                <el-radio label="男">男</el-radio>
                <el-radio label="女">女</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="年龄">
              <el-input-number v-model="form.age" :min="1" :max="120" />
            </el-form-item>
            <el-form-item label="电话">
              <el-input v-model="form.phone" />
            </el-form-item>
            <el-form-item label="地址">
              <el-input v-model="form.address" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSave" :loading="saveLoading">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-card>
        <el-card style="margin-top: 20px">
          <template #header>修改密码</template>
          <el-form :model="pwdForm" :rules="pwdRules" ref="pwdFormRef" label-width="80px">
            <el-form-item label="新密码" prop="password">
              <el-input v-model="pwdForm.password" type="password" show-password />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPwd">
              <el-input v-model="pwdForm.confirmPwd" type="password" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleChangePwd" :loading="pwdLoading">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { updateUserInfo, updatePassword, uploadAvatar as uploadAvatarApi } from '../api'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo)

const formRef = ref()
const saveLoading = ref(false)
const form = reactive({ id: '', name: '', gender: '', age: 0, phone: '', address: '', avatar: '' })
const rules = { name: [{ required: true, message: '请输入姓名', trigger: 'blur' }] }

const pwdFormRef = ref()
const pwdLoading = ref(false)
const pwdForm = reactive({ password: '', confirmPwd: '' })
const pwdRules = {
  password: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 6, message: '密码至少6位', trigger: 'blur' }],
  confirmPwd: [{ required: true, message: '请确认密码', trigger: 'blur' }, {
    validator: (rule, value, callback) => {
      if (value !== pwdForm.password) callback(new Error('两次密码不一致'))
      else callback()
    }, trigger: 'blur'
  }]
}

watch(userInfo, (val) => {
  if (val) Object.assign(form, val)
}, { immediate: true })

const uploadAvatar = async ({ file }) => {
  try {
    const res = await uploadAvatarApi(file)
    form.avatar = res.data.path
    await updateUserInfo({ ...form })
    await userStore.fetchUserInfo()
    ElMessage.success('头像更新成功')
  } catch (e) {
    ElMessage.error('上传失败')
  }
}

const handleSave = async () => {
  await formRef.value.validate()
  saveLoading.value = true
  try {
    await updateUserInfo(form)
    await userStore.fetchUserInfo()
    ElMessage.success('保存成功')
  } finally {
    saveLoading.value = false
  }
}

const handleChangePwd = async () => {
  await pwdFormRef.value.validate()
  pwdLoading.value = true
  try {
    await updatePassword({ password: pwdForm.password })
    ElMessage.success('密码修改成功')
    pwdForm.password = ''
    pwdForm.confirmPwd = ''
  } finally {
    pwdLoading.value = false
  }
}
</script>

<style scoped lang="scss">
.profile-header {
  text-align: center;
  padding: 20px 0;
  
  h3 { margin: 15px 0 5px; }
  p { color: #999; font-size: 14px; }
}

.avatar-uploader {
  position: relative;
  display: inline-block;
  cursor: pointer;
  
  .avatar-mask {
    position: absolute;
    top: 0;
    left: 50%;
    transform: translateX(-50%);
    width: 100px;
    height: 100px;
    border-radius: 50%;
    background: rgba(0,0,0,0.5);
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 24px;
    opacity: 0;
    transition: opacity 0.3s;
  }
  
  &:hover .avatar-mask {
    opacity: 1;
  }
}
</style>
