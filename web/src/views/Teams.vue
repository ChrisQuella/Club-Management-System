<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>社团管理</span>
          <div class="header-actions">
            <el-button type="primary" @click="handleAdd" v-if="userInfo?.type !== 2">
              <el-icon><Plus /></el-icon>新增社团
            </el-button>
            <el-button @click="handleExport">
              <el-icon><Download /></el-icon>导出Excel
            </el-button>
          </div>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="社团名称">
          <el-input v-model="searchForm.name" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column label="Logo" width="80">
          <template #default="{ row }">
            <el-avatar :size="40" :src="row.logo ? `/association/file/view/${row.logo}` : ''">
              {{ row.name?.charAt(0) }}
            </el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="社团名称" width="150" />
        <el-table-column prop="typeName" label="社团类型" width="120" />
        <el-table-column prop="total" label="成员数" width="80" />
        <el-table-column prop="managerName" label="社团团长" width="100" />
        <el-table-column prop="description" label="简介" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)" v-if="userInfo?.type !== 2">编辑</el-button>
            <el-button type="success" link @click="handleApply(row)" v-if="userInfo?.type === 2">申请</el-button>
            <el-button type="warning" link @click="handleExportMembers(row)">导出</el-button>
            <el-button type="danger" link @click="handleDelete(row)" v-if="userInfo?.type === 0">删除</el-button>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑社团' : '新增社团'" width="550px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="社团Logo">
          <el-upload
            class="logo-uploader"
            :show-file-list="false"
            :http-request="uploadLogo"
          >
            <el-avatar v-if="form.logo" :size="80" :src="`/association/file/view/${form.logo}`" />
            <el-icon v-else class="logo-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="社团名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="社团类型" prop="typeId">
          <el-select v-model="form.typeId" placeholder="请选择">
            <el-option v-for="t in teamTypes" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="社团团长" prop="manager" v-if="userInfo?.type === 0">
          <el-select v-model="form.manager" placeholder="请选择">
            <el-option v-for="u in managers" :key="u.id" :label="u.name" :value="u.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="社团简介">
          <el-input v-model="form.description" type="textarea" :rows="3" />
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
import { getTeamPage, addTeam, updateTeam, deleteTeam, getTeamTypePage, getUserPage, addApply, uploadLogo as uploadLogoApi } from '../api'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo)

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const pageIndex = ref(1)
const pageSize = ref(10)
const total = ref(0)
const teamTypes = ref([])
const managers = ref([])

const searchForm = reactive({ name: '' })

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const form = reactive({
  id: '', name: '', typeId: '', manager: '', logo: '', description: ''
})

const rules = {
  name: [{ required: true, message: '请输入社团名称', trigger: 'blur' }],
  typeId: [{ required: true, message: '请选择社团类型', trigger: 'change' }]
}

onMounted(async () => {
  await fetchData()
  await fetchTeamTypes()
  await fetchManagers()
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getTeamPage({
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

const fetchTeamTypes = async () => {
  const res = await getTeamTypePage({ pageIndex: 1, pageSize: 100 })
  teamTypes.value = res.data?.data || []
}

const fetchManagers = async () => {
  const res = await getUserPage({ pageIndex: 1, pageSize: 100, type: 1 })
  managers.value = res.data?.data || []
}

const resetSearch = () => {
  searchForm.name = ''
  pageIndex.value = 1
  fetchData()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { id: '', name: '', typeId: '', manager: '', logo: '', description: '' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    name: row.name,
    typeId: row.typeId,
    manager: row.manager,
    logo: row.logo || '',
    description: row.description || ''
  })
  dialogVisible.value = true
}

const uploadLogo = async ({ file }) => {
  try {
    const res = await uploadLogoApi(file)
    form.logo = res.data.path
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
      await updateTeam(form)
    } else {
      await addTeam(form)
    }
    ElMessage.success(isEdit.value ? '修改成功' : '添加成功')
    dialogVisible.value = false
    fetchData()
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定要删除该社团吗？', '提示', { type: 'warning' })
  await deleteTeam(row.id)
  ElMessage.success('删除成功')
  fetchData()
}

const handleApply = async (row) => {
  await ElMessageBox.confirm(`确定要申请加入【${row.name}】吗？`, '提示')
  await addApply({ teamId: row.id, status: 0 })
  ElMessage.success('申请已提交，请等待审批')
}

const handleExport = () => {
  window.open('/association/export/teams/excel', '_blank')
}

const handleExportMembers = (row) => {
  window.open(`/association/export/members/excel?teamId=${row.id}`, '_blank')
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

.logo-uploader {
  :deep(.el-upload) {
    border: 1px dashed #d9d9d9;
    border-radius: 50%;
    cursor: pointer;
    overflow: hidden;
    width: 80px;
    height: 80px;
    display: flex;
    align-items: center;
    justify-content: center;
    
    &:hover {
      border-color: #f7971e;
    }
  }
}

.logo-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}
</style>
