package com.oddfar.campus.business.controller.admin;

import com.oddfar.campus.business.domain.vo.MessageVO;
import com.oddfar.campus.business.service.MessageService;
import com.oddfar.campus.common.annotation.ApiResource;
import com.oddfar.campus.common.core.page.PageUtils;
import com.oddfar.campus.common.domain.PageResult;
import com.oddfar.campus.common.domain.R;
import com.oddfar.campus.common.enums.ResBizTypeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 消息通知管理（管理端）
 *
 * @author zhiyuan
 */
@RestController
@RequestMapping("/admin/message")
@ApiResource(name = "消息通知管理", appCode = "campus", resBizType = ResBizTypeEnum.BUSINESS)
public class MessageAdminController {

    @Autowired
    private MessageService messageService;

    /**
     * 查询消息列表
     *
     * @param userId      用户ID（可选）
     * @param messageType 消息类型（可选）
     * @param isRead      是否已读（可选）
     * @return 消息列表
     */
    @GetMapping(value = "/list", name = "查询消息列表")
    @PreAuthorize("@ss.resourceAuth()")
    public R getMessageList(@RequestParam(required = false) Long userId,
                            @RequestParam(required = false) Integer messageType,
                            @RequestParam(required = false) Integer isRead) {
        PageUtils.startPage();
        PageResult<MessageVO> page = messageService.getMessageList(userId, messageType, isRead);
        return R.ok().put(page);
    }

    /**
     * 查询消息详情
     *
     * @param messageId 消息ID
     * @return 消息详情
     */
    @GetMapping(value = "/{messageId}", name = "查询消息详情")
    @PreAuthorize("@ss.resourceAuth()")
    public R getMessageById(@PathVariable Long messageId) {
        MessageVO message = messageService.getMessageById(messageId);
        return R.ok(message);
    }

    /**
     * 删除消息
     *
     * @param messageId 消息ID
     * @return 操作结果
     */
    @DeleteMapping(value = "/{messageId}", name = "删除消息")
    @PreAuthorize("@ss.resourceAuth()")
    public R deleteMessage(@PathVariable Long messageId) {
        boolean success = messageService.deleteMessage(messageId);
        return success ? R.ok("删除成功") : R.error("删除失败");
    }

    /**
     * 发送系统通知
     *
     * @param userId  接收用户ID（null表示全体用户）
     * @param content 通知内容
     * @return 操作结果
     */
    @PostMapping(value = "/sendSystem", name = "发送系统通知")
    @PreAuthorize("@ss.resourceAuth()")
    public R sendSystemMessage(@RequestParam(required = false) Long userId,
                               @RequestParam String content) {
        messageService.sendSystemMessage(userId, content);
        return R.ok("发送成功");
    }
}
