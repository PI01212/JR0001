package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.ReplyDTO.ReplyAddDTO;
import com.system.entity.Reply;
import com.system.entity.ResponseResult;

public interface ReplyService extends IService<Reply> {
    ResponseResult getRepliesByPost(Long postId);
    ResponseResult addReply(ReplyAddDTO dto);
}