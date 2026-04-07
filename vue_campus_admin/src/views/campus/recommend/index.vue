<template>
  <div class="app-container">
    <!-- 算法说明卡片 -->
    <el-row :gutter="16" style="margin-bottom: 16px">
      <el-col :span="24">
        <el-card shadow="hover">
          <div slot="header" class="card-header">
            <span style="font-weight: 600">推荐算法概览</span>
          </div>
          <el-descriptions :column="2" border size="medium">
            <el-descriptions-item label="算法类型">
              基于热度时间衰减与用户偏好建模的混合推荐
            </el-descriptions-item>
            <el-descriptions-item label="通用推荐公式">
              score = (点赞数×2 + 评论数×3) × 时间衰减 × 新内容加成
            </el-descriptions-item>
            <el-descriptions-item label="个性化公式">
              finalScore = 0.6 × 通用推荐分 + 0.4 × 偏好匹配分
            </el-descriptions-item>
            <el-descriptions-item label="时间衰减函数">
              1 / (1 + 发布天数 × 0.1)
            </el-descriptions-item>
            <el-descriptions-item label="通用推荐缓存">
              Redis TTL 30分钟
            </el-descriptions-item>
            <el-descriptions-item label="个性化推荐缓存">
              Redis TTL 15分钟（点赞后自动清除）
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>

    <!-- 通用推荐结果 -->
    <el-card shadow="hover" style="margin-bottom: 16px">
      <div slot="header" class="card-header">
        <span style="font-weight: 600">通用推荐结果 Top 20</span>
        <el-button
          type="primary"
          size="mini"
          icon="el-icon-refresh"
          @click="loadGeneralList"
          style="float: right"
        >刷新</el-button>
      </div>
      <el-table :data="generalList" v-loading="generalLoading" border stripe>
        <el-table-column label="排名" width="60" align="center">
          <template slot-scope="scope">
            <el-tag
              :type="scope.$index < 3 ? 'danger' : (scope.$index < 6 ? 'warning' : 'info')"
              size="small"
            >{{ scope.$index + 1 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="内容ID" prop="contentId" width="180" align="center" />
        <el-table-column label="内容摘要" prop="content" :show-overflow-tooltip="true" />
        <el-table-column label="点赞数" prop="loveCount" width="80" align="center" />
        <el-table-column label="评论数" prop="commentCount" width="80" align="center" />
        <el-table-column label="推荐分" width="120" align="center">
          <template slot-scope="scope">
            <span style="color: #e6a23c; font-weight: 600">
              {{ scope.row.score ? scope.row.score.toFixed(2) : '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="发布时间" prop="createTime" width="160" align="center" />
      </el-table>
    </el-card>

    <!-- 个性化推荐测试 -->
    <el-card shadow="hover">
      <div slot="header" class="card-header">
        <span style="font-weight: 600">个性化推荐测试</span>
      </div>
      <el-form :inline="true" size="small" style="margin-bottom: 12px">
        <el-form-item label="用户ID">
          <el-input
            v-model="testUserId"
            placeholder="输入用户ID查看个性化推荐"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="loadPersonalList">
            查询推荐
          </el-button>
        </el-form-item>
      </el-form>
      <el-table :data="personalList" v-loading="personalLoading" border stripe>
        <el-table-column label="排名" width="60" align="center">
          <template slot-scope="scope">
            <el-tag type="success" size="small">{{ scope.$index + 1 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="内容ID" prop="contentId" width="180" align="center" />
        <el-table-column label="内容摘要" prop="content" :show-overflow-tooltip="true" />
        <el-table-column label="分类ID" prop="categoryId" width="180" align="center" />
        <el-table-column label="点赞数" prop="loveCount" width="80" align="center" />
        <el-table-column label="评论数" prop="commentCount" width="80" align="center" />
        <el-table-column label="推荐分" width="120" align="center">
          <template slot-scope="scope">
            <span style="color: #67c23a; font-weight: 600">
              {{ scope.row.score ? scope.row.score.toFixed(2) : '-' }}
            </span>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="personalList.length === 0 && !personalLoading" style="text-align: center; padding: 20px; color: #999">
        请输入用户ID查看个性化推荐结果（用户点赞≥3次才会触发个性化推荐）
      </div>
    </el-card>
  </div>
</template>

<script>
import { getGeneralList, getPersonalList } from "@/api/campus/recommend";

export default {
  name: "Recommend",
  data() {
    return {
      generalList: [],
      generalLoading: false,
      personalList: [],
      personalLoading: false,
      testUserId: "",
    };
  },
  created() {
    this.loadGeneralList();
  },
  methods: {
    loadGeneralList() {
      this.generalLoading = true;
      getGeneralList().then((response) => {
        this.generalList = response.data || [];
        this.generalLoading = false;
      }).catch(() => {
        this.generalLoading = false;
      });
    },
    loadPersonalList() {
      if (!this.testUserId) {
        this.$modal.msgWarning("请输入用户ID");
        return;
      }
      this.personalLoading = true;
      getPersonalList(this.testUserId).then((response) => {
        this.personalList = response.data || [];
        this.personalLoading = false;
      }).catch(() => {
        this.personalLoading = false;
      });
    },
  },
};
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>