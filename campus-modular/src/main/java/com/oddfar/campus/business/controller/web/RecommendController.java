package com.oddfar.campus.business.controller.web;

import com.oddfar.campus.business.domain.entity.ContentEntity;
import com.oddfar.campus.business.service.RecommendService;
import com.oddfar.campus.business.service.UserBehaviorService;
import com.oddfar.campus.common.annotation.Anonymous;
import com.oddfar.campus.common.annotation.ApiResource;
import com.oddfar.campus.common.domain.R;
import com.oddfar.campus.common.enums.ResBizTypeEnum;
import com.oddfar.campus.common.utils.SecurityUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 推荐系统Controller
 *
 * @author zhiyuan
 */
@RestController("webRecommendController")
@RequestMapping("/campus/recommend")
@ApiResource(name = "推荐系统API", appCode = "campus", resBizType = ResBizTypeEnum.BUSINESS)
public class RecommendController {

    @Resource
    private RecommendService recommendService;

    @Resource
    private UserBehaviorService userBehaviorService;

    /**
     * 获取推荐内容列表
     *
     * @param size 推荐数量，默认20
     * @return 推荐内容列表
     */
    @Anonymous
    @GetMapping(value = "/list", name = "获取推荐内容列表")
    public R getRecommendList(@RequestParam(defaultValue = "20") Integer size) {
        Long userId = null;
        try {
            userId = SecurityUtils.getUserId();
        } catch (Exception e) {
            // 未登录用户
        }

        List<ContentEntity> list = recommendService.getRecommendList(userId, size);
        return R.ok().put("data", list);
    }

    /**
     * 获取热门内容
     *
     * @param size 数量，默认10
     * @return 热门内容列表
     */
    @Anonymous
    @GetMapping(value = "/hot", name = "获取热门内容")
    public R getHotContent(@RequestParam(defaultValue = "10") Integer size) {
        List<ContentEntity> list = recommendService.getHotContent(size);
        return R.ok().put("data", list);
    }

    /**
     * 获取最新内容
     *
     * @param size 数量，默认10
     * @return 最新内容列表
     */
    @Anonymous
    @GetMapping(value = "/new", name = "获取最新内容")
    public R getNewContent(@RequestParam(defaultValue = "10") Integer size) {
        List<ContentEntity> list = recommendService.getNewContent(size);
        return R.ok().put("data", list);
    }

    /**
     * 记录用户浏览行为
     *
     * @param contentId 内容ID
     * @param duration  浏览时长（秒）
     * @return 结果
     */
    @PostMapping(value = "/behavior/view", name = "记录浏览行为")
    public R recordView(@RequestParam Long contentId,
                       @RequestParam(required = false) Integer duration) {
        Long userId = SecurityUtils.getUserId();
        userBehaviorService.recordBehavior(userId, contentId, 1, duration);
        return R.ok();
    }

    /**
     * 记录用户点赞行为
     *
     * @param contentId 内容ID
     * @return 结果
     */
    @PostMapping(value = "/behavior/like", name = "记录点赞行为")
    public R recordLike(@RequestParam Long contentId) {
        Long userId = SecurityUtils.getUserId();
        userBehaviorService.recordBehavior(userId, contentId, 2, null);
        return R.ok();
    }

    /**
     * 记录用户评论行为
     *
     * @param contentId 内容ID
     * @return 结果
     */
    @PostMapping(value = "/behavior/comment", name = "记录评论行为")
    public R recordComment(@RequestParam Long contentId) {
        Long userId = SecurityUtils.getUserId();
        userBehaviorService.recordBehavior(userId, contentId, 3, null);
        return R.ok();
    }

    /**
     * 记录用户收藏行为
     *
     * @param contentId 内容ID
     * @return 结果
     */
    @PostMapping(value = "/behavior/collect", name = "记录收藏行为")
    public R recordCollect(@RequestParam Long contentId) {
        Long userId = SecurityUtils.getUserId();
        userBehaviorService.recordBehavior(userId, contentId, 4, null);
        return R.ok();
    }

    /**
     * 记录用户分享行为
     *
     * @param contentId 内容ID
     * @return 结果
     */
    @PostMapping(value = "/behavior/share", name = "记录分享行为")
    public R recordShare(@RequestParam Long contentId) {
        Long userId = SecurityUtils.getUserId();
        userBehaviorService.recordBehavior(userId, contentId, 5, null);
        return R.ok();
    }
}
