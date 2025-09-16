package com.shanyangcode.infinitechat.contactservice.controller;

import com.shanyangcode.infinitechat.contactservice.common.Result;
import com.shanyangcode.infinitechat.contactservice.data.addFriend.AddFriendRequest;
import com.shanyangcode.infinitechat.contactservice.data.addFriend.AddFriendResponse;
import com.shanyangcode.infinitechat.contactservice.data.blockFriend.BlockFriendRequest;
import com.shanyangcode.infinitechat.contactservice.data.blockFriend.BlockFriendResponse;
import com.shanyangcode.infinitechat.contactservice.data.createGroup.CreateGroupRequest;
import com.shanyangcode.infinitechat.contactservice.data.createGroup.CreateGroupResponse;
import com.shanyangcode.infinitechat.contactservice.data.deleteFriend.DeleteFriendRequest;
import com.shanyangcode.infinitechat.contactservice.data.deleteFriend.DeleteFriendResponse;
import com.shanyangcode.infinitechat.contactservice.data.exitGroup.ExitGroupRequest;
import com.shanyangcode.infinitechat.contactservice.data.exitGroup.ExitGroupResponse;
import com.shanyangcode.infinitechat.contactservice.data.friendDetail.FriendDetailRequest;
import com.shanyangcode.infinitechat.contactservice.data.friendDetail.FriendDetailResponse;
import com.shanyangcode.infinitechat.contactservice.data.getApply.ApplyListRequest;
import com.shanyangcode.infinitechat.contactservice.data.getApply.ApplyListResponse;
import com.shanyangcode.infinitechat.contactservice.data.getGroupDetail.GetGroupDetailRequest;
import com.shanyangcode.infinitechat.contactservice.data.getGroupDetail.GetGroupDetailResponse;
import com.shanyangcode.infinitechat.contactservice.data.inviteGroup.InviteGroupRequest;
import com.shanyangcode.infinitechat.contactservice.data.inviteGroup.InviteGroupResponse;
import com.shanyangcode.infinitechat.contactservice.data.kickGroup.KickGroupMembersRequest;
import com.shanyangcode.infinitechat.contactservice.data.kickGroup.KickGroupMembersResponse;
import com.shanyangcode.infinitechat.contactservice.data.modifyApply.ModifyApplyRequest;
import com.shanyangcode.infinitechat.contactservice.data.modifyApply.ModifyApplyResponse;
import com.shanyangcode.infinitechat.contactservice.data.searchUser.SearchUserRequest;
import com.shanyangcode.infinitechat.contactservice.data.searchUser.SearchUserResponse;
import com.shanyangcode.infinitechat.contactservice.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 * @ClassName ContactController
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/9 20:14
 */
@RestController
@RequestMapping("api/v1/contact")
public class ContactController {

    @Autowired
    private ContactService contactService;

    @Autowired
    private ApplyFriendService applyFriendService;

    @Autowired
    private FriendService friendService;

    @Autowired
    private SessionService sessionService;

    @Autowired
    private GroupService groupService;

    @Autowired
    private KickGroupService kickGroupService;

    @Autowired
    private ExitGroupService exitGroupService;

    /**
     * 搜索用户
     * @param userUuid
     * @param phone
     * @return
     */
    @GetMapping("/{userUuid}/user")
    public Result<SearchUserResponse> searchUser(@Valid @PathVariable Long userUuid, @RequestParam(required = false) String phone) {
        SearchUserRequest request = new SearchUserRequest();
        request.setUserUuid(userUuid);
        request.setPhone(phone);

        SearchUserResponse searchUserResponse = contactService.searchUser(request);

        return Result.OK(searchUserResponse);
    }


