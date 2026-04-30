package com.example.microblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.microblog.entity.AuthToken;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AuthTokenMapper extends BaseMapper<AuthToken> {

    @Select("SELECT * FROM auth_token WHERE token = #{token}")
    AuthToken findByToken(String token);
}
