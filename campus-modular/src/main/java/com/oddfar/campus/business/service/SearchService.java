package com.oddfar.campus.business.service;

import com.oddfar.campus.business.domain.entity.SearchHistoryEntity;
import com.oddfar.campus.business.domain.entity.SearchHotEntity;
import com.oddfar.campus.business.domain.vo.ContentVo;
import com.oddfar.campus.business.domain.vo.SearchResultVO;
import com.oddfar.campus.common.domain.PageResult;

import java.util.List;

/**
 * 搜索服务接口
 *
 * @author zhiyuan
 */
public interface SearchService {

    /**
     * 搜索内容
     *
     * @param keyword    搜索关键词
     * @param categoryId 分类ID（可选）
     * @param pageNum    页码
     * @param pageSize   每页数量
     * @return 搜索结果
     */
    PageResult<ContentVo> searchContent(String keyword, Long categoryId, Integer pageNum, Integer pageSize);

    /**
     * 获取搜索建议
     *
     * @param keyword 关键词前缀
     * @param limit   数量限制
     * @return 搜索建议列表
     */
    List<String> getSuggestions(String keyword, Integer limit);

    /**
     * 获取用户搜索历史
     *
     * @param userId 用户ID
     * @param limit  数量限制
     * @return 搜索历史列表
     */
    List<SearchHistoryEntity> getUserHistory(Long userId, Integer limit);

    /**
     * 删除用户搜索历史
     *
     * @param userId 用户ID
     */
    void deleteUserHistory(Long userId);

    /**
     * 删除单条搜索历史
     *
     * @param userId    用户ID
     * @param historyId 历史ID
     */
    void deleteHistory(Long userId, Long historyId);

    /**
     * 获取热门搜索
     *
     * @param limit 数量限制
     * @return 热门搜索列表
     */
    List<SearchHotEntity> getHotSearch(Integer limit);

    /**
     * 记录搜索行为
     *
     * @param userId  用户ID
     * @param keyword 搜索关键词
     */
    void recordSearch(Long userId, String keyword);
}
