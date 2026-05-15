package com.oddfar.campus.business.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageInfo;
import com.oddfar.campus.business.core.expander.CampusConfigExpander;
import com.oddfar.campus.business.domain.entity.CategoryEntity;
import com.oddfar.campus.business.domain.entity.ContentEntity;
import com.oddfar.campus.business.domain.vo.CampusFileVo;
import com.oddfar.campus.business.domain.vo.ContentVo;
import com.oddfar.campus.business.domain.vo.SendContentVo;
import com.oddfar.campus.business.enums.CampusBizCodeEnum;
import com.oddfar.campus.business.mapper.ContentLoveMapper;
import com.oddfar.campus.business.mapper.ContentMapper;
import com.oddfar.campus.business.service.CampusFileService;
import com.oddfar.campus.business.service.CategoryService;
import com.oddfar.campus.business.service.ContentService;
import com.oddfar.campus.business.service.RecommendService;
import com.oddfar.campus.business.service.StatisticsService;
import com.oddfar.campus.business.domain.vo.ContentRecommendVo;
import com.oddfar.campus.common.core.page.PageUtils;
import com.oddfar.campus.common.domain.PageResult;
import com.oddfar.campus.common.exception.ServiceException;
import com.oddfar.campus.common.utils.SecurityUtils;
import com.oddfar.campus.framework.api.sysconfig.ConfigExpander;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * 内容服务实现类
 *
 * 【功能概述】
 * 负责校园信息墙的核心业务：内容发布、内容查询、内容删除。
 * 信息墙支持三种内容类型：纯文字(type=0)、图片(type=1)、视频(type=2)
 *
 * 【内容展示模式】
 * - 最新墙：按发布时间倒序
 * - 热门墙：按互动热度排序
 * - 推荐墙：基于推荐算法排序（调用RecommendService）
 * - 分类墙：按指定分类筛选
 */
