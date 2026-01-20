package com.rabbiter.association.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rabbiter.association.entity.Messages;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MessagesDao extends BaseMapper<Messages> {
}
