// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.front.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.user.User;
import sparkshop.service.entity.user.UserLevel;
import sparkshop.service.entity.order.Order;
import sparkshop.service.entity.order.OrderRefund;
import sparkshop.service.entity.coupon.CouponReceiveLog;
import sparkshop.service.helper.FrontUserHelper;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.helper.ImagesHelper;
import sparkshop.service.intefaces.front.user.IFrontUserService;
import sparkshop.service.intefaces.front.user.IUserCollectService;
import sparkshop.service.mapper.user.UserMapper;
import sparkshop.service.mapper.user.UserLevelMapper;
import sparkshop.service.mapper.order.OrderMapper;
import sparkshop.service.mapper.order.OrderRefundMapper;
import sparkshop.service.mapper.coupon.CouponReceiveLogMapper;
import sparkshop.service.vo.front.user.UserSimpleDataVo;
import sparkshop.service.vo.front.user.UserBaseInfoResponseVo;
import sparkshop.service.vo.front.user.UserInfoResponseVo;
import sparkshop.service.vo.front.user.UserUpdateInfoRequestVo;
import sparkshop.service.vo.front.user.UserUpdateInfoResponseVo;
import sparkshop.service.vo.front.user.UserChangePhoneRequestVo;
import sparkshop.service.vo.front.user.UserChangePasswordRequestVo;

import java.util.Map;

/**
 * 用户服务实现
 */
@Service
public class FrontUserServiceImpl implements IFrontUserService {

    @Autowired
    private FrontUserHelper frontUserHelper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserLevelMapper userLevelMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderRefundMapper orderRefundMapper;

    @Autowired
    private CouponReceiveLogMapper couponReceiveLogMapper;

    @Autowired
    private ConfigHelper configHelper;

    @Autowired
    private IUserCollectService userCollectService;

