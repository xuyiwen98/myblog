package com.example.microblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.microblog.entity.PostImage;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PostImageMapper extends BaseMapper<PostImage> {

    @Select("SELECT * FROM post_image WHERE post_id = #{postId} ORDER BY sort_order ASC")
    List<PostImage> selectByPostId(Long postId);

    @Select("SELECT COALESCE(MAX(sort_order), -1) FROM post_image WHERE post_id = #{postId}")
    int selectMaxSortOrder(Long postId);

    @Delete("DELETE FROM post_image WHERE post_id = #{postId}")
    int deleteByPostId(Long postId);

    @Delete("DELETE FROM post_image")
    int deleteAll();
}
