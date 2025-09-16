package com.shanyangcode.infinitechat.momentservice.mapper;

import com.shanyangcode.infinitechat.momentservice.model.Moment;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
* @author 雒勇涛
* @description 针对表【moment(朋友圈)】的数据库操作Mapper
* @createDate 2025-09-01 10:30:53
* @Entity com.shanyangcode.infinitechat.momentservice.model.Moment
*/
@Mapper
public interface MomentMapper extends BaseMapper<Moment> {

}




