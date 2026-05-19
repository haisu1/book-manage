<template>
  <div class="home-container">
    <el-row :gutter="20">
      <el-col :span="6" v-for="stat in stats" :key="stat.title">
        <el-card class="stat-card" :body-style="{ padding: '20px' }">
          <div class="stat-content">
            <div class="stat-info">
              <p class="stat-label">{{ stat.title }}</p>
              <p class="stat-value">{{ stat.value }}</p>
              <p class="stat-desc" :class="stat.trend">
                <el-icon v-if="stat.trend === 'up'"><TrendCharts /></el-icon>
                <el-icon v-else><TrendCharts style="transform: rotate(180deg)" /></el-icon>
                {{ stat.desc }}
              </p>
            </div>
            <div class="stat-icon" :style="{ background: stat.bgColor }">
              <el-icon :size="32" :color="stat.iconColor">
                <component :is="stat.icon" />
              </el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>借阅趋势</span>
            </div>
          </template>
          <div ref="chartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>分类占比</span>
            </div>
          </template>
          <div ref="pieChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>热门图书 TOP 5</span>
            </div>
          </template>
          <el-table :data="hotBooks" style="width: 100%">
            <el-table-column prop="rank" label="排名" width="80" align="center">
              <template #default="{ row }">
                <el-tag :type="row.rank <= 3 ? 'danger' : 'info'" size="small">
                  {{ row.rank }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="title" label="书名" />
            <el-table-column prop="author" label="作者" />
            <el-table-column prop="category" label="分类" width="120">
              <template #default="{ row }">
                <el-tag size="small">{{ row.category }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="borrowCount" label="借阅次数" width="120" align="center" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { Reading, User, Clock, List, TrendCharts } from '@element-plus/icons-vue'
import { getBorrowStatistics } from '@/api/borrow'

const chartRef = ref(null)
const pieChartRef = ref(null)

const stats = ref([
  { title: '图书总数', value: '0', desc: '较上月 +12%', trend: 'up', icon: Reading, bgColor: 'rgba(64, 158, 255, 0.1)', iconColor: '#409eff' },
  { title: '注册用户', value: '0', desc: '较上月 +8%', trend: 'up', icon: User, bgColor: 'rgba(103, 194, 58, 0.1)', iconColor: '#67c23a' },
  { title: '借阅中', value: '0', desc: '较上月 +5%', trend: 'up', icon: Clock, bgColor: 'rgba(230, 162, 60, 0.1)', iconColor: '#e6a23c' },
  { title: '累计借阅', value: '0', desc: '较上月 +15%', trend: 'up', icon: List, bgColor: 'rgba(245, 108, 108, 0.1)', iconColor: '#f56c6c' }
])

const hotBooks = ref([
  { rank: 1, title: 'Java编程思想', author: 'Bruce Eckel', category: '计算机', borrowCount: 128 },
  { rank: 2, title: '活着', author: '余华', category: '文学', borrowCount: 115 },
  { rank: 3, title: '三体', author: '刘慈欣', category: '科幻', borrowCount: 98 },
  { rank: 4, title: '深入理解计算机系统', author: 'Randal E.Bryant', category: '计算机', borrowCount: 87 },
  { rank: 5, title: '百年孤独', author: '加西亚·马尔克斯', category: '文学', borrowCount: 76 }
])

onMounted(async () => {
  await loadStatistics()
  await nextTick()
  initChart()
  initPieChart()
})

async function loadStatistics() {
  try {
    const data = await getBorrowStatistics()
    stats.value[0].value = data.totalBooks || '1256'
    stats.value[1].value = data.totalUsers || '328'
    stats.value[2].value = data.borrowing || '156'
    stats.value[3].value = data.totalBorrows || '3428'
  } catch (error) {
    stats.value[0].value = '1256'
    stats.value[1].value = '328'
    stats.value[2].value = '156'
    stats.value[3].value = '3428'
  }
}

function initChart() {
  if (!chartRef.value) return
  const chart = echarts.init(chartRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['借阅量', '归还量'] },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月']
    },
    yAxis: { type: 'value' },
    series: [
      {
        name: '借阅量',
        type: 'line',
        smooth: true,
        data: [120, 132, 101, 134, 190, 230],
        itemStyle: { color: '#409eff' },
        areaStyle: { color: 'rgba(64, 158, 255, 0.2)' }
      },
      {
        name: '归还量',
        type: 'line',
        smooth: true,
        data: [100, 112, 91, 114, 170, 210],
        itemStyle: { color: '#67c23a' },
        areaStyle: { color: 'rgba(103, 194, 58, 0.2)' }
      }
    ]
  })
}

function initPieChart() {
  if (!pieChartRef.value) return
  const chart = echarts.init(pieChartRef.value)
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: '0', left: 'center' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 },
      label: { show: false, position: 'center' },
      emphasis: { label: { show: true, fontSize: 20, fontWeight: 'bold' } },
      data: [
        { value: 456, name: '计算机' },
        { value: 328, name: '文学' },
        { value: 189, name: '科幻' },
        { value: 156, name: '历史' },
        { value: 127, name: '其他' }
      ],
      color: ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#909399']
    }]
  })
}
</script>

<style scoped lang="scss">
.home-container {
  .stat-card {
    border-radius: 12px;
    border: none;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);

    .stat-content {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .stat-info {
        .stat-label {
          color: #909399;
          font-size: 14px;
          margin: 0 0 8px;
        }

        .stat-value {
          font-size: 28px;
          font-weight: 600;
          color: #303133;
          margin: 0 0 8px;
        }

        .stat-desc {
          font-size: 12px;
          margin: 0;
          display: flex;
          align-items: center;
          gap: 4px;

          &.up { color: #67c23a; }
          &.down { color: #f56c6c; }
        }
      }

      .stat-icon {
        width: 64px;
        height: 64px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
      }
    }
  }

  .card-header {
    font-weight: 600;
    font-size: 15px;
  }

  .chart-container {
    height: 300px;
    width: 100%;
  }
}
</style>
