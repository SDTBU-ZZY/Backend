package com.oddfar.campus.business.mapper;

import com.oddfar.campus.business.domain.entity.MessageConfigEntity;
import com.oddfar.campus.common.core.BaseMapperX;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 消息配置 Mapper 接口
 *
 * @author zhiyuan
 */
@Mapper
public interface MessageConfigMapper extends BaseMapperX<MessageConfigEntity> {

    /**
     * 根据用户ID查询消息配置
     *
     * @param userId 用户ID
     * @return 消息配置
     */
    MessageConfigEntity selectByUserId(@Param("userId") Long userId);
}
