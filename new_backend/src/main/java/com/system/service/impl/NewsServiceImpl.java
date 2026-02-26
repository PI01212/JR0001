// com.system.service.impl.NewsServiceImpl
package com.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.NewsDTO.*;
import com.system.entity.News;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.NewsMapper;
import com.system.service.NewsService;
import com.system.utils.BeanCopyUtils;
import com.system.vo.NewsVO.NewsVoList;
import com.system.vo.PageVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class NewsServiceImpl extends ServiceImpl<NewsMapper, News> implements NewsService {

    @Override
    public ResponseResult getNewsList(NewsListDTO newsListDTO) {
        Integer pageNum = newsListDTO.getPageNum() != null ? newsListDTO.getPageNum() : 1;
        Integer pageSize = newsListDTO.getPageSize() != null ? newsListDTO.getPageSize() : 10;
        Page<News> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<News> queryWrapper = new LambdaQueryWrapper<>();
        NewsFilterForm filter = newsListDTO.getFilterForm();
        if (StringUtils.hasText(filter.getTitle())) {
            queryWrapper.like(News::getTitle, filter.getTitle().trim());
        }
        queryWrapper.orderByDesc(News::getCreatedTime);

        this.page(page, queryWrapper);

        List<NewsVoList> voList = BeanCopyUtils.copyBeanList(page.getRecords(), NewsVoList.class);
        return ResponseResult.okResult(new PageVo(voList, page.getTotal()));
    }

    @Override
    public ResponseResult addNews(NewsAddDTO dto) {
        News news = new News();
        news.setTitle(dto.getTitle());
        news.setContent(dto.getContent());
        news.setImageUrl(dto.getImageUrl());
        news.setCreatedTime(new Date());
        news.setUpdatedTime(new Date());

        boolean saved = this.save(news);
        return saved ? ResponseResult.okResult("新闻发布成功") : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }

    @Override
    public ResponseResult updateNews(NewsUpdateDTO dto) {
        News existing = this.getById(dto.getId());
        if (existing == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }

        existing.setTitle(dto.getTitle());
        existing.setContent(dto.getContent());
        existing.setImageUrl(dto.getImageUrl());
        existing.setUpdatedTime(new Date());

        boolean updated = this.updateById(existing);
        return updated ? ResponseResult.okResult("新闻更新成功") : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }

    @Override
    public ResponseResult deleteNews(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }
        boolean removed = this.removeByIds(ids);
        return removed ? ResponseResult.okResult("删除成功") : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }
}