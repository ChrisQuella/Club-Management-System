<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>活动管理</span>
          <el-button type="primary" @click="handleAdd" v-if="userInfo?.type !== 2">
            <el-icon><Plus /></el-icon>发布活动
          </el-button>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="活动名称">
          <el-input v-model="searchForm.name" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column label="活动图片" width="100">
          <template #default="{ row }">
            <el-image v-if="row.image" :src="`/association/file/view/${row.image}`" style="width: 60px; height: 60px" fit="cover" />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="活动名称" width="150" />
        <el-table-column prop="teamName" label="发布社团" width="120" />
        <el-table-column prop="comm" label="活动概述" show-overflow-tooltip />
        <el-table-column prop="total" label="报名人数" width="90" />
        <el-table-column prop="activeTime" label="活动时间" width="160" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)" v-if="userInfo?.type !== 2">编辑</el-button>
            <el-button type="warning" link @click="handleExportPdf(row)">导出</el-button>
            <el-button type="danger" link @click="handleDelete(row)" v-if="userInfo?.type !== 2">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pageIndex"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @change="fetchData"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑活动' : '发布活动'" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="活动图片">
          <el-upload
            class="image-uploader"
            :show-file-list="false"
            :http-request="uploadImage"
          >
            <el-image v-if="form.image" :src="`/association/file/view/${form.image}`" style="width: 120px; height: 80px" fit="cover" />
            <el-icon v-else class="image-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="活动名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="活动概述" prop="comm">
          <el-input v-model="form.comm" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="活动详情">
          <el-input v-model="form.detail" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="活动要求">
          <el-input v-model="form.ask" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="活动时间" prop="activeTime">
          <el-date-picker v-model="form.activeTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getActivityPage, addActivity, updateActivity, deleteActivity, uploadActivityImage } from '../api'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo)

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const pageIndex = ref(1)
const pageSize = ref(10)
const total = ref(0)

const searchForm = reactive({ name: '' })

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const form = reactive({
  id: '', name: '', comm: '', detail: '', ask: '', activeTime: '', image: ''
})

const rules = {
  name: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  activeTime: [{ required: true, message: '请选择活动时间', trigger: 'change' }]
}

onMounted(() => fetchData())

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getActivityPage({
      pageIndex: pageIndex.value,
      pageSize: pageSize.value,
      ...searchForm
    })
    tableData.value = res.data?.data || []
    total.value = res.data?.count || 0
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.name = ''
  pageIndex.value = 1
  fetchData()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { id: '', name: '', comm: '', detail: '', ask: '', activeTime: '', image: '' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

const uploadImage = async ({ file }) => {
  try {
    const res = await uploadActivityImage(file)
    form.image = res.data.path
    ElMessage.success('上传成功')
  } catch (e) {
    ElMessage.error('上传失败')
  }
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateActivity(form)
    } else {
      await addActivity(form)
    }
    ElMessage.success(isEdit.value ? '修改成功' : '发布成功')
    dialogVisible.value = false
    fetchData()
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定要删除该活动吗？', '提示', { type: 'warning' })
  await deleteActivity(row.id)
  ElMessage.success('删除成功')
  fetchData()
}

const handleExportPdf = (row) => {
  window.open(`/association/export/activity/pdf?activityId=${row.id}`, '_blank')
}
</script>

<style scoped lang="scss">
.page-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  .search-form {
    margin-bottom: 20px;
  }
  .el-pagination {
    margin-top: 20px;
    justify-content: flex-end;
  }
}

.image-uploader {
  :deep(.el-upload) {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    width: 120px;
    height: 80px;
    display: flex;
    align-items: center;
    justify-content: center;
    
    &:hover {
      border-color: #f7971e;
    }
  }
}

.image-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}
</style>
