package com.shanyangcode.infinitechat.contactservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.shanyangcode.infinitechat.contactservice.constants.FriendServiceConstants;
import com.shanyangcode.infinitechat.contactservice.data.searchUser.SearchUserRequest;
import com.shanyangcode.infinitechat.contactservice.data.searchUser.SearchUserResponse;
import com.shanyangcode.infinitechat.contactservice.exception.ServiceException;
import com.shanyangcode.infinitechat.contactservice.exception.UserException;
import com.shanyangcode.infinitechat.contactservice.mapper.UserSessionMapper;
import com.shanyangcode.infinitechat.contactservice.model.Friend;
import com.shanyangcode.infinitechat.contactservice.model.User;
import com.shanyangcode.infinitechat.contactservice.model.UserSession;
import com.shanyangcode.infinitechat.contactservice.service.ContactService;
import com.shanyangcode.infinitechat.contactservice.service.FriendService;
import com.shanyangcode.infinitechat.contactservice.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @ClassName ContactServiceImpl
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/9 20:49
 */
@Service
public class ContactServiceImpl implements ContactService {

    @Autowired
    private UserService userService;
    @Autowired
    private FriendService friendService;
    @Autowired
    private UserSessionMapper userSessionMapper;

    @Override
    public SearchUserResponse searchUser(SearchUserRequest request) {
        String phone = request.getPhone();
        Long userUuid = request.getUserUuid();
        QueryWrapper<User> userQueryWrapper = new QueryWrapper<>();
        userQueryWrapper.eq("phone", request.getPhone());

        User user = userService.getOne(userQueryWrapper);
        if (user == null) {
            throw new UserException(FriendServiceConstants.FRIEND_NOT_EXIST);
        }

        validateUser(user);

        SearchUserResponse response = new SearchUserResponse()
                .setUserUuid(String.valueOf(user.getUserId()))
                .setNickname(user.getUserName())
                .setAvatar(user.getAvatar())
                .setEmail(user.getEmail())
                .setPhone(user.getPhone())
                .setSignature(user.getSignature())
                .setGender(user.getGender());

        //userUuid:查询好友的那个人的id    user.getUserId()查到的人的id
        populateSessionId(userUuid, user.getUserId(), response);
        populateFriendStatus(userUuid, user.getUserId(), response);

        return response;
    }

    private void populateFriendStatus(Long userUuid, Long friendId, SearchUserResponse response) {
        QueryWrapper<Friend> friendQueryWrapper = new QueryWrapper<>();
        friendQueryWrapper.eq("user_id", userUuid)
                .eq("friend_id", friendId);
        Friend friend = friendService.getOne(friendQueryWrapper);
        if (friend != null) {
            response.setStatus(friend.getStatus());
        } else {
            response.setStatus(FriendServiceConstants.FRIEND_STATUS_NON_FRIEND);
        }
    }

    private void populateSessionId(Long userUuid, Long friendId, SearchUserResponse response) {
        Long commonSingleChatSessionId = userSessionMapper.findCommonSingleChatSessionId(userUuid, friendId);
        if (commonSingleChatSessionId!=null){
            response.setSessionId(String.valueOf(commonSingleChatSessionId));
        }else {
            response.setSessionId(null);
        }
    }

    private void validateUser(User friendUser) {
        switch (friendUser.getStatus()) {
            case FriendServiceConstants.USER_STATUS_BANNED:
                throw new ServiceException(FriendServiceConstants.USER_BANNED);
            case FriendServiceConstants.USER_STATUS_DELETED:
                throw new ServiceException(FriendServiceConstants.USER_DELETED);
            default:
                break;
        }
    }


}