    @Autowired
    private ImagesHelper imagesHelper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 获取用户基础信息
     * @return 用户基础信息
     */
    @Override
    public UserBaseInfoResponseVo getUserBaseInfo() {
        // 获取当前登录用户信息
        UserSimpleDataVo currentUser = frontUserHelper.getUserInfo();
        if (currentUser == null) {
            throw new BusinessException("无法获取用户信息");
        }

        // 查询用户详细信息
        User userInfo = userMapper.selectById(currentUser.getId());
        if (userInfo == null) {
            throw new BusinessException(404, "用户信息不存在");
        }

        // 创建响应对象
        UserBaseInfoResponseVo responseVo = new UserBaseInfoResponseVo();

        // 设置用户信息
        UserBaseInfoResponseVo.UserInfoVo userInfoVo = new UserBaseInfoResponseVo.UserInfoVo();
        BeanUtils.copyProperties(userInfo, userInfoVo);
        Map<String, String> storeDomain = configHelper.getStoreUrlMap();
        userInfoVo.setAvatar(imagesHelper.getGoodsLogoStr(userInfoVo.getAvatar(), storeDomain));
        responseVo.setUserInfo(userInfoVo);

        // 设置配置信息
        UserBaseInfoResponseVo.ConfigVo configVo = new UserBaseInfoResponseVo.ConfigVo();

        // 会员等级折扣配置
        Map<String, String> vipConf = configHelper.get("shop_user_level");
        configVo.setUserVip("1".equals(vipConf.get("user_level_open")) ? 1 : 0);

        // 优惠券配置
        Map<String, String> couponConf = configHelper.get("coupon");
        configVo.setCoupon(couponConf.containsKey("status") && "2".equals(couponConf.get("status")) ? 1 : 0);

        // 积分配置
        configVo.setIntegral(0);
        responseVo.setConfig(configVo);

        // 设置等级信息
        UserBaseInfoResponseVo.LevelInfoVo levelInfoVo = new UserBaseInfoResponseVo.LevelInfoVo();
        if (userInfo.getVipLevel() == 0) {
            levelInfoVo.setLevel(0);
            // 查询下一等级经验值
            LambdaQueryWrapper<UserLevel> levelWrapper = new LambdaQueryWrapper<>();
            levelWrapper.eq(UserLevel::getStatus, 1)
                    .orderByAsc(UserLevel::getLevel)
                    .last("LIMIT 1");
            UserLevel nextLevel = userLevelMapper.selectOne(levelWrapper);
            levelInfoVo.setNextExperience(nextLevel != null ? nextLevel.getExperience() : 0);
        } else {
            UserLevel userLevel = userLevelMapper.selectById(userInfo.getVipLevel());
            if (userLevel != null) {
                BeanUtils.copyProperties(userLevel, levelInfoVo);

                // 查询下一等级经验值
                LambdaQueryWrapper<UserLevel> nextLevelWrapper = new LambdaQueryWrapper<>();
                nextLevelWrapper.eq(UserLevel::getStatus, 1)
                        .gt(UserLevel::getLevel, userLevel.getLevel())
                        .orderByAsc(UserLevel::getLevel)
                        .last("LIMIT 1");
                UserLevel nextLevel = userLevelMapper.selectOne(nextLevelWrapper);
                levelInfoVo.setNextExperience(nextLevel != null ? nextLevel.getExperience() : userLevel.getExperience());
            }
        }
        responseVo.setLevelInfo(levelInfoVo);

        // 设置订单栏统计
        UserBaseInfoResponseVo.OrderBarVo orderBarVo = new UserBaseInfoResponseVo.OrderBarVo();

        // 待支付订单数
        LambdaQueryWrapper<Order> unPaidWrapper = new LambdaQueryWrapper<>();
        unPaidWrapper.eq(Order::getUserId, userInfo.getId())
                .eq(Order::getStatus, 2)
                .eq(Order::getIsDel, 1)
                .eq(Order::getUserDel, 1)
                .ge(Order::getPid, 0);
        orderBarVo.setUnPaid(orderMapper.selectCount(unPaidWrapper).intValue());

        // 待发货订单数
        LambdaQueryWrapper<Order> unExpressWrapper = new LambdaQueryWrapper<>();
        unExpressWrapper.eq(Order::getUserId, userInfo.getId())
                .eq(Order::getStatus, 3)
                .eq(Order::getIsDel, 1)
                .eq(Order::getUserDel, 1)
                .ge(Order::getPid, 0);
        orderBarVo.setUnExpress(orderMapper.selectCount(unExpressWrapper).intValue());

        // 待收货订单数
        LambdaQueryWrapper<Order> unReceiveWrapper = new LambdaQueryWrapper<>();
        unReceiveWrapper.eq(Order::getUserId, userInfo.getId())
                .eq(Order::getStatus, 4)
                .eq(Order::getIsDel, 1)
                .eq(Order::getUserDel, 1)
                .ge(Order::getPid, 0);
        orderBarVo.setUnReceive(orderMapper.selectCount(unReceiveWrapper).intValue());

        // 待评价订单数
        LambdaQueryWrapper<Order> unAppraiseWrapper = new LambdaQueryWrapper<>();
        unAppraiseWrapper.eq(Order::getUserId, userInfo.getId())
                .eq(Order::getStatus, 6)
                .eq(Order::getUserComments, 1)
                .eq(Order::getIsDel, 1)
                .eq(Order::getUserDel, 1)
                .ge(Order::getPid, 0);
        orderBarVo.setUnAppraise(orderMapper.selectCount(unAppraiseWrapper).intValue());

        // 退款订单数
        LambdaQueryWrapper<OrderRefund> refundWrapper = new LambdaQueryWrapper<>();
        refundWrapper.eq(OrderRefund::getUserId, userInfo.getId())
                .eq(OrderRefund::getStatus, 1);
        orderBarVo.setRefund(orderRefundMapper.selectCount(refundWrapper).intValue());

        responseVo.setOrderBar(orderBarVo);

        // 设置用户收藏数量
        if (configVo.getIntegral() == 0) {
            // 通过 UserCollectService 获取用户收藏数量
            responseVo.setUserCollection(userCollectService.getUserCollectionCount(userInfo.getId()));
        } else {
            responseVo.setUserCollection(0);
        }

        // 设置订单数量
        if (configVo.getCoupon() == 0) {
            LambdaQueryWrapper<Order> orderNumWrapper = new LambdaQueryWrapper<>();
            orderNumWrapper.in(Order::getStatus, java.util.Arrays.asList(3, 4, 5, 6))
                    .eq(Order::getUserId, userInfo.getId())
                    .eq(Order::getIsDel, 1)
                    .eq(Order::getUserDel, 1)
                    .ge(Order::getPid, 0);
            responseVo.setOrderNum(orderMapper.selectCount(orderNumWrapper).intValue());
        } else {
            responseVo.setOrderNum(0);
        }

        // 设置版本号
        responseVo.setVersion("1.0.0");

        // 设置用户优惠券数量
        LambdaQueryWrapper<CouponReceiveLog> couponWrapper = new LambdaQueryWrapper<>();
        couponWrapper.eq(CouponReceiveLog::getUserId, userInfo.getId())
                .eq(CouponReceiveLog::getStatus, 1);
        userInfoVo.setCouponNum(couponReceiveLogMapper.selectCount(couponWrapper).intValue());

        // 是否是分销员
        java.util.Map<String, String> agentConfig = configHelper.get("agent");
        if ("2".equals(agentConfig.get("agent_type"))) {
            userInfoVo.setIsAgent(1);
        }

        return responseVo;
    }

