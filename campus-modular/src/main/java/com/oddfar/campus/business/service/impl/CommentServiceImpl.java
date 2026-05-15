package com.oddfar.campus.business.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oddfar.campus.business.domain.entity.CommentEntity;
import com.oddfar.campus.business.domain.entity.ContentEntity;
import com.oddfar.campus.business.domain.vo.CommentVo;
import com.oddfar.campus.business.enums.CampusBizCodeEnum;
import com.oddfar.campus.business.mapper.CommentMapper;
import com.oddfar.campus.business.mapper.ContentMapper;
import com.oddfar.campus.business.service.CommentService;
import com.oddfar.campus.business.service.MessageService;
import com.oddfar.campus.business.service.UserBehaviorService;
import com.oddfar.campus.common.core.page.PageUtils;
import com.oddfar.campus.common.domain.PageResult;
import com.oddfar.campus.common.exception.ServiceException;
import com.oddfar.campus.common.utils.SecurityUtils;
import com.oddfar.campus.common.utils.ServletUtils;
import com.oddfar.campus.common.utils.StringUtils;
import com.oddfar.campus.common.utils.ip.AddressUtils;
import com.oddfar.campus.common.utils.ip.IpUtils;
import com.oddfar.campus.framework.api.sysconfig.ConfigExpander;
import com.oddfar.campus.business.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 评论服务实现类
 *
 * 【评论结构说明】
 * 本系统采用两级评论结构：
 * - 一级评论：直接评论帖子的评论（parentId=0, oneLevelId=-1）
 * - 二级评论：回复某条评论的评论（parentId=被回复的评论ID, oneLevelId=所属一级评论ID）
 *
 * 【与消息通知的联动】
 * 用户发表评论后，会自动触发消息通知：
 * - 通知帖子作者："有人评论了你的帖子"
 * - 通知被回复者："有人回复了你的评论"
 * 通知通过MessageService发送，并通过WebSocket实时推送
 */
