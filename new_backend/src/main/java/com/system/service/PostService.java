package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.PostDTO.PostAddDTO;
import com.system.dto.PostDTO.PostListDTO;
import com.system.dto.PostDTO.PostUpdateDTO;
import com.system.entity.Post;
import com.system.entity.ResponseResult;

import java.util.List;

public interface PostService extends IService<Post> {
    ResponseResult getPostList(PostListDTO listDTO);
    ResponseResult addPost(PostAddDTO dto);
    ResponseResult updatePost(PostUpdateDTO dto);
    ResponseResult deletePost(List<Long> ids);
}