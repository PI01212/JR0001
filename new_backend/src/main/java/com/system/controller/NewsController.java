// com.system.controller.NewsController
package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.NewsDTO.*;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.NewsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/news")
@Validated
public class NewsController {

    @Autowired
    private NewsService newsService;

    @PostMapping("/getList")
    @RequireAuth
    public ResponseResult getList(@RequestHeader("Authorization") String authHeader,
                                  @RequestBody NewsListDTO listDTO) {
        try {
            return newsService.getNewsList(listDTO);
        } catch (Exception e) {
            log.error("获取新闻列表出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @PostMapping("/add")
    @RequireAuth
    public ResponseResult add(@RequestHeader("Authorization") String authHeader,
                              @RequestBody @Validated NewsAddDTO addDTO) {
        try {
            return newsService.addNews(addDTO);
        } catch (Exception e) {
            log.error("新增新闻出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @PatchMapping("/update")
    @RequireAuth
    public ResponseResult update(@RequestHeader("Authorization") String authHeader,
                                 @RequestBody NewsUpdateDTO updateDTO) {
        try {
            return newsService.updateNews(updateDTO);
        } catch (Exception e) {
            log.error("更新新闻出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @DeleteMapping("/delete")
    @RequireAuth
    public ResponseResult delete(@RequestHeader("Authorization") String authHeader,
                                 @RequestBody List<Long> ids) {
        try {
            return newsService.deleteNews(ids);
        } catch (Exception e) {
            log.error("删除新闻出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
}