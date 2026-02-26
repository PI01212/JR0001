// com.system.service.NewsService
package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.NewsDTO.NewsAddDTO;
import com.system.dto.NewsDTO.NewsListDTO;
import com.system.dto.NewsDTO.NewsUpdateDTO;
import com.system.entity.News;
import com.system.entity.ResponseResult;

import java.util.List;

public interface NewsService extends IService<News> {
    ResponseResult getNewsList(NewsListDTO newsListDTO);
    ResponseResult addNews(NewsAddDTO newsAddDTO);
    ResponseResult updateNews(NewsUpdateDTO newsUpdateDTO);
    ResponseResult deleteNews(List<Long> ids);
}