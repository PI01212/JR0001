package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.PostDTO.PostAddDTO;
import com.system.dto.PostDTO.PostListDTO;
import com.system.dto.PostDTO.PostUpdateDTO;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.PostService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/posts")
@Validated
public class PostController {

    @Autowired
    private PostService postService;

    @PostMapping("/list")
    @RequireAuth
    public ResponseResult getPostList(@RequestHeader("Authorization") String authHeader,
                                      @RequestBody PostListDTO listDTO) {
        try {
            return postService.getPostList(listDTO);
        } catch (Exception e) {
            log.error("获取树洞列表出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @PostMapping("/add")
    @RequireAuth
    public ResponseResult addPost(@RequestHeader("Authorization") String authHeader,
                                  @RequestBody @Validated PostAddDTO addDTO) {
        try {
            return postService.addPost(addDTO);
        } catch (Exception e) {
            log.error("发布树洞问题出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @PatchMapping("/update")
    @RequireAuth
    public ResponseResult updatePost(@RequestHeader("Authorization") String authHeader,
                                     @RequestBody PostUpdateDTO updateDTO) {
        try {
            return postService.updatePost(updateDTO);
        } catch (Exception e) {
            log.error("更新树洞问题出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @DeleteMapping("/delete")
    @RequireAuth
    public ResponseResult deletePost(@RequestHeader("Authorization") String authHeader,
                                     @RequestBody List<Long> ids) {
        try {
            return postService.deletePost(ids);
        } catch (Exception e) {
            log.error("删除树洞问题出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
}