    /**
     * 获取用户信息
     * @return 用户信息
     */
    @Override
    public UserInfoResponseVo getUserInfo() {
        // 获取当前登录用户信息
        UserSimpleDataVo currentUser = frontUserHelper.getUserInfo();
        // 查询用户详细信息
        User userInfo = userMapper.selectById(currentUser.getId());
        if (userInfo == null) {
            throw new BusinessException(404, "用户信息不存在");
        }

        // 创建响应对象
        UserInfoResponseVo responseVo = new UserInfoResponseVo();

        // 设置用户信息
        UserInfoResponseVo.UserInfoVo userInfoVo = new UserInfoResponseVo.UserInfoVo();
        BeanUtils.copyProperties(userInfo, userInfoVo);
        Map<String, String> storeDomain = configHelper.getStoreUrlMap();
        userInfoVo.setShowAvatar(imagesHelper.getGoodsLogoStr(userInfoVo.getAvatar(), storeDomain));
        responseVo.setUserInfo(userInfoVo);

        // 设置版本号
        responseVo.setVersion("1.0.0");

        return responseVo;
    }

    /**
     * 更新用户信息
     * @param request 更新用户信息请求
     */
    @Override
    public void updateInfo(UserUpdateInfoRequestVo request) {
        // 获取当前登录用户信息
        UserSimpleDataVo currentUser = frontUserHelper.getUserInfo();
        // 查询用户详细信息
        User userInfo = userMapper.selectById(currentUser.getId());
        if (userInfo == null) {
            throw new BusinessException("用户信息不存在");
        }

        // 更新用户信息
        User updateUserData = new User();
        updateUserData.setId(userInfo.getId());
        updateUserData.setAvatar(request.getAvatar());
        updateUserData.setNickname(request.getNickname());
        updateUserData.setUpdateTime(java.time.LocalDateTime.now());
        userMapper.updateById(updateUserData);
    }

    /**
     * 修改手机号
     * @param request 修改手机号请求
     */
    @Override
    public void changePhone(UserChangePhoneRequestVo request) {
        // 获取当前登录用户信息
        UserSimpleDataVo currentUser = frontUserHelper.getUserInfo();
        // 查询用户详细信息
        User userInfo = userMapper.selectById(currentUser.getId());
        if (userInfo == null) {
            throw new BusinessException("用户信息不存在");
        }

        // 验证原手机号是否匹配
        if (!request.getOldPhone().equals(userInfo.getPhone())) {
            throw new BusinessException("原手机号不匹配");
        }

        // 验证新手机号是否已被其他用户使用
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", request.getNewPhone());
        queryWrapper.ne("id", userInfo.getId());
        User existUser = userMapper.selectOne(queryWrapper);
        if (existUser != null) {
            throw new BusinessException("新手机号已被使用");
        }

        // 验证码是否正确
        String redisKey = "sms_code:" + request.getType() + ":" + request.getNewPhone();
        String code = (String) redisTemplate.opsForValue().get(redisKey);

        if (code == null) {
            throw new BusinessException("验证码失效");
        }

        if (!code.equals(request.getCode())) {
            throw new BusinessException("验证码不正确");
        }

        // 更新用户手机号
        User updateUserData = new User();
        updateUserData.setId(userInfo.getId());
        updateUserData.setPhone(request.getNewPhone());
        updateUserData.setUpdateTime(java.time.LocalDateTime.now());
        userMapper.updateById(updateUserData);

        // 删除已使用的验证码
        redisTemplate.delete(redisKey);
    }

    /**
     * 修改密码
     * @param request 修改密码请求
     */
    @Override
    public void changePassword(UserChangePasswordRequestVo request) {
        // 获取当前登录用户信息
        UserSimpleDataVo currentUser = frontUserHelper.getUserInfo();
        // 查询用户详细信息
        User userInfo = userMapper.selectById(currentUser.getId());
        if (userInfo == null) {
            throw new BusinessException("用户信息不存在");
        }

        // 验证新密码和确认密码是否一致
        if (!request.getNewPwd().equals(request.getRePwd())) {
            throw new BusinessException("两次输入密码不一致");
        }

        // 验证旧密码是否正确
        String oldPassword = ToolUtils.makePassword(request.getOldPwd(), "");
        if (!oldPassword.equals(userInfo.getPassword())) {
            throw new BusinessException("旧密码错误");
        }

        // 更新用户密码
        User updateUserData = new User();
        updateUserData.setId(userInfo.getId());
        updateUserData.setPassword(ToolUtils.makePassword(request.getNewPwd(), ""));
        updateUserData.setUpdateTime(java.time.LocalDateTime.now());
        userMapper.updateById(updateUserData);
    }
}