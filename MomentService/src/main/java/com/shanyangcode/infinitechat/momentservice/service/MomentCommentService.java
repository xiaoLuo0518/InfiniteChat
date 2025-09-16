package com.shanyangcode.infinitechat.momentservice.service;

import com.shanyangcode.infinitechat.momentservice.data.createComment.CreateCommentRequest;
import com.shanyangcode.infinitechat.momentservice.data.createComment.CreateCommentResponse;
import com.shanyangcode.infinitechat.momentservice.data.deleteComment.DeleteCommentRequest;
import com.shanyangcode.infinitechat.momentservice.data.deleteComment.DeleteCommentResponse;
import com.shanyangcode.infinitechat.momentservice.model.MomentComment;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.zip.DataFormatException;

/**
* @author 雒勇涛
* @description 针对表【moment_comment(朋友圈评论)】的数据库操作Service
* @createDate 2025-09-07 20:17:28
*/
public interface MomentCommentService extends IService<MomentComment> {
    CreateCommentResponse createMomentComment(CreateCommentRequest createCommentRequest) throws Exception;



    //删除评论
    DeleteCommentResponse deleteComment(DeleteCommentRequest deleteCommentRequest);

}
