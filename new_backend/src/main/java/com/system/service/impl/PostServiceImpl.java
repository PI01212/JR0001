package com.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.PostDTO.PostAddDTO;
import com.system.dto.PostDTO.PostListDTO;
import com.system.dto.PostDTO.PostUpdateDTO;
import com.system.entity.Post;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.PostMapper;
import com.system.service.PostService;
import com.system.utils.BeanCopyUtils;
import com.system.vo.PageVo;
import com.system.vo.PostVo.PostVoList;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements PostService {

    @Override
    public ResponseResult getPostList(PostListDTO listDTO) {
        Integer pageNum = listDTO.getPageNum() != null ? listDTO.getPageNum() : 1;
        Integer pageSize = listDTO.getPageSize() != null ? listDTO.getPageSize() : 10;
        Page<Post> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Post> queryWrapper = new LambdaQueryWrapper<>();
        var filter = listDTO.getFilterForm();
        if (StringUtils.hasText(filter.getTitle())) {
            queryWrapper.like(Post::getTitle, filter.getTitle().trim());
        }
        queryWrapper.orderByDesc(Post::getCreatedTime);

        this.page(page, queryWrapper);

        List<PostVoList> voList = BeanCopyUtils.copyBeanList(page.getRecords(), PostVoList.class);
        return ResponseResult.okResult(new PageVo(voList, page.getTotal()));
    }

    @Override
    public ResponseResult addPost(PostAddDTO dto) {
        Post post = new Post();
        post.setStudentId(dto.getStudentId());
        post.setTitle(dto.getTitle());
        post.setContent(dto.getContent());
        post.setCreatedTime(new Date());
        post.setUpdatedTime(new Date());

        boolean saved = this.save(post);
        return saved ? ResponseResult.okResult("提问发布成功") : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }

    @Override
    public ResponseResult updatePost(PostUpdateDTO dto) {
        Post existing = this.getById(dto.getPostId());
        if (existing == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }

        existing.setTitle(dto.getTitle());
        existing.setContent(dto.getContent());
        existing.setUpdatedTime(new Date());

        boolean updated = this.updateById(existing);
        return updated ? ResponseResult.okResult("提问更新成功") : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }

    @Override
    public ResponseResult deletePost(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }
        boolean removed = this.removeByIds(ids);
        return removed ? ResponseResult.okResult("删除成功") : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }

}