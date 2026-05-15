package com.oddfar.campus.business.controller.web;

import com.oddfar.campus.business.domain.entity.ContentEntity;
import com.oddfar.campus.business.domain.vo.ContentQueryVo;
import com.oddfar.campus.business.domain.vo.ContentVo;
import com.oddfar.campus.business.domain.vo.SendContentVo;
import com.oddfar.campus.business.service.ContentLoveService;
import com.oddfar.campus.business.service.ContentService;
import com.oddfar.campus.business.service.RecommendService;
import com.oddfar.campus.business.domain.vo.ContentRecommendVo;
import com.oddfar.campus.common.annotation.Anonymous;
import com.oddfar.campus.common.annotation.ApiResource;
import com.oddfar.campus.common.core.page.PageUtils;
import com.oddfar.campus.common.core.text.Convert;
import com.oddfar.campus.common.domain.PageResult;
import com.oddfar.campus.common.domain.R;
import com.oddfar.campus.common.enums.ResBizTypeEnum;
import com.oddfar.campus.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 信息墙内容控制器（用户端API）
 *
 * 【功能概述】
 * 提供用户端（前台网站）的内容相关接口：
 * - 浏览内容列表（最新墙、热门墙、推荐墙、分类墙）
 * - 查看内容详情
 * - 发布新内容
 * - 删除自己的内容
 * - 查看自己发布/点赞的内容
 *
 * 【权限说明】
 * - @Anonymous：无需登录即可访问（浏览类接口）
 * - @PreAuthorize("@ss.resourceAuth()")：需要登录才能操作（发布、删除等）
 */
@RestController
@RequestMapping("/campus")
@ApiResource(name = "信息墙api", appCode = "campus", resBizType = ResBizTypeEnum.BUSINESS)
public class ContentInfoController {

    @Autowired
    private ContentService contentService;
    @Autowired
    private ContentLoveService loveService;
    @Autowired
    private RecommendService recommendService;

    /**
     * 查询信息墙内容列表（核心接口，首页调用）
     *
     * 根据categoryId参数决定展示哪种墙：
     * - "1"：最新墙（按时间倒序）
     * - "2"：热门墙（按互动热度排序）
     * - "2041766034467065857"：推荐墙（基于推荐算法）
     * - 其他值：按指定分类ID筛选
     *
     * 返回数据包含：内容列表 + 当前用户的点赞ID列表（用于前端显示红心状态）
     */
    @Anonymous
    @GetMapping(value = "/contentList", name = "查询信息墙内容列表")
    public R getContentList(ContentQueryVo contentQueryVo) {
        //最新墙 热门墙等等。。。
        String meta = Convert.toStr(contentQueryVo.getCategoryId(), "1");
        PageResult<ContentVo> page = null;
        switch (meta) {
            case "1":
                //最新墙
                page = contentService.newestPage();
                break;
            case "2":
                //热门墙
                page = contentService.hotPage();
                break;
            case "2041766034467065857":
                //推荐墙
                page = contentService.recommendPage();
                break;
            default:
                ContentEntity contentEntity = new ContentEntity();
                contentEntity.setCategoryId(Long.valueOf(meta));
                contentEntity.setStatus(1);
                //开始分页
                PageUtils.startPage(10);
                page = contentService.page(contentEntity);
                break;
        }

        R r = new R();
        r.put(page);
        //获取点赞列表
        List<Long> loveContentIds = new ArrayList<>();
        if (SecurityUtils.isLogin()) {
            List<Long> ids = loveService.getLoveInfo(SecurityUtils.getUserId(), page.getRows());
            loveContentIds.addAll(ids);
        }
        r.put("loveContentIds", loveContentIds);
        return r;
    }

    /**
     * 查询简单热门信息墙内容列表
     *
     * @return
     */
    @Anonymous
    @GetMapping(value = "/simpleHotContent", name = "查询信息墙内容列表")
    public R getSimpleHotContent() {

        List<ContentEntity> simpleHotContent = contentService.getSimpleHotContent();
        return R.ok(simpleHotContent);
    }

    /**
     * 获取推荐内容列表（侧边栏，10条简要数据）
     */
    @Anonymous
    @GetMapping(value = "/recommendContent", name = "获取推荐内容列表")
    public R getRecommendContent() {
        int limit = 10;
        List<ContentRecommendVo> list;
        if (SecurityUtils.isLogin()) {
            list = recommendService.getPersonalizedRecommendation(SecurityUtils.getUserId(), limit);
        } else {
            list = recommendService.getGeneralRecommendation(limit);
        }
        return R.ok(list);
    }

    /**
     * 根据contentId查询信息墙详细内容
     */
    @Anonymous
    @GetMapping(value = "/getContent", name = "查询信息墙详细内容")
    public R getContentById(Long id) {
        ContentEntity contentEntity = new ContentEntity();
        contentEntity.setContentId(id);
        contentEntity.setStatus(1);

        if (SecurityUtils.isLogin()) {
            if (contentService.checkOwnContent(contentEntity.getContentId())) {
                contentEntity.setStatus(null);
            }
        }
        ContentVo contentVo = contentService.selectContentByContentId(contentEntity);
        R r = new R();
        if (contentVo != null) {
            r.put("data", contentVo);
            if (SecurityUtils.isLogin()) {
                r.put("isLove", loveService.isLove(SecurityUtils.getUserId(), contentVo.getContentId()));
            } else {
                r.put("isLove", false);
            }

        }
        return r;
    }

    /**
     * 查询自己的点赞信息墙列表
     */
    @PreAuthorize("@ss.resourceAuth()")
    @GetMapping(value = "/getOwnLoveContent", name = "查询点赞的信息墙列表")
    public R getOwnLoveContent() {
        //获取点赞列表
        Long userId = SecurityUtils.getUserId();
        PageResult<ContentVo> contentList = contentService.getLoveContentByUserId(userId);

        return R.ok().put(contentList);

    }

    /**
     * 发布信息墙
     */
    @PreAuthorize("@ss.resourceAuth()")
    @PostMapping(value = "/sendContent", name = "发表信息墙")
    public R toContent(@Validated @RequestBody SendContentVo sendContentVo) {

        return R.ok(contentService.sendContent(sendContentVo));
    }

    /**
     * 删除校园墙内容
     */
    @PreAuthorize("@ss.resourceAuth()")
    @DeleteMapping(value = "/delContent/{contentId}", name = "删除自己的校园墙")
    public R delContent(@PathVariable Long contentId) {
        contentService.deleteOwnContent(contentId);
        return R.ok();
    }

    /**
     * 查看自己的信息墙
     */
    @PreAuthorize("@ss.resourceAuth()")
    @PostMapping(value = "/ownContents", name = "查看自己的单个信息墙")
    public R ownContents() {
        ContentEntity contentEntity = new ContentEntity();
        contentEntity.setUserId(SecurityUtils.getUserId());
        PageUtils.startPage(10);
        PageResult<ContentVo> page = contentService.page(contentEntity);
        R r = new R();
        //获取点赞列表
        List<Long> loveContentIds = new ArrayList<>();

        List<Long> ids = loveService.getLoveInfo(SecurityUtils.getUserId(), page.getRows());
        loveContentIds.addAll(ids);

        r.put("loveContentIds", loveContentIds);
        r.put(page);
        return r;
    }

}
