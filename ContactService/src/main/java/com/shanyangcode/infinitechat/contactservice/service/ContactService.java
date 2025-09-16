package com.shanyangcode.infinitechat.contactservice.service;

import com.shanyangcode.infinitechat.contactservice.data.searchUser.SearchUserRequest;
import com.shanyangcode.infinitechat.contactservice.data.searchUser.SearchUserResponse;

public interface ContactService {
    SearchUserResponse searchUser(SearchUserRequest searchUserRequest);
}
