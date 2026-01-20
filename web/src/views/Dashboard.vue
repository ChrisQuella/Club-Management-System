<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card class="stat-card" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
          <div class="stat-icon"><el-icon><OfficeBuilding /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ overview.teamCount || 0 }}</div>
            <div class="stat-label">社团总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" style="background: linear-gradient(135deg, #f7971e 0%, #ffd200 100%)">
          <div class="stat-icon"><el-icon><User /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ overview.userCount || 0 }}</div>
            <div class="stat-label">用户总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" style="background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%)">
          <div class="stat-icon"><el-icon><UserFilled /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ overview.memberCount || 0 }}</div>
            <div class="stat-label">成员总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" style="background: linear-gradient(135deg, #eb3349 0%, #f45c43 100%)">
          <div class="stat-icon"><el-icon><Calendar /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ overview.activityCount || 0 }}</div>
            <div class="stat-label">活动总数</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card>
          <template #header>社团类型分布</template>
          <div ref="pieChartRef" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>用户类型分布</template>
          <div ref="userPieRef" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="16">
        <el-card>
          <template #header>近6个月趋势</template>
          <div ref="lineChartRef" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>社团排行榜</span>
          </template>
          <div class="ranking-list">
            <div v-for="(item, index) in teamRanking" :key="item.id" class="ranking-item">
              <span class="rank" :class="{ top: index < 3 }">{{ index + 1 }}</span>
              <span class="name">{{ item.name }}</span>
              <span class="count">{{ item.memberCount }}人</span>
            </div>
            <el-empty v-if="teamRanking.length === 0" description="暂无数据" />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card>
          <template #header>申请统计</template>
          <div class="apply-stats">
            <div class="apply-item">
              <div class="apply-value">{{ applyStats.total || 0 }}</div>
              <div class="apply-label">总申请</div>
            </div>
            <div class="apply-item pending">
              <div class="apply-value">{{ applyStats.pending || 0 }}</div>
              <div class="apply-label">待审批</div>
            </div>
            <div class="apply-item success">
              <div class="apply-value">{{ applyStats.approved || 0 }}</div>
              <div class="apply-label">已通过</div>
            </div>
            <div class="apply-item danger">
              <div class="apply-value">{{ applyStats.rejected || 0 }}</div>
              <div class="apply-label">已拒绝</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>系统公告</template>
          <div class="notice-list">
            <div v-for="notice in notices" :key="notice.id" class="notice-item">
              <el-icon><Bell /></el-icon>
              <span class="notice-title">{{ notice.title }}</span>
              <span class="notice-time">{{ notice.createTime }}</span>
            </div>
            <el-empty v-if="notices.length === 0" description="暂无公告" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { 
  getOverview, getTeamTypeStats, getTeamTrend, getMemberTrend, 
  getTeamRanking, getApplyStats, getUserTypeStats, getSysNotices 
} from '../api'

const overview = ref({})
const teamRanking = ref([])
const applyStats = ref({})
const notices = ref([])

const pieChartRef = ref()
const userPieRef = ref()
const lineChartRef = ref()

let pieChart, userPieChart, lineChart

onMounted(async () => {
  await fetchData()
  initCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  pieChart?.dispose()
  userPieChart?.dispose()
  lineChart?.dispose()
})

const fetchData = async () => {
  try {
    const [overviewRes, rankingRes, applyRes, noticesRes] = await Promise.all([
      getOverview(),
      getTeamRanking(),
      getApplyStats(),
      getSysNotices()
    ])
    overview.value = overviewRes.data || {}
    teamRanking.value = rankingRes.data || []
    applyStats.value = applyRes.data || {}
    notices.value = noticesRes.data || []
  } catch (e) {}
}

const initCharts = async () => {
  // 社团类型饼图
  pieChart = echarts.init(pieChartRef.value)
  const typeRes = await getTeamTypeStats()
  pieChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    color: ['#667eea', '#f7971e', '#11998e', '#eb3349', '#764ba2'],
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      data: typeRes.data || [],
      label: { show: false }
    }]
  })

  // 用户类型饼图
  userPieChart = echarts.init(userPieRef.value)
  const userTypeRes = await getUserTypeStats()
  userPieChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    color: ['#667eea', '#f7971e', '#11998e'],
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      data: userTypeRes.data || [],
      label: { show: false }
    }]
  })

  // 趋势折线图
  lineChart = echarts.init(lineChartRef.value)
  const [teamTrendRes, memberTrendRes] = await Promise.all([
    getTeamTrend(),
    getMemberTrend()
  ])
  lineChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['新增社团', '新增成员'] },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: teamTrendRes.data?.months || [] },
    yAxis: { type: 'value' },
    series: [
      {
        name: '新增社团',
        type: 'line',
        smooth: true,
        data: teamTrendRes.data?.counts || [],
        itemStyle: { color: '#667eea' },
        areaStyle: { color: 'rgba(102, 126, 234, 0.2)' }
      },
      {
        name: '新增成员',
        type: 'line',
        smooth: true,
        data: memberTrendRes.data?.counts || [],
        itemStyle: { color: '#f7971e' },
        areaStyle: { color: 'rgba(247, 151, 30, 0.2)' }
      }
    ]
  })
}

const handleResize = () => {
  pieChart?.resize()
  userPieChart?.resize()
  lineChart?.resize()
}
</script>

<style scoped lang="scss">
.dashboard {
  .stat-cards {
    margin-bottom: 20px;
  }

  .stat-card {
    color: #fff;
    border-radius: 12px;
    
    :deep(.el-card__body) {
      display: flex;
      align-items: center;
      padding: 20px;
    }
  }

  .stat-icon {
    font-size: 48px;
    opacity: 0.8;
    margin-right: 20px;
  }

  .stat-value {
    font-size: 36px;
    font-weight: 600;
  }

  .stat-label {
    font-size: 14px;
    opacity: 0.9;
  }

  .chart-row {
    margin-bottom: 20px;
  }

  .chart {
    height: 300px;
  }

  .ranking-list {
    max-height: 300px;
    overflow-y: auto;
  }

  .ranking-item {
    display: flex;
    align-items: center;
    padding: 10px 0;
    border-bottom: 1px solid #f0f0f0;

    .rank {
      width: 24px;
      height: 24px;
      border-radius: 50%;
      background: #f0f0f0;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 12px;
      margin-right: 10px;

      &.top {
        background: linear-gradient(135deg, #f7971e 0%, #ffd200 100%);
        color: #fff;
      }
    }

    .name {
      flex: 1;
    }

    .count {
      color: #999;
      font-size: 12px;
    }
  }

  .apply-stats {
    display: flex;
    justify-content: space-around;
    padding: 20px 0;
  }

  .apply-item {
    text-align: center;

    .apply-value {
      font-size: 32px;
      font-weight: 600;
      color: #333;
    }

    .apply-label {
      font-size: 14px;
      color: #999;
      margin-top: 5px;
    }

    &.pending .apply-value { color: #f7971e; }
    &.success .apply-value { color: #11998e; }
    &.danger .apply-value { color: #eb3349; }
  }

  .notice-list {
    max-height: 200px;
    overflow-y: auto;
  }

  .notice-item {
    display: flex;
    align-items: center;
    padding: 10px 0;
    border-bottom: 1px solid #f0f0f0;

    .el-icon {
      color: #f7971e;
      margin-right: 10px;
    }

    .notice-title {
      flex: 1;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .notice-time {
      color: #999;
      font-size: 12px;
    }
  }
}
</style>
