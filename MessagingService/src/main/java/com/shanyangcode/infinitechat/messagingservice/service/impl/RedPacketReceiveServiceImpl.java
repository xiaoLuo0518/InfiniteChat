package com.shanyangcode.infinitechat.messagingservice.service.impl;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shanyangcode.infinitechat.messagingservice.constants.BalanceLogType;
import com.shanyangcode.infinitechat.messagingservice.constants.RedPacketConstants;
import com.shanyangcode.infinitechat.messagingservice.constants.RedPacketStatus;
import com.shanyangcode.infinitechat.messagingservice.data.receiveRedPacket.ReceiveRedPacketRequest;
import com.shanyangcode.infinitechat.messagingservice.data.receiveRedPacket.ReceiveRedPacketResponse;
import com.shanyangcode.infinitechat.messagingservice.exception.ServiceException;
import com.shanyangcode.infinitechat.messagingservice.mapper.BalanceLogMapper;
import com.shanyangcode.infinitechat.messagingservice.mapper.RedPacketMapper;
import com.shanyangcode.infinitechat.messagingservice.mapper.RedPacketReceiveMapper;
import com.shanyangcode.infinitechat.messagingservice.mapper.UserBalanceMapper;
import com.shanyangcode.infinitechat.messagingservice.model.BalanceLog;
import com.shanyangcode.infinitechat.messagingservice.model.RedPacket;
import com.shanyangcode.infinitechat.messagingservice.model.RedPacketReceive;
import com.shanyangcode.infinitechat.messagingservice.model.UserBalance;
import com.shanyangcode.infinitechat.messagingservice.service.GetRedPacketService;
import com.shanyangcode.infinitechat.messagingservice.service.RedPacketReceiveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Objects;

/**
 * @ClassName RedPacketReceiveServiceImpl
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/20 21:35
 */
@Service
public class RedPacketReceiveServiceImpl extends ServiceImpl<RedPacketMapper, RedPacket> implements RedPacketReceiveService {

    private BalanceLogMapper balanceLogMapper;
    private UserBalanceMapper userBalanceMapper;
    private final RedPacketReceiveMapper redPacketReceiveMapper;
    private final GetRedPacketService getRedPacketService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final Snowflake snowflake;

    //Redis Lua 脚本用于原子性的检查并递减红包数量
    private static final String RED_PACKET_LUA_SCRIPT = RedPacketConstants.RED_PACKET_LUA_SCRIPT.getValue();
    private static final String RED_PACKET_KEY_PREFIX = RedPacketConstants.RED_PACKET_KEY_PREFIX.getValue();
    private static final Integer CLAIMED = RedPacketStatus.CLAIMED.getStatus();


    @Autowired
    public RedPacketReceiveServiceImpl(BalanceLogMapper balanceLogMapper, UserBalanceMapper userBalanceMapper, RedPacketReceiveMapper redPacketReceiveMapper, GetRedPacketService getRedPacketService, RedisTemplate<String, Object> redisTemplate) {
        this.balanceLogMapper = balanceLogMapper;
        this.userBalanceMapper = userBalanceMapper;
        this.redPacketReceiveMapper = redPacketReceiveMapper;
        this.getRedPacketService = getRedPacketService;
        this.redisTemplate = redisTemplate;
        this.snowflake = IdUtil.getSnowflake(
                Integer.parseInt(RedPacketConstants.WORKED_ID.getValue()),
                Integer.parseInt(RedPacketConstants.DATACENTER_ID.getDateTimeFormat())
        );
    }


