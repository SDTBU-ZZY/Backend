import request from '@/utils/request'

// 查看通用推荐列表
export function getGeneralList() {
  return request({
    url: '/admin/recommend/generalList',
    method: 'get'
  })
}

// 查看指定用户的个性化推荐
export function getPersonalList(userId) {
  return request({
    url: '/admin/recommend/personalList',
    method: 'get',
    params: { userId }
  })
}

// 推荐系统统计概览
export function getRecommendStats() {
  return request({
    url: '/admin/recommend/stats',
    method: 'get'
  })
}
