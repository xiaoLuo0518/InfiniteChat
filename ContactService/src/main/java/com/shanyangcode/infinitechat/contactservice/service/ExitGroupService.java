package com.shanyangcode.infinitechat.contactservice.service;

/**
 * @ClassName ExitGroupService
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/14 11:01
 */

import com.shanyangcode.infinitechat.contactservice.data.exitGroup.ExitGroupRequest;
import com.shanyangcode.infinitechat.contactservice.data.exitGroup.ExitGroupResponse;

/**
 * 退出群聊服务接口
 */
public interface ExitGroupService {
    ExitGroupResponse exitGroup(ExitGroupRequest request);
}