    @Override
    public ReceiveRedPacketResponse receiveRedPacket(ReceiveRedPacketRequest request) {
        Long packetId = request.getRedPacketId();
        Long userId = request.getUserId();

        //1.检查用户是否领取过红包
        BigDecimal amount = verifyUserHasNotReceive(packetId, userId);
        if (amount != null) {
            return new ReceiveRedPacketResponse(amount, 0);
        }

        //2.检查红包状态
        RedPacket redPacket = getRedPacketById(packetId);
        Integer status = validateRedPacketStatus(redPacket);
        if (status != 0) {
            return new ReceiveRedPacketResponse(null, status);
        }

        //3.尝试抢红包(红包可能已经被抢完了)
        Integer result = grabRedPacket(packetId);
        if (result.equals(CLAIMED)) {
            //CLAIMED 红包状态:已经抢完
            return new ReceiveRedPacketResponse(null, CLAIMED);
        }

        //4.计算领取金额
        BigDecimal receivedAmount = computeReceiveAmount(redPacket);

        //5.更新红包信息
        updateRedPacketInfo(redPacket, receivedAmount);

        //6.插入领取记录
        LocalDateTime receiveTime = logRedPacketReceive(packetId, userId, receivedAmount);

        //7.更新用户余额并记录余额变动日志
        adjustUserBalance(userId, receivedAmount);
        logBalanceChange(userId, packetId, receivedAmount);

        return new ReceiveRedPacketResponse(receivedAmount, status);
    }

    /**
     * 记录用户余额变动日志。
     * @param userId         用户ID
     * @param receivedAmount 变动金额
     * @param packetId    关联红包ID
     * @throws ServiceException 如果插入余额变动日志失败
     */
    private void logBalanceChange(Long userId, Long packetId, BigDecimal receivedAmount) {
        BalanceLog balanceLog = new BalanceLog();
        balanceLog.setBalanceLogId(snowflake.nextId())
                .setUserId(userId)
                .setAmount(receivedAmount)
                .setType(BalanceLogType.RECEIVE_RED_PACKET.getType())
                .setRelatedId(packetId)
                .setCreatedAt(LocalDateTime.now());
        int insertResult = balanceLogMapper.insert(balanceLog);
        if (insertResult != 1) {
            throw new ServiceException("记录余额变动日志失败");
        }
    }

    /**
     * 更新用户余额。
     * @param userId         用户ID
     * @param receivedAmount 领取金额
     * @throws ServiceException 如果更新用户余额失败
     */
    private void adjustUserBalance(Long userId, BigDecimal receivedAmount) {
        UserBalance userBalance = userBalanceMapper.selectById(userId);
        userBalance.setBalance(userBalance.getBalance().add(receivedAmount));
        userBalance.setUpdatedAt(LocalDateTime.now());
        int affectRow = userBalanceMapper.updateById(userBalance);
        if (affectRow != 1) {
            throw new ServiceException("更新用户余额失败");
        }
    }

    //领取记录
    private LocalDateTime logRedPacketReceive(Long packetId, Long userId, BigDecimal receivedAmount) {
        RedPacketReceive redPacketReceive = new RedPacketReceive();
        redPacketReceive.setRedPacketId(packetId)
                .setReceiverId(userId)
                .setReceivedAt(LocalDateTime.now())
                .setAmount(receivedAmount)
                .setRedPacketReceiveId(snowflake.nextId());

        int row = redPacketReceiveMapper.insert(redPacketReceive);
        if (row != 1) {
            throw new ServiceException("红包领取记录插入失败");
        }
        return redPacketReceive.getReceivedAt();
    }

    //更新红包的金额 数量 可能会更新状态
    private void updateRedPacketInfo(RedPacket redPacket, BigDecimal receivedAmount) {
        redPacket.setRemainingAmount(redPacket.getRemainingAmount().subtract(receivedAmount));
        redPacket.setRemainingCount(redPacket.getRemainingCount() - 1);
        if (redPacket.getRemainingCount() == 0) {
            redPacket.setStatus(RedPacketStatus.CLAIMED.getStatus());
            redisTemplate.delete("red_packet:count:" + redPacket.getRedPacketId());
        }
        boolean updateSuccess = this.updateById(redPacket);
        if (!updateSuccess) {
            throw new ServiceException("更新红包信息失败");
        }
    }


    private BigDecimal computeReceiveAmount(RedPacket redPacket) {
        if (Objects.equals(redPacket.getRedPacketType(), RedPacketConstants.RED_PACKET_TYPE_NORMAL.getIntValue())) {
            return calculateNormalRedPacket(redPacket);
        } else if (Objects.equals(redPacket.getRedPacketType(), RedPacketConstants.RED_PACKET_TYPE_RANDOM.getIntValue())) {
            return calculateRandomRedPacket(redPacket);
        } else {
            throw new ServiceException("未知的红包类型");
        }
    }

