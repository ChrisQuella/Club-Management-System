<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>成员管理</span>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="社团名称">
          <el-input v-model="searchForm.teamName" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="成员姓名">
          <el-input v-model="searchForm.userName" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="teamName" label="社团名称" width="150" />
        <el-table-column prop="userName" label="成员姓名" width="120" />
        <el-table-column prop="userGender" label="性别" width="80" />
        <el-table-column prop="userPhone" label="联系电话" width="130" />
        <el-table-column prop="createTime" label="加入时间" width="160" />
        <el-table-column label="操作" width="100" v-if="userInfo?.type !== 2">
          <template #default="{ row }">
            <el-button type="danger" link @click="handleDelete(row)">移除</el-button>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMemberPage, deleteMember } from '../api'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo)

const loading = ref(false)
const tableData = ref([])
const pageIndex = ref(1)
const pageSize = ref(10)
const total = ref(0)

const searchForm = reactive({ teamName: '', userName: '' })

onMounted(() => fetchData())

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getMemberPage({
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

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定要移除该成员吗？', '提示', { type: 'warning' })
  await deleteMember(row.id)
  ElMessage.success('移除成功')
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
