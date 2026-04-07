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


@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, CommentEntity>
        implements CommentService {

    @Autowired
    private CommentMapper commentMapper;
    @Autowired
    private ContentMapper contentMapper;
    @Autowired
    private MessageService messageService;
    @Autowired
    private UserBehaviorService userBehaviorService;
    @Autowired
    private StatisticsService statisticsService;

    @Override
    public PageResult<CommentEntity> page(CommentEntity comment) {
        return commentMapper.selectPage(comment);
    }

    @Override
    public PageResult<CommentVo> selectOneLevel(CommentEntity comment) {
        //设置分页
//        int firstIndex = (comment.getPageNum() - 1) * comment.getPageSize();
//        comment.setPageNum(firstIndex);

        ContentEntity content = contentMapper.selectById(comment.getContentId());

        if (content != null) {
            comment.setCommentId(content.getContentId());
            //开始分页，固定大小10
            PageUtils.startPage(10);
            //获取一级评论
            List<CommentVo> oneLevel = commentMapper.getOneLevel(comment);
            //查询一级评论中的子评论有作者的
            if (oneLevel != null && oneLevel.size() > 0) {
                List<Long> commentIdList = oneLevel.stream().map(CommentVo::getCommentId).collect(Collectors.toList());
                List<CommentVo> oneLevelChild = commentMapper.getOneLevelChildHaveAuthor(commentIdList, content.getUserId());
                oneLevel.addAll(oneLevelChild);
            }

            setCommentOther(oneLevel);

            //封装分页数据
//            return new PageResult<CommentVo>(oneLevel, selectCommentCount(content.getContentId()));
            return PageUtils.getPageResult(oneLevel);
        } else {
            return null;
        }

    }

    @Override
    public PageResult<CommentVo> selectOneLevelChild(CommentEntity comment) {
        //开始分页，固定大小10
        PageUtils.startPage(10);
        List<CommentVo> oneLevelChild = commentMapper.getOneLevelChild(comment);
        setCommentOther(oneLevelChild);
        //封装分页数据
        return PageUtils.getPageResult(oneLevelChild);
    }

    @Override
    public List<CommentVo> selectOneLevelChildList(Long commentId) {
        CommentEntity commentEntity = commentMapper.selectById(commentId);
        if (commentEntity == null) {
            throw new ServiceException(CampusBizCodeEnum.COMMENT_IS_NULL.getMsg(), CampusBizCodeEnum.COMMENT_IS_NULL.getCode());
        }
        List<CommentVo> oneLevelChild = null;
        if (commentEntity.getOneLevelId() == -1) {
            oneLevelChild = commentMapper.getOneLevelChildList(commentEntity.getCommentId(), commentId);
        } else {
            oneLevelChild = commentMapper.getOneLevelChildList(commentId, commentEntity.getOneLevelId());
        }
        setCommentOther(oneLevelChild);

        return oneLevelChild;
    }

    @Override
    public CommentVo selectCommentVo(Long commentId) {
        return commentMapper.selectCommentVo(commentId);
    }

    @Override
    public List<CommentVo> selectOwnComment() {

        List<CommentVo> commentVos = commentMapper.selectOwnComment(SecurityUtils.getUserId());

        return commentVos;
    }

    @Override
    public Long selectCommentCount(Long contentId) {
        return commentMapper.getCommentCount( contentId);
    }

    @Override
    public Long insertComment(CommentEntity comment) {
        Long userId = SecurityUtils.getUserId();
        if (comment.getContentId() != null) {
            //添加一级评论
            ContentEntity contentEntity = contentMapper.selectById(comment.getContentId());
            if (contentEntity == null || contentEntity.getStatus() != 1) {
                throw new ServiceException(CampusBizCodeEnum.CONTENT_OPERATION_PROHIBITED.getMsg(),
                        CampusBizCodeEnum.CONTENT_OPERATION_PROHIBITED.getCode());
            }

        } else {
            //给评论添加评论
            CommentEntity commentEntity = commentMapper.selectById(comment.getCommentId());
            if (commentEntity == null) {
                throw new ServiceException(CampusBizCodeEnum.COMMENT_IS_NULL.getMsg(),
                        CampusBizCodeEnum.COMMENT_IS_NULL.getCode());
            }

            comment.setParentId(commentEntity.getCommentId());
            //设置一级评论id
            if (commentEntity.getParentId() == 0) {
                comment.setOneLevelId(commentEntity.getCommentId());
                // 回复一级评论时，设置 toUserId 为一级评论的作者
                comment.setToUserId(commentEntity.getUserId());
            } else {
                comment.setOneLevelId(commentEntity.getOneLevelId());
                comment.setToUserId(commentEntity.getUserId());
            }

            comment.setContentId(commentEntity.getContentId());
        }
        comment.setCommentId(IdWorker.getId());
        comment.setCommentId(IdWorker.getId());
        comment.setUserId(userId);
        comment.setIp(IpUtils.getIpAddr(ServletUtils.getRequest()));
        comment.setAddress(AddressUtils.getRealAddressByIP(comment.getIp()));
        commentMapper.insert(comment);

        // 记录评论行为
        userBehaviorService.recordBehavior(userId, comment.getContentId(), 3, null);

        // 发送评论通知
        ContentEntity contentEntity = contentMapper.selectById(comment.getContentId());
        if (contentEntity != null && contentEntity.getUserId() != null) {
            // 如果是回复评论
            if (comment.getToUserId() != null && !comment.getToUserId().equals(userId)) {
                // 通知被回复的用户
                messageService.sendCommentMessage(
                    comment.getToUserId(),
                    comment.getCommentId(),
                    comment.getContentId(),
                    userId
                );

                // 如果被回复的用户不是帖子作者，也通知帖子作者
                if (!contentEntity.getUserId().equals(userId) && !contentEntity.getUserId().equals(comment.getToUserId())) {
                    messageService.sendCommentMessage(
                        contentEntity.getUserId(),
                        comment.getCommentId(),
                        comment.getContentId(),
                        userId
                    );
                }
            } else {
                // 如果是直接评论帖子（一级评论），只通知帖子作者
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

        // 更新用户活跃度统计
        statisticsService.updateUserActive(userId, 0, 1, 0);

        return comment.getCommentId();
    }

    @Override
    public int updateComment(CommentEntity comment) {
        return commentMapper.updateById(comment);
    }

    @Override
    public int delOwnComment(Long commentId) {
        CommentEntity commentEntity = commentMapper.selectById(commentId);
        if (commentEntity != null && commentEntity.getUserId().equals(SecurityUtils.getUserId())) {
            return commentMapper.deleteById(commentId);
        } else {
            throw new ServiceException(CampusBizCodeEnum.COMMENT_DEL_ERR.getMsg(), CampusBizCodeEnum.COMMENT_DEL_ERR.getCode());
        }
    }

    private void setCommentOther(List<CommentVo> commentVos) {
        String userDefaultAvatar = ConfigExpander.getUserDefaultAvatar();
        commentVos.stream().forEach(commentVo -> {
            if (StringUtils.isEmpty(commentVo.getAvatar())) {
                commentVo.setAvatar(userDefaultAvatar);
            }
        });

    }
}




