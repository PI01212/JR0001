package com.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.ReplyDTO.ReplyAddDTO;
import com.system.entity.Reply;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.ReplyMapper;
import com.system.service.ReplyService;
import com.system.utils.BeanCopyUtils;
import com.system.vo.ReplyVo.ReplyVoList;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class ReplyServiceImpl extends ServiceImpl<ReplyMapper, Reply> implements ReplyService {

    @Override
    public ResponseResult getRepliesByPost(Long postId) {
        LambdaQueryWrapper<Reply> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Reply::getPostId, postId)
                .orderByAsc(Reply::getCreatedTime);

        List<Reply> replies = this.list(queryWrapper);
        List<ReplyVoList> voList = BeanCopyUtils.copyBeanList(replies, ReplyVoList.class);
        return ResponseResult.okResult(voList);
    }

    @Override
    public ResponseResult addReply(ReplyAddDTO dto) {
        Reply reply = new Reply();
        reply.setPostId(dto.getPostId());
        reply.setStudentId(dto.getStudentId());
        reply.setContent(dto.getContent());
        reply.setCreatedTime(new Date());
        reply.setUpdatedTime(new Date());

        boolean saved = this.save(reply);
        return saved ? ResponseResult.okResult("回答成功") : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }
}