    //添加好友
    @PostMapping("/{userUuid}/addFriend/{receiveUserUuid}")
    public Result<AddFriendResponse> addFriend(
            @NotNull(message = "发起人不能为空") @PathVariable("userUuid") String userUuid,
            @NotNull(message = "接受者不能为空") @PathVariable("receiveUserUuid") String receiveUserUuid,
            @RequestBody AddFriendRequest request) throws Exception {

        AddFriendResponse response = applyFriendService.addFriend(userUuid, receiveUserUuid, request);
        return Result.OK(response);
    }


    //获取好友申请列表
    @GetMapping("/{userUuid}/apply")
    public Result<ApplyListResponse> getApplyList(@PathVariable Long userUuid, @Valid @ModelAttribute ApplyListRequest applyListRequest) {
        applyListRequest.setUserUuid(userUuid);
        ApplyListResponse applyList = applyFriendService.getApplyList(applyListRequest);
        return Result.OK(applyList);
    }


    //删除好友
    @DeleteMapping("/{userUuid}/deleteFriend/{receiverId}")
    public Result<DeleteFriendResponse> deleteFriend(@PathVariable Long userUuid, @PathVariable Long receiverId) {
        DeleteFriendRequest request = new DeleteFriendRequest().setUserUuid(userUuid).setReceiveUserUuid(receiverId);
        DeleteFriendResponse deleteFriendResponse = friendService.deleteFriend(request);
        return Result.OK(deleteFriendResponse);
    }

    //拉黑好友
    @PostMapping("/{userUuid}/blockFriend/{receiverId}")
    public Result<BlockFriendResponse> blockFriend(@PathVariable Long userUuid, @PathVariable Long receiverId) {
        BlockFriendRequest request = new BlockFriendRequest().setUserUuid(userUuid).setReceiveUserUuid(receiverId);
        BlockFriendResponse blockFriendResponse = friendService.blockFriend(request);
        return Result.OK(blockFriendResponse);
    }


    //处理好友申请
    @PostMapping("/modifyapply")
    public Result<ModifyApplyResponse> modifyFriendApplicationStatus(@RequestBody ModifyApplyRequest modifyApplyRequest) throws Exception {
        ModifyApplyResponse response = applyFriendService.modifyApply(modifyApplyRequest);
        return Result.OK(response);
    }


    //获取好友信息详情
    @GetMapping("/{userUuid}/friend/{friendUuid}")
    public Result<FriendDetailResponse> getFriendDetail(@Valid @ModelAttribute FriendDetailRequest request) {
        FriendDetailResponse response = friendService.getFriendDetails(request);
        return Result.OK(response);
    }

    //创建群聊
    @PostMapping("/groups")
    public Result<CreateGroupResponse> createGroup(@Valid @RequestBody CreateGroupRequest request) {
        CreateGroupResponse response = sessionService.createGroup(request);
        return Result.OK(response);
    }

    //邀请好友进入群聊
    @PostMapping("/groups/invite")
    public Result<InviteGroupResponse> inviteGroup(@Valid @RequestBody InviteGroupRequest request) {
        InviteGroupResponse response = groupService.inviteGroup(request);
        return Result.OK(response);
    }

    //踢出群聊
    @PostMapping("/group/kick")
    public Result<KickGroupMembersResponse> kickGroupMembers(@Valid @RequestBody KickGroupMembersRequest request) {
        KickGroupMembersResponse response = kickGroupService.kickGroupMembers(request);

        return Result.OK(response);
    }


    //获取群聊用户信息
    @GetMapping("/group/getGroupDetail")
    public Result<GetGroupDetailResponse> getGroupDetail(@Valid @RequestBody GetGroupDetailRequest request) {
        GetGroupDetailResponse response = groupService.getGroupDetail(request);
        return Result.OK(response);
    }


    @PostMapping("/group/exit")
    public Result<ExitGroupResponse> exitGroup(@RequestBody ExitGroupRequest groupExitRequest) {
        ExitGroupResponse response = exitGroupService.exitGroup(groupExitRequest);
        return Result.OK(response);
    }



}