    //计算平均分红包 每个人得到的金额
    private BigDecimal calculateNormalRedPacket(RedPacket redPacket) {
        return redPacket.getTotalAmount()
                .divide(new BigDecimal(redPacket.getTotalCount()), RedPacketConstants.DIVIDE_SCALE.getDivideScale(), RoundingMode.DOWN);
    }

    //计算拼手气红包
    private BigDecimal calculateRandomRedPacket(RedPacket redPacket) {
        if (redPacket.getRemainingCount() == 1) {
            // 最后一个红包，领取剩余所有金额
            return redPacket.getRemainingAmount();
        } else {
            //计算可领取的最大金额  领取完要确保剩余金额够剩余红包数分  使用二倍均值法
            BigDecimal maxAmount = redPacket.getRemainingAmount()
                    .divide(new BigDecimal(redPacket.getRemainingCount()), RedPacketConstants.DIVIDE_SCALE.getDivideScale(), RoundingMode.DOWN)
                    .multiply(RedPacketConstants.RANDOM_MULTIPLIER.getBigDecimalValue());
            return generateRandomAmount(RedPacketConstants.MIN_AMOUNT.getBigDecimalValue(), maxAmount);
        }

    }

    /**
     * 生成指定范围内的随机金额。
     *二倍均值法
     * @param minAmount 最小金额
     * @param maxAmount 最大金额
     * @return BigDecimal 随机金额
     */
    private BigDecimal generateRandomAmount(BigDecimal minAmount, BigDecimal maxAmount) {
        //最大值减去最小值0.01
        BigDecimal range = maxAmount.subtract(minAmount);
        //Math.random() [0-1)随机数  保证了最大值不超过maxAmount且金额随机
        BigDecimal randomInRange = range.multiply(BigDecimal.valueOf(Math.random()));
        //保证了金额不小于0.01
        BigDecimal randomAmount = minAmount.add(randomInRange).setScale(RedPacketConstants.AMOUNT_SCALE.getDivideScale(), RoundingMode.DOWN);
        return randomAmount.compareTo(minAmount) < 0 ? maxAmount : randomAmount;
    }

    private Integer validateRedPacketStatus(RedPacket redPacket) {
        //过期的红包
        if (Objects.equals(redPacket.getStatus(), RedPacketStatus.EXPIRED.getStatus())) {
            return RedPacketStatus.EXPIRED.getStatus();
        }
        //抢完的红包
        if (redPacket.getRemainingCount() <= 0) {
            return RedPacketStatus.CLAIMED.getStatus();
        }
        return 0;
    }

    /**
     * 获取红包信息，通过ID查询红包。
     * @param packetId 红包ID
     * @return RedPacket 红包对象
     * @throws ServiceException 如果红包不存在
     */
    private RedPacket getRedPacketById(Long packetId) {
        RedPacket redPacket = this.getById(packetId);
        if (redPacket == null) {
            throw new ServiceException("红包不存在");
        }
        return redPacket;
    }

    private Integer grabRedPacket(Long packetId) {
        String redPacketCountKey = RedPacketConstants.RED_PACKET_KEY_PREFIX.getValue() + packetId;

        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();
        redisScript.setScriptText(RED_PACKET_LUA_SCRIPT);
        redisScript.setResultType(Long.class);

        try {
            Long result = redisTemplate.execute(redisScript, Collections.singletonList(redPacketCountKey));
            if (result == null) {
                throw new ServiceException("Redis 脚本执行返回 null");
            }
            return result.intValue();
        } catch (Exception e) {
            throw new ServiceException("执行 Redis Lua 脚本时出错");
        }
    }

    /**
     * 验证用户是否已领取过该红包。
     *
     * @param packetId 红包ID
     * @param userId      用户ID
     * @return 用户已领取金额
     */
    private BigDecimal verifyUserHasNotReceive(Long packetId, Long userId) {
        QueryWrapper<RedPacketReceive> queryWrapper = new QueryWrapper<>();
        //select * from redPacketReceive where red_packet_id=xxx  and userid=xxx;
        queryWrapper.eq("red_packet_id", packetId).eq("receiver_id", userId);
        RedPacketReceive redPacketReceive = redPacketReceiveMapper.selectOne(queryWrapper);
        if (redPacketReceive == null) {
            return null;
        }
        return redPacketReceive.getAmount();
    }
}
