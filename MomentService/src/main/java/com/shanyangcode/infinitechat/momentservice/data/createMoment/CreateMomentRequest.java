package com.shanyangcode.infinitechat.momentservice.data.createMoment;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @ClassName CreateMomentRequest
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/1 10:05
 */
@Data
@Accessors(chain = true)
public class CreateMomentRequest {
    private String userId;
    private String text;
    private List<String> medialUrl;
}
