package com.shanyangcode.infinitechat.authenticationservice.service.impl;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shanyangcode.infinitechat.authenticationservice.constants.user.ErrorEnum;
import com.shanyangcode.infinitechat.authenticationservice.constants.user.Register;
import com.shanyangcode.infinitechat.authenticationservice.constants.verifyCode.VerifyCodeKeyStrategy;
import com.shanyangcode.infinitechat.authenticationservice.data.user.login.LoginCodeRequest;
import com.shanyangcode.infinitechat.authenticationservice.data.user.login.LoginCodeResponse;
import com.shanyangcode.infinitechat.authenticationservice.data.user.login.LoginRequest;
import com.shanyangcode.infinitechat.authenticationservice.data.user.login.LoginResponse;
import com.shanyangcode.infinitechat.authenticationservice.data.user.register.RegisterRequest;
import com.shanyangcode.infinitechat.authenticationservice.data.user.register.RegisterResponse;
import com.shanyangcode.infinitechat.authenticationservice.data.user.updateAvatar.UpdateAvatarRequest;
import com.shanyangcode.infinitechat.authenticationservice.data.user.updateAvatar.UpdateAvatarResponse;
import com.shanyangcode.infinitechat.authenticationservice.exception.CodeException;
import com.shanyangcode.infinitechat.authenticationservice.exception.DataBaseException;
import com.shanyangcode.infinitechat.authenticationservice.exception.LoginException;
import com.shanyangcode.infinitechat.authenticationservice.exception.UserException;
import com.shanyangcode.infinitechat.authenticationservice.mapper.UserBalanceMapper;
import com.shanyangcode.infinitechat.authenticationservice.mapper.UserMapper;
import com.shanyangcode.infinitechat.authenticationservice.model.User;
import com.shanyangcode.infinitechat.authenticationservice.model.UserBalance;
import com.shanyangcode.infinitechat.authenticationservice.service.UserService;
import com.shanyangcode.infinitechat.authenticationservice.utils.NickNameGenerateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static com.shanyangcode.infinitechat.authenticationservice.constants.user.ErrorEnum.LOGIN_PASSWORD_ERROR;
import static com.shanyangcode.infinitechat.authenticationservice.constants.user.ErrorEnum.LOGIN_USER_NOT_EXIST;

