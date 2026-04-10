import request from '@/utils/request'

// 获取系统概览统计
export function getSystemOverview() {
  return request({
    url: '/system/statistics/overview',
    method: 'get'
  })
}

// 获取趋势统计
export function getTrendStat(days) {
  return request({
    url: '/system/statistics/trend',
    method: 'get',
    params: { days }
  })
}

// 获取分类统计
export function getCategoryStat(days) {
  return request({
    url: '/system/statistics/category',
    method: 'get',
    params: { days }
  })
}

// 获取用户活跃度排行
export function getUserActiveRank(days, limit) {
  return request({
    url: '/system/statistics/user/rank',
    method: 'get',
    params: { days, limit }
  })
}

// 手动触发统计
export function statDailyData() {
  return request({
    url: '/system/statistics/stat',
    method: 'get'
  })
}
