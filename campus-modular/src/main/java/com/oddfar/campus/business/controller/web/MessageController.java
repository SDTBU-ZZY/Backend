package com.oddfar.campus.business.controller.web;

import com.oddfar.campus.business.domain.entity.MessageConfigEntity;
import com.oddfar.campus.business.domain.vo.MessageVO;
import com.oddfar.campus.business.service.MessageConfigService;
import com.oddfar.campus.business.service.MessageService;
import com.oddfar.campus.common.annotation.ApiResource;
import com.oddfar.campus.common.core.page.PageUtils;
import com.oddfar.campus.common.domain.PageResult;
import com.oddfar.campus.common.domain.R;
import com.oddfar.campus.common.enums.ResBizTypeEnum;
import com.oddfar.campus.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 消息通知控制器（用户端）
 *
 * @author zhiyuan
 */
@RestController
@RequestMapping("/campus/message")
@ApiResource(name = "消息通知api", appCode = "campus", resBizType = ResBizTypeEnum.BUSINESS)
public class MessageController {

    @Autowired
    private MessageService messageService;

    @Autowired
    private MessageConfigService messageConfigService;

    /**
     * 查询消息列表
     *
     * @param messageType 消息类型（可选）
     * @param isRead      是否已读（可选）
     * @return 消息列表
     */
    @GetMapping(value = "/list", name = "查询消息列表")
    public R getMessageList(@RequestParam(required = false) Integer messageType,
                            @RequestParam(required = false) Integer isRead) {
        Long userId = SecurityUtils.getUserId();
        PageUtils.startPage();
        PageResult<MessageVO> page = messageService.getMessageList(userId, messageType, isRead);
        return R.ok(page);
    }

    /**
     * 查询消息详情
     *
     * @param messageId 消息ID
     * @return 消息详情
     */
    @GetMapping(value = "/{messageId}", name = "查询消息详情")
    public R getMessageById(@PathVariable Long messageId) {
        MessageVO message = messageService.getMessageById(messageId);
        return R.ok(message);
    }

    /**
     * 统计未读消息数量
     *
     * @return 未读消息数量
     */
    @GetMapping(value = "/unreadCount", name = "统计未读消息数量")
    public R countUnreadMessage() {
        Long userId = SecurityUtils.getUserId();
        Integer count = messageService.countUnreadMessage(userId);
        return R.ok(count);
    }

    /**
     * 统计各类型未读消息数量
     *
     * @return 各类型未读消息数量
     */
    @GetMapping(value = "/unreadCountByType", name = "统计各类型未读消息数量")
    public R countUnreadByType() {
        Long userId = SecurityUtils.getUserId();
        List<MessageVO> list = messageService.countUnreadByType(userId);
        return R.ok(list);
    }

    /**
     * 标记消息为已读
     *
     * @param messageId 消息ID
     * @return 操作结果
     */
    @PutMapping(value = "/read/{messageId}", name = "标记消息为已读")
    public R markAsRead(@PathVariable Long messageId) {
        boolean success = messageService.markAsRead(messageId);
        return success ? R.ok("标记成功") : R.error("标记失败");
    }

    /**
     * 批量标记消息为已读
     *
     * @param messageIds 消息ID列表（逗号分隔）
     * @return 操作结果
     */
    @PutMapping(value = "/batchRead", name = "批量标记消息为已读")
    public R batchMarkAsRead(@RequestParam String messageIds) {
        List<Long> ids = Arrays.asList(
            Arrays.stream(messageIds.split(","))
                .map(Long::parseLong)
                .toArray(Long[]::new)
        );
        boolean success = messageService.batchMarkAsRead(ids);
        return success ? R.ok("标记成功") : R.error("标记失败");
    }

    /**
     * 标记所有消息为已读
     *
     * @return 操作结果
     */
    @PutMapping(value = "/readAll", name = "标记所有消息为已读")
    public R markAllAsRead() {
        Long userId = SecurityUtils.getUserId();
        boolean success = messageService.markAllAsRead(userId);
        return success ? R.ok("标记成功") : R.error("标记失败");
    }

    /**
     * 删除消息
     *
     * @param messageId 消息ID
     * @return 操作结果
     */
    @DeleteMapping(value = "/{messageId}", name = "删除消息")
    public R deleteMessage(@PathVariable Long messageId) {
        boolean success = messageService.deleteMessage(messageId);
        return success ? R.ok("删除成功") : R.error("删除失败");
    }

    /**
     * 获取消息配置
     *
     * @return 消息配置
     */
    @GetMapping(value = "/config", name = "获取消息配置")
    public R getConfig() {
        Long userId = SecurityUtils.getUserId();
        MessageConfigEntity config = messageConfigService.getConfigByUserId(userId);
        return R.ok(config);
    }

    /**
     * 更新消息配置
     *
     * @param config 消息配置
     * @return 操作结果
     */
    @PutMapping(value = "/config", name = "更新消息配置")
    public R updateConfig(@RequestBody MessageConfigEntity config) {
        Long userId = SecurityUtils.getUserId();
        config.setUserId(userId);
        boolean success = messageConfigService.updateConfig(config);
        return success ? R.ok("更新成功") : R.error("更新失败");
    }
}