@Service
public class ContentServiceImpl extends ServiceImpl<ContentMapper, ContentEntity>
        implements ContentService {

    private static final int WEB_PAGE_SIZE = 10; // 前端每页显示条数
    @Resource
    private ContentMapper contentMapper;
    @Resource
    private CategoryService categoryService;       // 分类服务
    @Resource
    private ContentLoveMapper contentLoveMapper;   // 点赞数据访问
    @Resource
    private CampusFileService fileService;         // 文件服务（图片/视频上传）
    @Resource
    private RecommendService recommendService;     // 推荐服务
    @Resource
    private StatisticsService statisticsService;   // 统计服务

    /** 通用分页查询：设置查询条件 → 查询内容列表 → 填充文件URL和标签 */
    @Override
    public PageResult<ContentVo> page(ContentEntity contentEntity) {
        // 设置分类查询条件（包含子分类）
        setQueryContentEntity(contentEntity);

        List<ContentVo> contentVos = contentMapper.selectContentList(contentEntity);
        // 处理匿名帖子（隐藏用户信息）
        setAnonymous(contentVos);
        // 填充每条内容的图片/视频URL
        setFileListByContentVos(contentVos);
        // 填充标签信息
        setTagListByContentVos(contentVos);

        return PageUtils.getPageResult(contentVos);
    }

    /** 最新墙：按发布时间倒序排列 */
    @Override
    public PageResult<ContentVo> newestPage() {
        ContentEntity contentEntity = new ContentEntity();
        contentEntity.getParams().put("orderBy", "newest"); // 排序方式=最新
        contentEntity.setStatus(1);                          // 只查已发布的
        PageUtils.startPage(WEB_PAGE_SIZE);
        return page(contentEntity);
    }

    /** 热门墙：按互动热度排序（点赞+评论综合） */
    @Override
    public PageResult<ContentVo> hotPage() {
        ContentEntity contentEntity = new ContentEntity();
        contentEntity.setStatus(1);
        contentEntity.getParams().put("orderBy", "hotContent"); // 排序方式=热门
        PageUtils.startPage(WEB_PAGE_SIZE);
        return page(contentEntity);
    }

    @Override
    public PageResult<ContentVo> getLoveContentByUserId(Long userId) {
        //开始分页
        PageUtils.startPage(WEB_PAGE_SIZE);
        List<Long> contentIds = contentMapper.selectLoveContentList(userId);
        //获取总点赞的墙数量
        long total = new PageInfo(contentIds).getTotal();
        List<ContentVo> contentVos = contentMapper.selectContentByIds(contentIds);

        return new PageResult<>(contentVos, total);
    }

    @Override
    public PageResult<ContentVo> getOwnContent() {

        ContentEntity contentEntity = new ContentEntity();
        contentEntity.setUserId(SecurityUtils.getUserId());
        contentEntity.getParams().put("orderBy", "newest");
        //开始分页
        PageUtils.startPage(WEB_PAGE_SIZE);
        return page(contentEntity);
    }


    @Override
    public ContentVo selectContentByContentId(ContentEntity contentEntity) {
        ContentVo contentVo = contentMapper.selectContentByContent(contentEntity);
        if (contentVo != null) {
            //设置文件
            setFileByContentEntity(contentVo);
        }
        return contentVo;
    }

    /**
     * 发布信息墙内容（用户发帖的核心方法）
     *
     * 【完整流程】
     * 1. 校验发布参数（分类是否存在、文件数量是否合规）
     * 2. 设置内容属性（用户ID、文件数量、内容类型）
     * 3. 生成唯一内容ID（雪花算法）
     * 4. 插入数据库
     * 5. 关联上传的文件（图片/视频）
     * 6. 更新用户活跃度统计
     *
     * @param sendContentVo 发布内容的请求参数（包含文字内容、分类、文件列表等）
     * @return 插入结果（1=成功）
     */
    @Override
    @Transactional
    public int sendContent(SendContentVo sendContentVo) {

        ContentEntity contentEntity = new ContentEntity();
        // 校验：分类是否存在、文件类型和数量是否合规
        assertAllowed(sendContentVo);
        // 将请求参数复制到实体对象
        BeanUtil.copyProperties(sendContentVo, contentEntity);

        // 设置发布者为当前登录用户
        contentEntity.setUserId(SecurityUtils.getUserId());
        // 设置文件数量
        if (sendContentVo.getFileList() != null && sendContentVo.getFileList().size() > 0) {
            contentEntity.setFileCount(sendContentVo.getFileList().size());
        } else {
            contentEntity.setFileCount(0);
            contentEntity.setType(0); // 无文件则强制为纯文字类型
        }

        // 生成唯一内容ID并设置状态为已发布
        contentEntity.setContentId(IdWorker.getId());
        contentEntity.setStatus(1); // status=1表示已发布（直接发布，不需要审核）
        int insert = contentMapper.insert(contentEntity);

        // 将上传的文件与该内容关联（更新文件表中的contentId字段）
        fileService.updateContentFile(sendContentVo.getFileList(), contentEntity.getContentId());

        // 更新用户活跃度（发帖+1, 评论+0, 点赞+0）
        statisticsService.updateUserActive(SecurityUtils.getUserId(), 1, 0, 0);

        return insert;
    }

    @Override
    public int updateContent(ContentEntity content) {

        return contentMapper.updateById(content);
    }

    @Override
    public List<ContentEntity> getSimpleHotContent() {

        return contentMapper.getSimpleHotContent();
    }

    @Override
    public List<ContentEntity> getSimpleContentText(List<Long> contentIdList) {
        List<ContentEntity> simpleContentText = contentMapper.getSimpleContentText(contentIdList);
        return simpleContentText;
    }

    @Override
    public void deleteContentById(Long contentId) {
        ContentEntity contentEntity = contentMapper.selectById(contentId);
        if (contentEntity == null) {
            return;
        }
        contentMapper.deleteById(contentId);
    }

    @Override
    public void deleteOwnContent(Long contentId) {
        Long userId = SecurityUtils.getUserId();
        ContentEntity contentEntity = contentMapper.selectById(contentId);
        if (contentEntity != null && contentEntity.getUserId().equals(userId)) {
            deleteContentById(contentId);
        } else {
            throw new ServiceException(CampusBizCodeEnum.CONTENT_NOT_YOU.getMsg(), CampusBizCodeEnum.CONTENT_NOT_YOU.getCode());
        }
    }

    @Override
    public boolean checkOwnContent(Long contentId) {
        ContentEntity contentEntity = contentMapper.selectById(contentId);
        if (contentEntity.getUserId().equals(SecurityUtils.getUserId())) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * 推荐墙：基于推荐算法排序展示内容
     *
     * 流程：
     * 1. 调用推荐服务获取推荐内容ID列表（已登录用个性化推荐，未登录用通用推荐）
     * 2. 根据ID批量查询完整的ContentVo数据
     * 3. 按推荐分重新排序（因为批量查询默认按时间排序）
     * 4. 填充文件URL、标签、匿名信息等展示数据
     */
    @Override
    public PageResult<ContentVo> recommendPage() {
        // 根据登录状态选择推荐策略
        List<ContentRecommendVo> recommendList;
        if (SecurityUtils.isLogin()) {
            // 已登录：使用个性化推荐（基于用户偏好）
            recommendList = recommendService.getPersonalizedRecommendation(SecurityUtils.getUserId(), WEB_PAGE_SIZE);
        } else {
            // 未登录：使用通用推荐（基于全站热度）
            recommendList = recommendService.getGeneralRecommendation(WEB_PAGE_SIZE);
        }

        if (recommendList == null || recommendList.isEmpty()) {
            return new PageResult<>(new ArrayList<>(), 0);
        }

        // 提取推荐结果中的contentId列表
        List<Long> contentIds = recommendList.stream()
                .map(ContentRecommendVo::getContentId).collect(Collectors.toList());

        // 批量查询完整的内容数据（包含用户信息、评论数等）
        List<ContentVo> contentVos = contentMapper.selectContentByIds(contentIds);

        // 按推荐分重新排序（selectContentByIds默认按create_time排序，需要恢复推荐顺序）
        Map<Long, Integer> orderMap = new HashMap<>();
        for (int i = 0; i < contentIds.size(); i++) {
            orderMap.put(contentIds.get(i), i);
        }
        contentVos.sort(Comparator.comparingInt(vo -> orderMap.getOrDefault(vo.getContentId(), Integer.MAX_VALUE)));

        // 填充展示数据
        setAnonymous(contentVos);
        setFileListByContentVos(contentVos);
        setTagListByContentVos(contentVos);

        return new PageResult<>(contentVos, contentVos.size());
    }


    /**
     * 发布前的参数校验
     *
     * 校验规则：
     * - 分类必须存在
     * - 纯文字类型(type=0)：内容不能为空
     * - 图片类型(type=1)：文件数量1~3张
     * - 视频类型(type=2)：文件数量必须为1个
     * - 文件必须真实存在（防止伪造文件ID）
     */
    private void assertAllowed(SendContentVo sendContentVo) {

        CategoryEntity category = categoryService.getById(sendContentVo.getCategoryId());
        if (category == null) {
            throw new ServiceException(CampusBizCodeEnum.CATEGORY_NOT_EXIST.getMsg(),
                    CampusBizCodeEnum.CATEGORY_NOT_EXIST.getCode());
        }

        if (sendContentVo.getType() == 0) {
            //类别为文字时候，内容不能为空
            if (sendContentVo.getContent().length() == 0) {
                throw new ServiceException(CampusBizCodeEnum.CONTENT_NOT_NULL.getMsg(),
                        CampusBizCodeEnum.CONTENT_NOT_NULL.getCode());
            }
            sendContentVo.setFileList(null);
        } else {
            if (sendContentVo.getFileList() == null) {
                throw new ServiceException(CampusBizCodeEnum.CONTENT_FILE_COUNT_EXCEPTION.getMsg(),
                        CampusBizCodeEnum.CONTENT_FILE_COUNT_EXCEPTION.getCode());
            }
            if (sendContentVo.getType() == 1) {
                //类别为图片时候，文件数量最大为3
                if (sendContentVo.getFileList().size() < 1 || sendContentVo.getFileList().size() > 3) {
                    throw new ServiceException(CampusBizCodeEnum.CONTENT_FILE_COUNT_EXCEPTION.getMsg(),
                            CampusBizCodeEnum.CONTENT_FILE_COUNT_EXCEPTION.getCode());
                }
            }
            if (sendContentVo.getType() == 2) {
                //类别为视频，文件数量为1
                if (sendContentVo.getFileList().size() != 1) {
                    throw new ServiceException(CampusBizCodeEnum.CONTENT_FILE_COUNT_EXCEPTION.getMsg(),
                            CampusBizCodeEnum.CONTENT_FILE_COUNT_EXCEPTION.getCode());
                }
            }
            //判断文件是否都存在
            if (!fileService.fileExist(sendContentVo.getFileList(), sendContentVo.getType())) {
                throw new ServiceException(CampusBizCodeEnum.CONTENT_FILE_EXCEPTION.getMsg(),
                        CampusBizCodeEnum.CONTENT_FILE_EXCEPTION.getCode());
            }
        }

    }

    /**
     * 用户发表信息墙时，设置其参数
     *
     * @param contentEntity
     */
    private void setAddContentEntity(ContentEntity contentEntity) {


    }

    /**
     * 查询信息墙时，设置分类等其他参数
     *
     * @param contentEntity
     */
    private void setQueryContentEntity(ContentEntity contentEntity) {

        CategoryEntity category = categoryService.selectCategoryById(contentEntity.getCategoryId());
        //查询当前分类及其子类
        if (category != null && category.getParentId() == 0 && category.getChildren() != null) {
            List<Long> categoryIds = category.getChildren().stream()
                    .map(CategoryEntity::getCategoryId).collect(Collectors.toList());
            categoryIds.add(contentEntity.getCategoryId());
            contentEntity.getParams().put("categoryIds", categoryIds);
        }
        //查询当前分类
        if (category != null && (category.getParentId() != 0 || category.getChildren() == null)) {
            List<Long> categoryIds = new ArrayList<>();
            categoryIds.add(category.getCategoryId());
            contentEntity.getParams().put("categoryIds", categoryIds);
        }
    }

    /**
     * 设置信息墙列表的文件url列表
     *
     * @param contentVos
     */
    private void setFileListByContentVos(List<ContentVo> contentVos) {

        List<Long> contentIds = contentVos.stream().map(ContentVo::getContentId).collect(Collectors.toList());
        //获取文件
        if (contentIds.size() <= 0) {
            return;
        }
        List<CampusFileVo> contentFiles = fileService.getContentFile(contentIds);
        //把文件list转map
        Map<Long, CampusFileVo> fileVoMap =
                contentFiles.stream().collect(Collectors.toMap(CampusFileVo::getContentId, Function.identity()));
        //文件信息加入到ContentVo集合
        contentVos.forEach(vo -> {
            if (fileVoMap.containsKey(vo.getContentId())) {
                vo.setFileUrl(fileVoMap.get(vo.getContentId()).getFileUrls());
            }
        });

    }

    /**
     * 设置信息墙列表的标签列表
     *
     * @param contentVos
     */
    private void setTagListByContentVos(List<ContentVo> contentVos) {

        List<Long> contentIds = contentVos.stream().map(ContentVo::getContentId).collect(Collectors.toList());
        if (contentIds.size() <= 0) {
            return;
        }

    }

    /**
     * 设置信息墙的文件
     *
     * @param contentVo
     */
    private void setFileByContentEntity(ContentVo contentVo) {
        //设置头像
        Map<String, Object> params = contentVo.getParams();
        if ((!params.containsKey("avatar")) || ObjectUtil.isEmpty(params.get("avatar"))) {
            params.put("avatar", ConfigExpander.getUserDefaultAvatar());
        }

        if (contentVo.getType() != 0) {

        }
        CampusFileVo contentFile = fileService.getContentFile(contentVo.getContentId());
        if (contentFile != null) {
            contentVo.setFileUrl(contentFile.getFileUrls());
        }

    }

    /**
     * 设置匿名数据
     *
     * @param contentVos
     */
    private void setAnonymous(List<ContentVo> contentVos) {
        String userDefaultAvatar = ConfigExpander.getUserDefaultAvatar();
        for (ContentVo contentVo : contentVos) {
            Map<String, Object> params = contentVo.getParams();
            if (contentVo.getIsAnonymous() == 1) {
                contentVo.setUserId(null);

                params.put("avatar", CampusConfigExpander.getCampusAnonymousImage());
                params.put("nickName", "匿名用户");
                params.put("userId", null);
                params.put("userName", null);

            }
            //设置头像
            if ((!params.containsKey("avatar")) || ObjectUtil.isEmpty(params.get("avatar"))) {
                params.put("avatar", userDefaultAvatar);
            }

        }

    }


}




