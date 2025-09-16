package com.shanyangcode.infinitechat.offlinedatastoreservice.model;

/**
 * @ClassName UserSession
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/15 21:03
 */

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName user_session
 */
@TableName(value = "user_session")
@Data
@Accessors(chain = true)
public class UserSession implements Serializable {

    /**
     * id
     */
    @TableId
    private Long id;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 会话id
     */
    private Long sessionId;

    /**
     * 角色。1群主，2管理员，3普通用户
     */
    private Integer role;

    /**
     * 状态。1 正常，2 删除
     */
    private Integer status;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改时间
     */
    private Date updatedAt;



    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
