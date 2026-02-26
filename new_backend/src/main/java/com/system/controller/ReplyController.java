package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.ReplyDTO.ReplyAddDTO;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.ReplyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/replies")
@Validated
public class ReplyController {

    @Autowired
    private ReplyService replyService;

    // 根据 postId 获取所有回答
    @GetMapping("/list/{postId}")
    @RequireAuth
    public ResponseResult getRepliesByPost(@RequestHeader("Authorization") String authHeader,
                                           @PathVariable Long postId) {
        try {
            return replyService.getRepliesByPost(postId);
        } catch (Exception e) {
            log.error("获取回答列表出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @PostMapping("/add")
    @RequireAuth
    public ResponseResult addReply(@RequestHeader("Authorization") String authHeader,
                                   @RequestBody @Validated ReplyAddDTO addDTO) {
        try {
            return replyService.addReply(addDTO);
        } catch (Exception e) {
            log.error("添加回答出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
}