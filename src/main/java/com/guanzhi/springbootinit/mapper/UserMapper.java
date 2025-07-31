package com.guanzhi.springbootinit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.guanzhi.springbootinit.model.entity.User;

import java.util.List;
import java.util.Map;

/**
 * 用户数据库操作
 *
 * @author 观止study
 * @from https://blog.csdn.net/m0_66570338/article/details/132145086
 */
public interface UserMapper extends BaseMapper<User> {
    List<User> getMyFriends(Map<String, Object> params);

}




