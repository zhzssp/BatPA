package com.zhzssp.BatPA.mapper;

import com.zhzssp.BatPA.entity.User;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserMapper {
    List<User> queryByConditions(Map<String,Object> conditions);
}

