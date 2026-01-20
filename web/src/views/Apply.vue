<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>申请管理</span>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="社团名称">
          <el-input v-model="searchForm.teamName" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="申请人">
          <el-input v-model="searchForm.userName" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="teamName" label="申请社团" width="150" />
        <el-table-column prop="userName" label="申请人" width="100" />
        <el-table-column prop="userPhone" label="联系电话" width="130" />
        <el-table-column prop="createTime" label="申请时间" width="160" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="['warning', 'success', 'danger'][row.status]">
              {{ ['待审批', '已通过', '已拒绝'][row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" v-if="userInfo?.type !== 2">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button type="success" link @click="handleApprove(row, 1)">通过</el-button>
              <el-button type="danger" link @click="handleApprove(row, 2)">拒绝</el-button>
            </template>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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

    <!-- 拒绝原因对话框 -->
    <el-dialog v-model="rejectDialogVisible" title="拒绝原因" width="400px">
      <el-input v-model="rejectReason" type="textarea" :rows="3" placeholder="请输入拒绝原因（可选）" />
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmReject" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getApplyPage, updateApply, deleteApply } from '../api'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo)

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const pageIndex = ref(1)
const pageSize = ref(10)
const total = ref(0)

const searchForm = reactive({ teamName: '', userName: '' })

const rejectDialogVisible = ref(false)
const rejectReason = ref('')
const currentRow = ref(null)

onMounted(() => fetchData())

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getApplyPage({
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
  searchForm.teamName = ''
  searchForm.userName = ''
  pageIndex.value = 1
  fetchData()
}

const handleApprove = async (row, status) => {
  if (status === 1) {
    await ElMessageBox.confirm('确定要通过该申请吗？', '提示')
    await updateApply({ id: row.id, status: 1 })
    ElMessage.success('已通过')
    fetchData()
  } else {
    currentRow.value = row
    rejectReason.value = ''
    rejectDialogVisible.value = true
  }
}

const confirmReject = async () => {
  submitLoading.value = true
  try {
    await updateApply({ id: currentRow.value.id, status: 2, reason: rejectReason.value })
    ElMessage.success('已拒绝')
    rejectDialogVisible.value = false
    fetchData()
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定要删除该申请记录吗？', '提示', { type: 'warning' })
  await deleteApply(row.id)
  ElMessage.success('删除成功')
  fetchData()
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
</style>
