package com.shanyangcode.infinitechat.momentservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shanyangcode.infinitechat.momentservice.common.Result;
import com.shanyangcode.infinitechat.momentservice.data.createLike.CreateLikeRequest;
import com.shanyangcode.infinitechat.momentservice.data.createLike.CreateLikeResponse;
import com.shanyangcode.infinitechat.momentservice.data.createMoment.CreateMomentRequest;
import com.shanyangcode.infinitechat.momentservice.data.createMoment.CreateMomentResponse;
import com.shanyangcode.infinitechat.momentservice.data.deleteComment.DeleteCommentRequest;
import com.shanyangcode.infinitechat.momentservice.data.deleteComment.DeleteCommentResponse;
import com.shanyangcode.infinitechat.momentservice.data.deleteMoment.DeleteMomentRequest;
import com.shanyangcode.infinitechat.momentservice.data.deleteMoment.DeleteMomentResponse;
import com.shanyangcode.infinitechat.momentservice.data.getMomentList.GetMomentListRequest;
import com.shanyangcode.infinitechat.momentservice.data.getMomentList.GetMomentListResponse;
import com.shanyangcode.infinitechat.momentservice.model.Moment;

import javax.validation.Valid;

public interface MomentService extends IService<Moment> {
    CreateMomentResponse createMoment(CreateMomentRequest createMomentRequest) throws Exception;

    Long getMomentOwnerId(Long momentId);

    DeleteMomentResponse deleteMoment(DeleteMomentRequest deleteMomentRequest);

    GetMomentListResponse getMomentList(@Valid GetMomentListRequest request);
}
