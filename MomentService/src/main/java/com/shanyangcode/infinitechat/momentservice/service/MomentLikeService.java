package com.shanyangcode.infinitechat.momentservice.service;

import com.shanyangcode.infinitechat.momentservice.common.Result;
import com.shanyangcode.infinitechat.momentservice.data.createLike.CreateLikeRequest;
import com.shanyangcode.infinitechat.momentservice.data.createLike.CreateLikeResponse;
import com.shanyangcode.infinitechat.momentservice.data.deleteLike.DeleteLikeRequest;
import com.shanyangcode.infinitechat.momentservice.data.deleteLike.DeleteLikeResponse;
import com.shanyangcode.infinitechat.momentservice.data.deleteMoment.DeleteMomentRequest;
import com.shanyangcode.infinitechat.momentservice.data.deleteMoment.DeleteMomentResponse;
import com.shanyangcode.infinitechat.momentservice.model.MomentLike;
import com.baomidou.mybatisplus.extension.service.IService;

import javax.validation.Valid;

/**
* @author 雒勇涛
* @description 针对表【moment_like(朋友圈点赞)】的数据库操作Service
* @createDate 2025-09-04 10:51:22
*/
public interface MomentLikeService extends IService<MomentLike> {
    CreateLikeResponse likeMomentResponse(Long momentId, CreateLikeRequest request) throws Exception;
    Long createLike(Long momentId, Long userId);



    //删除一条点赞
    DeleteLikeResponse deleteMomentLikeResponse(DeleteLikeRequest deleteLikeRequest);

}