@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, CommentEntity>
        implements CommentService {

    @Autowired
    private CommentMapper commentMapper;
    @Autowired
    private ContentMapper contentMapper;
    @Autowired
    private MessageService messageService;           // 消息通知服务（评论后发送通知）
    @Autowired
    private UserBehaviorService userBehaviorService; // 用户行为记录（用于推荐算法）
    @Autowired
    private StatisticsService statisticsService;     // 统计服务（更新用户活跃度）

    /** 管理后台：分页查询评论列表 */
    @Override
    public PageResult<CommentEntity> page(CommentEntity comment) {
        return commentMapper.selectPage(comment);
    }

    /**
     * 查询帖子的一级评论列表（前端展示用）
     *
     * 逻辑：
     * 1. 先查询该帖子下的所有一级评论（直接评论帖子的）
     * 2. 对每条一级评论，额外查询其下有帖子作者参与的子评论（高亮显示作者回复）
     * 3. 设置头像等展示信息
     */
    @Override
    public PageResult<CommentVo> selectOneLevel(CommentEntity comment) {
        // 查询帖子是否存在
        ContentEntity content = contentMapper.selectById(comment.getContentId());

        if (content != null) {
            comment.setCommentId(content.getContentId());
            // 分页查询一级评论（每页10条）
            PageUtils.startPage(10);
            List<CommentVo> oneLevel = commentMapper.getOneLevel(comment);

            // 查询一级评论下有帖子作者参与的子评论（让作者的回复优先展示）
            if (oneLevel != null && oneLevel.size() > 0) {
                List<Long> commentIdList = oneLevel.stream().map(CommentVo::getCommentId).collect(Collectors.toList());
                List<CommentVo> oneLevelChild = commentMapper.getOneLevelChildHaveAuthor(commentIdList, content.getUserId());
                oneLevel.addAll(oneLevelChild);
            }

            // 设置头像等展示信息
            setCommentOther(oneLevel);

            return PageUtils.getPageResult(oneLevel);
        } else {
            return null;
        }
    }

    /** 查询某条一级评论下的所有子评论（展开更多回复时调用） */
    @Override
    public PageResult<CommentVo> selectOneLevelChild(CommentEntity comment) {
        PageUtils.startPage(10);
        List<CommentVo> oneLevelChild = commentMapper.getOneLevelChild(comment);
        setCommentOther(oneLevelChild);
        return PageUtils.getPageResult(oneLevelChild);
    }

    /** 查询某条评论的完整回复链 */
    @Override
    public List<CommentVo> selectOneLevelChildList(Long commentId) {
        CommentEntity commentEntity = commentMapper.selectById(commentId);
        if (commentEntity == null) {
            throw new ServiceException(CampusBizCodeEnum.COMMENT_IS_NULL.getMsg(), CampusBizCodeEnum.COMMENT_IS_NULL.getCode());
        }
        List<CommentVo> oneLevelChild = null;
        if (commentEntity.getOneLevelId() == -1) {
            // 如果本身就是一级评论，查询它下面的所有子评论
            oneLevelChild = commentMapper.getOneLevelChildList(commentEntity.getCommentId(), commentId);
        } else {
            // 如果是二级评论，查询同属一个一级评论下的所有子评论
            oneLevelChild = commentMapper.getOneLevelChildList(commentId, commentEntity.getOneLevelId());
        }
        setCommentOther(oneLevelChild);

        return oneLevelChild;
    }

    @Override
    public CommentVo selectCommentVo(Long commentId) {
        return commentMapper.selectCommentVo(commentId);
    }

    /** 查询当前登录用户发表的所有评论 */
    @Override
    public List<CommentVo> selectOwnComment() {
        List<CommentVo> commentVos = commentMapper.selectOwnComment(SecurityUtils.getUserId());
        return commentVos;
    }

    /** 统计某帖子的评论总数 */
    @Override
    public Long selectCommentCount(Long contentId) {
        return commentMapper.getCommentCount( contentId);
    }

    /**
     * 发表评论（核心方法）
     *
     * 【支持两种评论场景】
     * 1. 直接评论帖子（一级评论）：comment.contentId有值，comment.commentId为空
     * 2. 回复某条评论（二级评论）：comment.commentId有值（被回复的评论ID）
     *
     * 【完整流程】
     * 1. 判断是一级评论还是二级评论，设置parentId和oneLevelId
     * 2. 生成评论ID，记录用户IP和地址
     * 3. 保存评论到数据库
     * 4. 记录用户行为（用于推荐算法的数据采集）
     * 5. 发送消息通知（通知帖子作者和被回复者）
     * 6. 更新用户活跃度统计
     */
    @Override
    public Long insertComment(CommentEntity comment) {
        Long userId = SecurityUtils.getUserId(); // 获取当前登录用户ID

        if (comment.getContentId() != null) {
            // ===== 场景1：直接评论帖子（一级评论） =====
            ContentEntity contentEntity = contentMapper.selectById(comment.getContentId());
            // 校验帖子是否存在且状态正常（status=1表示已发布）
            if (contentEntity == null || contentEntity.getStatus() != 1) {
                throw new ServiceException(CampusBizCodeEnum.CONTENT_OPERATION_PROHIBITED.getMsg(),
                        CampusBizCodeEnum.CONTENT_OPERATION_PROHIBITED.getCode());
            }

        } else {
            // ===== 场景2：回复某条评论（二级评论） =====
            CommentEntity commentEntity = commentMapper.selectById(comment.getCommentId());
            if (commentEntity == null) {
                throw new ServiceException(CampusBizCodeEnum.COMMENT_IS_NULL.getMsg(),
                        CampusBizCodeEnum.COMMENT_IS_NULL.getCode());
            }

            // 设置父评论ID（被回复的评论）
            comment.setParentId(commentEntity.getCommentId());

            // 设置一级评论ID（用于前端展示评论树结构）
            if (commentEntity.getParentId() == 0) {
                // 被回复的是一级评论，则oneLevelId就是它自己
                comment.setOneLevelId(commentEntity.getCommentId());
                comment.setToUserId(commentEntity.getUserId());
            } else {
                // 被回复的是二级评论，oneLevelId继承它的oneLevelId
                comment.setOneLevelId(commentEntity.getOneLevelId());
                comment.setToUserId(commentEntity.getUserId());
            }

            // 设置帖子ID（从被回复的评论中获取）
            comment.setContentId(commentEntity.getContentId());
        }

        // 生成唯一评论ID（雪花算法）
        comment.setCommentId(IdWorker.getId());
        comment.setCommentId(IdWorker.getId());
        comment.setUserId(userId);
        // 记录评论者的IP地址和归属地（用于显示"来自xx"）
        comment.setIp(IpUtils.getIpAddr(ServletUtils.getRequest()));
        comment.setAddress(AddressUtils.getRealAddressByIP(comment.getIp()));
        // 保存评论到数据库
        commentMapper.insert(comment);

        // 记录评论行为到用户行为表（推荐算法会用到，行为类型3=评论）
        userBehaviorService.recordBehavior(userId, comment.getContentId(), 3, null);

        // ===== 发送评论通知（通过WebSocket实时推送） =====
        ContentEntity contentEntity = contentMapper.selectById(comment.getContentId());
        if (contentEntity != null && contentEntity.getUserId() != null) {
            if (comment.getToUserId() != null && !comment.getToUserId().equals(userId)) {
                // 情况A：回复了某人的评论 → 通知被回复者
                messageService.sendCommentMessage(
                    comment.getToUserId(),
                    comment.getCommentId(),
                    comment.getContentId(),
                    userId
                );

                // 如果被回复者不是帖子作者，还要额外通知帖子作者
                if (!contentEntity.getUserId().equals(userId) && !contentEntity.getUserId().equals(comment.getToUserId())) {
                    messageService.sendCommentMessage(
                        contentEntity.getUserId(),
                        comment.getCommentId(),
                        comment.getContentId(),
                        userId
                    );
                }
            } else {
                // 情况B：直接评论帖子（一级评论） → 只通知帖子作者
                if (!contentEntity.getUserId().equals(userId)) {
                    messageService.sendCommentMessage(
                        contentEntity.getUserId(),
                        comment.getCommentId(),
                        comment.getContentId(),
                        userId
                    );
                }
            }
        }

        // 更新用户活跃度统计（发帖+0, 评论+1, 点赞+0）
        statisticsService.updateUserActive(userId, 0, 1, 0);

        return comment.getCommentId();
    }

    /** 更新评论 */
    @Override
    public int updateComment(CommentEntity comment) {
        return commentMapper.updateById(comment);
    }

    /** 删除自己的评论（只能删除自己发表的，不能删别人的） */
    @Override
    public int delOwnComment(Long commentId) {
        CommentEntity commentEntity = commentMapper.selectById(commentId);
        if (commentEntity != null && commentEntity.getUserId().equals(SecurityUtils.getUserId())) {
            return commentMapper.deleteById(commentId);
        } else {
            throw new ServiceException(CampusBizCodeEnum.COMMENT_DEL_ERR.getMsg(), CampusBizCodeEnum.COMMENT_DEL_ERR.getCode());
        }
    }

    /** 设置评论的展示信息（如默认头像） */
    private void setCommentOther(List<CommentVo> commentVos) {
        String userDefaultAvatar = ConfigExpander.getUserDefaultAvatar();
        commentVos.stream().forEach(commentVo -> {
            if (StringUtils.isEmpty(commentVo.getAvatar())) {
                commentVo.setAvatar(userDefaultAvatar);
            }
        });
    }
}




