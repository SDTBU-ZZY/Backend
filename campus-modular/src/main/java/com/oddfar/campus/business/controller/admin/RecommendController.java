package com.oddfar.campus.business.controller.admin;

import com.oddfar.campus.business.domain.vo.ContentRecommendVo;
import com.oddfar.campus.business.service.RecommendService;
import com.oddfar.campus.common.annotation.ApiResource;
import com.oddfar.campus.common.domain.R;
import com.oddfar.campus.common.enums.ResBizTypeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 推荐系统管理
 */
@RestController("adminRecommendController")
@RequestMapping("/admin/recommend")
@ApiResource(name = "推荐管理", appCode = "campus", resBizType = ResBizTypeEnum.BUSINESS)
public class RecommendController {

    @Autowired
    private RecommendService recommendService;

    /**
     * 查看当前通用推荐结果（Top 20）
     */
    @PreAuthorize("@ss.resourceAuth()")
    @GetMapping(value = "/generalList", name = "查看通用推荐列表")
    public R getGeneralList() {
        List<ContentRecommendVo> list = recommendService.getGeneralRecommendation(20);
        return R.ok(list);
    }

    /**
     * 查看指定用户的个性化推荐结果
     */
    @PreAuthorize("@ss.resourceAuth()")
    @GetMapping(value = "/personalList", name = "查看个性化推荐列表")
    public R getPersonalList(Long userId) {
        if (userId == null) {
            return R.error("用户ID不能为空");
        }
        List<ContentRecommendVo> list = recommendService.getPersonalizedRecommendation(userId, 20);
        return R.ok(list);
    }

    /**
     * 推荐系统概览统计
     */
    @PreAuthorize("@ss.resourceAuth()")
    @GetMapping(value = "/stats", name = "推荐系统统计")
    public R getStats() {
        Map<String, Object> stats = new HashMap<>();
        // 获取通用推荐Top10，展示算法效果
        List<ContentRecommendVo> generalTop = recommendService.getGeneralRecommendation(10);
        stats.put("generalTop10", generalTop);
        stats.put("algorithmDesc", "混合推荐算法：通用推荐分(热度×时间衰减×新内容加成) + 个性化偏好匹配分(分类匹配+标签匹配)");
        stats.put("generalWeight", 0.6);
        stats.put("personalWeight", 0.4);
        stats.put("cacheTTLGeneral", "30分钟");
        stats.put("cacheTTLPersonal", "15分钟");
        return R.ok(stats);
    }
}
