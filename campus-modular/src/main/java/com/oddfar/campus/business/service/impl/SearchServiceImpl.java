package com.oddfar.campus.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oddfar.campus.business.domain.entity.ContentEntity;
import com.oddfar.campus.business.domain.entity.SearchHistoryEntity;
import com.oddfar.campus.business.domain.entity.SearchHotEntity;
import com.oddfar.campus.business.domain.vo.ContentVo;
import com.oddfar.campus.business.mapper.ContentMapper;
import com.oddfar.campus.business.mapper.SearchHistoryMapper;
import com.oddfar.campus.business.mapper.SearchHotMapper;
import com.oddfar.campus.business.service.SearchService;
import com.oddfar.campus.common.core.page.PageUtils;
import com.oddfar.campus.common.domain.PageResult;
import com.oddfar.campus.common.utils.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 搜索服务实现类
 *
 * @author zhiyuan
 */
@Service
public class SearchServiceImpl extends ServiceImpl<SearchHistoryMapper, SearchHistoryEntity>
        implements SearchService {

    @Resource
    private SearchHistoryMapper searchHistoryMapper;

    @Resource
    private SearchHotMapper searchHotMapper;

    @Resource
    private ContentMapper contentMapper;

    @Override
    public PageResult<ContentVo> searchContent(String keyword, Long categoryId, Integer pageNum, Integer pageSize) {
        if (StringUtils.isEmpty(keyword)) {
            return new PageResult<>(new ArrayList<>(), 0L);
        }

        // 开始分页
        PageUtils.startPage(pageNum, pageSize);

        // 构建查询条件
        LambdaQueryWrapper<ContentEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContentEntity::getDelFlag, 0)
                .eq(ContentEntity::getStatus, 1);

        // 分类筛选
        if (categoryId != null && categoryId > 0) {
            wrapper.eq(ContentEntity::getCategoryId, categoryId);
        }

        // 关键词搜索（内容）
        wrapper.like(ContentEntity::getContent, keyword);

        // 按创建时间倒序
        wrapper.orderByDesc(ContentEntity::getCreateTime);

        // 查询内容列表
        List<ContentEntity> contentList = contentMapper.selectList(wrapper);

        // 转换为VO
        List<ContentVo> voList = contentList.stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());

        return PageUtils.getPageResult(voList);
    }

    @Override
    public List<String> getSuggestions(String keyword, Integer limit) {
        if (StringUtils.isEmpty(keyword)) {
            return new ArrayList<>();
        }

        // 从热门搜索中查找匹配的关键词
        LambdaQueryWrapper<SearchHotEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(SearchHotEntity::getKeyword, keyword)
                .orderByDesc(SearchHotEntity::getHotScore)
                .last("LIMIT " + limit);

        List<SearchHotEntity> hotList = searchHotMapper.selectList(wrapper);

        return hotList.stream()
                .map(SearchHotEntity::getKeyword)
                .collect(Collectors.toList());
    }

    @Override
    public List<SearchHistoryEntity> getUserHistory(Long userId, Integer limit) {
        return searchHistoryMapper.selectUserHistory(userId, limit);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUserHistory(Long userId) {
        searchHistoryMapper.deleteUserHistory(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteHistory(Long userId, Long historyId) {
        SearchHistoryEntity history = searchHistoryMapper.selectById(historyId);
        if (history != null && history.getUserId().equals(userId)) {
            history.setDelFlag(1);
            searchHistoryMapper.updateById(history);
        }
    }

    @Override
    public List<SearchHotEntity> getHotSearch(Integer limit) {
        return searchHotMapper.selectHotList(limit);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordSearch(Long userId, String keyword) {
        if (StringUtils.isEmpty(keyword)) {
            return;
        }

        // 记录用户搜索历史
        if (userId != null) {
            searchHistoryMapper.updateSearchCount(userId, keyword);
        }

        // 更新热门搜索
        searchHotMapper.updateHotSearch(keyword);
    }

    /**
     * 转换为VO
     */
    private ContentVo convertToVo(ContentEntity entity) {
        ContentVo vo = new ContentVo();
        vo.setContentId(entity.getContentId());
        vo.setContent(entity.getContent());
        vo.setCategoryId(entity.getCategoryId());
        vo.setUserId(entity.getUserId());
        vo.setLoveCount(entity.getLoveCount());
        vo.setType(entity.getType());
        vo.setFileCount(entity.getFileCount());
        vo.setIsAnonymous(entity.getIsAnonymous());
        vo.setCreateTime(entity.getCreateTime());
        return vo;
    }
}