/**
 * @author 雒勇涛
 * @description 针对表【user(用户表)】的数据库操作Service实现
 * @createDate 2025-07-25 10:25:44
 */
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private static final PasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private UserBalanceMapper userBalanceMapper;


    /**
     * 用户注册方法
     */
    @Override
    public RegisterResponse register(RegisterRequest registerRequest) {

        String phone = registerRequest.getPhone();
        String password = registerRequest.getPassword();

        //1.首先查询该手机号是否已经存在
        boolean isRegister = this.isRegister(phone);
        log.info("{}", isRegister);
        if (isRegister) {
            throw new UserException(ErrorEnum.REGISTER_ERROR);
        }


        //拼接key   register：code：135*****
        //获取redis中register：code：135*****对应的value
        String redisCode = redisTemplate.opsForValue().get(Register.REGISTER_CODE + phone);
        if (redisCode == null || !redisCode.equals(registerRequest.getCode())) {
            throw new CodeException(ErrorEnum.Code_ERROR);
        }
        //相等的话就存数据库
        //雪花算法生成唯一ID
        Snowflake snowflake = IdUtil.getSnowflake(1, 1);
        String encryptedPassword = PASSWORD_ENCODER.encode(password);
        User user = new User()
                .setUserId(snowflake.nextId())
                .setPassword(encryptedPassword)
                .setPhone(phone)
                .setUserName(NickNameGenerateUtil.generateNickName());

        boolean saveResult = this.save(user);
        if (!saveResult) {
            throw new DataBaseException("数据库异常:注册失败！");
        }
        UserBalance userBalance = new UserBalance().setUserId(user.getUserId())
                .setBalance(BigDecimal.valueOf(1000))
                .setUpdatedAt(LocalDateTime.now());
        int insert = userBalanceMapper.insert(userBalance);
        if (insert <= 0) {
            throw new DataBaseException("数据库异常，创建用户账户信息错误");
        }
        return new RegisterResponse().setPhone(phone);
    }

    @Override
    public LoginResponse loginByPassword(LoginRequest loginRequest) {

        String phone = loginRequest.getPhone();


        //判斷用戶是否存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone);
        User user = this.getOne(queryWrapper, true);

        if (user == null) {
            throw new UserException("用户不存在", LOGIN_USER_NOT_EXIST.getCode());
        }

        if (!matchesPasswordAndUpgrade(user, loginRequest.getPassword())) {
            throw new UserException(LOGIN_PASSWORD_ERROR.getMessage(), LOGIN_PASSWORD_ERROR.getCode());
        }

        LoginResponse loginResponse = new LoginResponse();
        BeanUtils.copyProperties(user, loginResponse);

        StpUtil.login(user.getUserId());
        String token = StpUtil.getTokenValue();
        loginResponse.setToken(token);

        return loginResponse;

    }

    @Override
    public LoginCodeResponse loginByVerifyCode(LoginCodeRequest loginCodeRequest) {
        String phone = loginCodeRequest.getPhone();
        String redisCode = redisTemplate.opsForValue().get(VerifyCodeKeyStrategy.LOGIN.getVerifyCode() + phone);
        if (redisCode == null || !redisCode.equals(loginCodeRequest.getCode())) {
            throw new CodeException(ErrorEnum.Code_ERROR);
        }

        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone);
        User user = this.getOnly(queryWrapper, true);
        if (user == null) {
            throw new LoginException(LOGIN_USER_NOT_EXIST.getMessage(), LOGIN_USER_NOT_EXIST.getCode());
        }

        LoginCodeResponse loginCodeResponse = new LoginCodeResponse();
        BeanUtils.copyProperties(user, loginCodeResponse);

        StpUtil.login(user.getUserId());
        String token = StpUtil.getTokenValue();
        loginCodeResponse.setToken(token);


        return loginCodeResponse;

    }

    @Override
    public UpdateAvatarResponse updateAvatar(String id, UpdateAvatarRequest request) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", Long.valueOf(id));
        User user = this.getOnly(queryWrapper, true);
        if (user == null) {
            throw new UserException(ErrorEnum.SYSTEM_ERROR);
        }

        user.setAvatar(request.avatarUrl);

        boolean isUpdate = this.updateById(user);

        if (!isUpdate) {
            throw new UserException(ErrorEnum.UPDATE_AVATAR_ERROR);
        }


        UpdateAvatarResponse updateAvatarResponse = new UpdateAvatarResponse();
        BeanUtils.copyProperties(user, updateAvatarResponse);

        return updateAvatarResponse;
    }


    //手机号是否已经注册
    private boolean isRegister(String phone) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone);
        //返回查询到的数量
        long count = this.count(queryWrapper);

        //2.查询到记录，说明该手机号已经存在
        return count > 0;
    }

    /**
     * 新密码使用 BCrypt。旧的 MD5 用户首次成功登录后自动升级，避免已有账号失效。
     */
    private boolean matchesPasswordAndUpgrade(User user, String rawPassword) {
        String storedPassword = user.getPassword();
        if (storedPassword == null) {
            return false;
        }

        if (storedPassword.startsWith("$2a$")
                || storedPassword.startsWith("$2b$")
                || storedPassword.startsWith("$2y$")) {
            return PASSWORD_ENCODER.matches(rawPassword, storedPassword);
        }

        String legacyPassword = DigestUtils.md5DigestAsHex(rawPassword.getBytes());
        if (!storedPassword.equals(legacyPassword)) {
            return false;
        }

        user.setPassword(PASSWORD_ENCODER.encode(rawPassword));
        if (!this.updateById(user)) {
            log.warn("用户 {} 的密码摘要升级为 BCrypt 失败，将在下次登录时重试", user.getUserId());
        }
        return true;
    }

}




