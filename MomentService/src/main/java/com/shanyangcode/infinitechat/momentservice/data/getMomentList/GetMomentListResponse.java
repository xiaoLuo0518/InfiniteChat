package com.shanyangcode.infinitechat.momentservice.data.getMomentList;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @ClassName GetMomentListResponse
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/9 09:39
 */
@Data
@Accessors(chain = true)
public class GetMomentListResponse {
    private List<Long> deleteLike;

    private List<Long> deleteComment;

    private List<Long> deleteMoment;

    private List<MomentLikeVO> createLike;

    private List<MomentCommentVO> createComment;

    private List<MomentVO> createMoment;
}