package com.oddfar.campus.business.controller.web;

import com.oddfar.campus.business.domain.entity.SearchHistoryEntity;
import com.oddfar.campus.business.domain.entity.SearchHotEntity;
import com.oddfar.campus.business.domain.vo.ContentVo;
import com.oddfar.campus.business.service.SearchService;
import com.oddfar.campus.common.annotation.Anonymous;
import com.oddfar.campus.common.domain.PageResult;
import com.oddfar.campus.common.domain.R;
import com.oddfar.campus.framework.web.service.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 搜索控制器
 *
 * @author zhiyuan
 */
@RestController
@RequestMapping("/campus/search")
public class SearchController {

    @Resource
    private SearchService searchService;

    @Autowired
    private TokenService tokenService;

    /**
     * 搜索内容
     */
    @Anonymous
    @GetMapping("/content")
    public R<PageResult<ContentVo>> searchContent(
            @RequestParam String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        // 记录搜索行为
        Long userId = tokenService.getUserId();
        if (userId != null) {
            searchService.recordSearch(userId, keyword);
        }

        PageResult<ContentVo> result = searchService.searchContent(keyword, categoryId, pageNum, pageSize);
        return R.ok(result);
    }

    /**
     * 获取搜索建议
     */
    @Anonymous
    @GetMapping("/suggestions")
    public R<List<String>> getSuggestions(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "10") Integer limit) {

        List<String> suggestions = searchService.getSuggestions(keyword, limit);
        return R.ok(suggestions);
    }

    /**
     * 获取用户搜索历史
     */
    @GetMapping("/history")
    public R<List<SearchHistoryEntity>> getUserHistory(
            @RequestParam(defaultValue = "10") Integer limit) {

        Long userId = tokenService.getUserId();
        List<SearchHistoryEntity> history = searchService.getUserHistory(userId, limit);
        return R.ok(history);
    }

    /**
     * 删除用户搜索历史
     */
    @DeleteMapping("/history")
    public R<Void> deleteUserHistory() {
        Long userId = tokenService.getUserId();
        searchService.deleteUserHistory(userId);
        return R.ok();
    }

    /**
     * 删除单条搜索历史
     */
    @DeleteMapping("/history/{historyId}")
    public R<Void> deleteHistory(@PathVariable Long historyId) {
        Long userId = tokenService.getUserId();
        searchService.deleteHistory(userId, historyId);
        return R.ok();
    }

    /**
     * 获取热门搜索
     */
    @Anonymous
    @GetMapping("/hot")
    public R<List<SearchHotEntity>> getHotSearch(
            @RequestParam(defaultValue = "10") Integer limit) {

        List<SearchHotEntity> hotList = searchService.getHotSearch(limit);
        return R.ok(hotList);
    }
}
