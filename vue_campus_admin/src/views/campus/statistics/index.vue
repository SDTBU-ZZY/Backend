<template>
  <div class="app-container">
    <!-- 系统概览 -->
    <el-row :gutter="20" class="mb20">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-item">
            <div class="stat-icon" style="background: #409EFF;">
              <i class="el-icon-document"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ overview.totalContents || 0 }}</div>
              <div class="stat-label">总帖子数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-item">
            <div class="stat-icon" style="background: #67C23A;">
              <i class="el-icon-user"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ overview.totalUsers || 0 }}</div>
              <div class="stat-label">总用户数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-item">
            <div class="stat-icon" style="background: #E6A23C;">
              <i class="el-icon-chat-line-round"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ overview.totalComments || 0 }}</div>
              <div class="stat-label">总评论数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-item">
            <div class="stat-icon" style="background: #F56C6C;">
              <i class="el-icon-star-off"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ overview.totalLikes || 0 }}</div>
              <div class="stat-label">总点赞数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 趋势统计 -->
    <el-card shadow="hover" class="mb20">
      <div slot="header" class="card-header">
        <span>趋势统计</span>
        <el-radio-group v-model="trendDays" size="small" @change="loadTrendStat">
          <el-radio-button :label="7">近7天</el-radio-button>
          <el-radio-button :label="15">近15天</el-radio-button>
          <el-radio-button :label="30">近30天</el-radio-button>
        </el-radio-group>
      </div>
      <div id="trendChart" style="width: 100%; height: 400px;"></div>
    </el-card>

    <el-row :gutter="20">
      <!-- 分类统计 -->
      <el-col :span="12">
        <el-card shadow="hover" class="mb20">
          <div slot="header" class="card-header">
            <span>分类统计</span>
            <el-radio-group v-model="categoryDays" size="small" @change="loadCategoryStat">
              <el-radio-button :label="7">近7天</el-radio-button>
              <el-radio-button :label="30">近30天</el-radio-button>
            </el-radio-group>
          </div>
          <div id="categoryChart" style="width: 100%; height: 350px;"></div>
        </el-card>
      </el-col>

      <!-- 用户活跃度排行 -->
      <el-col :span="12">
        <el-card shadow="hover" class="mb20">
          <div slot="header" class="card-header">
            <span>用户活跃度排行</span>
            <el-radio-group v-model="userDays" size="small" @change="loadUserRank">
              <el-radio-button :label="7">近7天</el-radio-button>
              <el-radio-button :label="30">近30天</el-radio-button>
            </el-radio-group>
          </div>
          <el-table :data="userRankList" style="width: 100%;" max-height="350">
            <el-table-column type="index" label="排名" width="60" align="center">
              <template slot-scope="scope">
                <span v-if="scope.$index === 0" class="rank-badge rank-1">{{ scope.$index + 1 }}</span>
                <span v-else-if="scope.$index === 1" class="rank-badge rank-2">{{ scope.$index + 1 }}</span>
                <span v-else-if="scope.$index === 2" class="rank-badge rank-3">{{ scope.$index + 1 }}</span>
                <span v-else>{{ scope.$index + 1 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="nickName" label="用户" align="center" />
            <el-table-column prop="postCount" label="发帖数" align="center" />
            <el-table-column prop="commentCount" label="评论数" align="center" />
            <el-table-column prop="likeCount" label="点赞数" align="center" />
            <el-table-column prop="activeScore" label="活跃度" align="center">
              <template slot-scope="scope">
                <el-tag type="success" size="small">{{ scope.row.activeScore }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { getSystemOverview, getTrendStat, getCategoryStat, getUserActiveRank } from '@/api/campus/statistics'
import * as echarts from 'echarts'

export default {
  name: 'Statistics',
  data() {
    return {
      overview: {},
      trendDays: 7,
      categoryDays: 7,
      userDays: 7,
      trendChart: null,
      categoryChart: null,
      userRankList: []
    }
  },
  mounted() {
    this.loadOverview()
    this.loadTrendStat()
    this.loadCategoryStat()
    this.loadUserRank()
  },
  beforeDestroy() {
    if (this.trendChart) {
      this.trendChart.dispose()
    }
    if (this.categoryChart) {
      this.categoryChart.dispose()
    }
  },
  methods: {
    loadOverview() {
      getSystemOverview().then(response => {
        this.overview = response.data
      })
    },
    loadTrendStat() {
      getTrendStat(this.trendDays).then(response => {
        this.renderTrendChart(response.data)
      })
    },
    loadCategoryStat() {
      getCategoryStat(this.categoryDays).then(response => {
        this.renderCategoryChart(response.data)
      })
    },
    loadUserRank() {
      getUserActiveRank(this.userDays, 10).then(response => {
        this.userRankList = response.data
      })
    },
    renderTrendChart(data) {
      if (!data || data.length === 0) {
        return
      }

      const chartDom = document.getElementById('trendChart')
      if (!chartDom) return

      if (this.trendChart) {
        this.trendChart.dispose()
      }
      this.trendChart = echarts.init(chartDom)

      const dates = data.map(item => item.date)
      const userCounts = data.map(item => item.userCount || 0)
      const contentCounts = data.map(item => item.contentCount || 0)
      const commentCounts = data.map(item => item.commentCount || 0)

      const option = {
        tooltip: {
          trigger: 'axis'
        },
        legend: {
          data: ['新增用户', '新增帖子', '新增评论']
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: dates
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '新增用户',
            type: 'line',
            data: userCounts,
            smooth: true,
            itemStyle: { color: '#67C23A' }
          },
          {
            name: '新增帖子',
            type: 'line',
            data: contentCounts,
            smooth: true,
            itemStyle: { color: '#409EFF' }
          },
          {
            name: '新增评论',
            type: 'line',
            data: commentCounts,
            smooth: true,
            itemStyle: { color: '#E6A23C' }
          }
        ]
      }

      this.trendChart.setOption(option)
    },
    renderCategoryChart(data) {
      if (!data || data.length === 0) {
        return
      }

      const chartDom = document.getElementById('categoryChart')
      if (!chartDom) return

      if (this.categoryChart) {
        this.categoryChart.dispose()
      }
      this.categoryChart = echarts.init(chartDom)

      const chartData = data.map(item => ({
        name: item.categoryName,
        value: item.contentCount || 0
      }))

      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left'
        },
        series: [
          {
            name: '帖子数量',
            type: 'pie',
            radius: '50%',
            data: chartData,
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }
        ]
      }

      this.categoryChart.setOption(option)
    }
  }
}
</script>

<style scoped lang="scss">
.mb20 {
  margin-bottom: 20px;
}

.stat-card {
  .stat-item {
    display: flex;
    align-items: center;

    .stat-icon {
      width: 60px;
      height: 60px;
      border-radius: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 28px;
      color: #fff;
      margin-right: 15px;
    }

    .stat-content {
      flex: 1;

      .stat-value {
        font-size: 28px;
        font-weight: bold;
        color: #303133;
        margin-bottom: 5px;
      }

      .stat-label {
        font-size: 14px;
        color: #909399;
      }
    }
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.rank-badge {
  display: inline-block;
  width: 24px;
  height: 24px;
  line-height: 24px;
  text-align: center;
  border-radius: 50%;
  color: #fff;
  font-weight: bold;
  font-size: 12px;

  &.rank-1 {
    background: linear-gradient(135deg, #FFD700, #FFA500);
  }

  &.rank-2 {
    background: linear-gradient(135deg, #C0C0C0, #A9A9A9);
  }

  &.rank-3 {
    background: linear-gradient(135deg, #CD7F32, #8B4513);
  }
}
</style>
