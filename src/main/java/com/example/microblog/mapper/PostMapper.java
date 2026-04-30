package com.example.microblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.microblog.entity.Post;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PostMapper extends BaseMapper<Post> {
}
