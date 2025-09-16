package com.shanyangcode.infinitechat.momentservice.controller;

import com.shanyangcode.infinitechat.momentservice.common.Result;
import com.shanyangcode.infinitechat.momentservice.data.createComment.CreateCommentRequest;
import com.shanyangcode.infinitechat.momentservice.data.createComment.CreateCommentResponse;
import com.shanyangcode.infinitechat.momentservice.data.createComment.MomentCommentDTO;
import com.shanyangcode.infinitechat.momentservice.data.createLike.CreateLikeRequest;
import com.shanyangcode.infinitechat.momentservice.data.createLike.CreateLikeResponse;
import com.shanyangcode.infinitechat.momentservice.data.createMoment.CreateMomentRequest;
import com.shanyangcode.infinitechat.momentservice.data.createMoment.CreateMomentResponse;
import com.shanyangcode.infinitechat.momentservice.data.deleteComment.DeleteCommentRequest;
import com.shanyangcode.infinitechat.momentservice.data.deleteComment.DeleteCommentResponse;
import com.shanyangcode.infinitechat.momentservice.data.deleteLike.DeleteLikeRequest;
import com.shanyangcode.infinitechat.momentservice.data.deleteLike.DeleteLikeResponse;
import com.shanyangcode.infinitechat.momentservice.data.deleteMoment.DeleteMomentRequest;
import com.shanyangcode.infinitechat.momentservice.data.deleteMoment.DeleteMomentResponse;
import com.shanyangcode.infinitechat.momentservice.data.getMomentList.GetMomentListRequest;
import com.shanyangcode.infinitechat.momentservice.data.getMomentList.GetMomentListResponse;
import com.shanyangcode.infinitechat.momentservice.service.MomentCommentService;
import com.shanyangcode.infinitechat.momentservice.service.MomentLikeService;
import com.shanyangcode.infinitechat.momentservice.service.MomentService;
import com.shanyangcode.infinitechat.momentservice.service.serviceImpl.MomentLikeServiceImpl;
import com.shanyangcode.infinitechat.momentservice.service.serviceImpl.MomentServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.zip.DataFormatException;

/**
 * @ClassName MomentController
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/1 10:03
 */
@Slf4j
@RestController
@RequestMapping("api/v1/moment")
@RequiredArgsConstructor
public class MomentController {
    @Autowired
    private MomentService momentService;

    @Autowired
    private MomentLikeService momentLikeService;

    @Autowired
    private MomentCommentService momentCommentService;


    @PostMapping("createMoment")
    public Result<?> createMoment(@Valid @RequestBody CreateMomentRequest createMomentRequest) throws Exception {
        CreateMomentResponse createMomentResponseResult = momentService.createMoment(createMomentRequest);
        return Result.OK(createMomentResponseResult);
    }

    @PostMapping("like/{momentId}")
    public Result<CreateLikeResponse> likeMoment(@PathVariable Long momentId, @Valid @RequestBody CreateLikeRequest request) throws Exception {
        CreateLikeResponse createLikeResponse = momentLikeService.likeMomentResponse(momentId, request);
        return Result.OK(createLikeResponse);
    }

    @PostMapping("comment/{momentId}")
    public Result<CreateCommentResponse> commentMoment(@PathVariable Long momentId, @Valid @RequestBody MomentCommentDTO momentCommentDTO) throws Exception {
        CreateCommentRequest createCommentRequest = new CreateCommentRequest();
        createCommentRequest.setMomentId(momentId);
        createCommentRequest.setMomentCommentDTO(momentCommentDTO);

        CreateCommentResponse comment = momentCommentService.createMomentComment(createCommentRequest);

        return Result.OK(comment);
    }


    @DeleteMapping("/{momentId}")
    public Result<DeleteMomentResponse> deleteMoment(@Valid @ModelAttribute DeleteMomentRequest request) {
        DeleteMomentResponse deleteMomentResponse = momentService.deleteMoment(request);
        return Result.OK(deleteMomentResponse);
    }


    @DeleteMapping("like/{momentId}")
    public Result<DeleteLikeResponse> deleteLikeMoment(@Valid @ModelAttribute DeleteLikeRequest deleteLikeRequest) {
        DeleteLikeResponse deleteLikeResponse = momentLikeService.deleteMomentLikeResponse(deleteLikeRequest);
        return Result.OK(deleteLikeResponse);
    }


    @DeleteMapping("comment/{momentId}")
    public Result<DeleteCommentResponse> deleteMomentComment(@Valid @ModelAttribute DeleteCommentRequest deleteCommentRequest) {
        DeleteCommentResponse deleteCommentResponse = momentCommentService.deleteComment(deleteCommentRequest);
        return Result.OK(deleteCommentResponse);
    }


    @GetMapping("list/{userId}")
    public Result<GetMomentListResponse> getMomentList(@Valid @ModelAttribute GetMomentListRequest request) {
        GetMomentListResponse response = momentService.getMomentList(request);
        return Result.OK(response);
    }


}
