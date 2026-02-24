// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.front.login;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.hutool.jwt.JWT;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import sparkshop.common.constant.SparkShopConstant;
import sparkshop.common.enums.YesNoEnum;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.user.User;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.helper.FrontUserHelper;
import sparkshop.service.intefaces.front.login.ILoginService;
import sparkshop.service.mapper.user.UserMapper;
import sparkshop.service.validate.front.login.BindPhoneNumberValidate;
import sparkshop.service.validate.front.login.LoginByAccountValidate;
import sparkshop.service.validate.front.login.LoginBySmsValidate;
import sparkshop.service.validate.front.login.LoginByWechatValidate;
import sparkshop.service.validate.front.login.UserRegValidate;
import sparkshop.service.vo.front.login.FrontLoginReturnVo;
import sparkshop.service.vo.front.user.UserSimpleDataVo;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class LoginServiceImpl implements ILoginService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ConfigHelper configHelper;

    @Autowired
    private FrontUserHelper frontUserHelper;

    @Override
    public FrontLoginReturnVo loginByAccount(LoginByAccountValidate validate) {

        // 查询用户信息
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", validate.getPhone());
        User userInfo = userMapper.selectOne(queryWrapper);

        if (userInfo == null) {
            throw new BusinessException("用户名密码错误");
        }

        // 检查用户状态
        if (userInfo.getStatus().equals(YesNoEnum.NO.getCode())) {
            throw new BusinessException("该账号已经禁用");
        }

        // 验证密码
        String md5Pwd = ToolUtils.makePassword(validate.getPassword(), "");
        if (!md5Pwd.equals(userInfo.getPassword())) {
            throw new BusinessException("用户名密码错误");
        }

        return finalLoginReturn(userInfo);
    }

    /**
     * 验证码登录
     * @param validate LoginBySmsValidate
     * @return FrontLoginReturnVo
     */
    @Override
    public FrontLoginReturnVo loginBySms(LoginBySmsValidate validate) {

        // 验证码是否正确
        String redisKey = "sms_code:" + validate.getType() + ":" + validate.getPhone();
        String code = (String) redisTemplate.opsForValue().get(redisKey);

        if (code == null) {
            throw new BusinessException("验证码失效");
        }

        if (!code.equals(validate.getCode())) {
            throw new BusinessException("验证码不正确");
        }

        // 查询用户信息
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", validate.getPhone());
        User userInfo = userMapper.selectOne(queryWrapper);

        if (userInfo == null) {
            throw new BusinessException("用户名密码错误");
        }

        // 检查用户状态
        if (userInfo.getStatus().equals(YesNoEnum.NO.getCode())) {
            throw new BusinessException("该账号已经禁用");
        }

        return finalLoginReturn(userInfo);
    }

    /**
     * 最终的token封装
     * @param userInfo User
     * @return FrontLoginReturnVo
     */
    private FrontLoginReturnVo finalLoginReturn(User userInfo) {
        // 生成JWT令牌
        String token = JWT.create()
                .setPayload("id", userInfo.getId())
                .setPayload("nickname", userInfo.getNickname())
                .setPayload("avatar", userInfo.getAvatar())
                .setKey(SparkShopConstant.CommonData.passwordSalt.getBytes())
                .sign();

        // 构建返回数据
        FrontLoginReturnVo result = new FrontLoginReturnVo();
        result.setToken(token);

        UserSimpleDataVo userSimpleDataVo = new UserSimpleDataVo();
        userSimpleDataVo.setId(userInfo.getId());
        userSimpleDataVo.setNickname(userInfo.getNickname());
        userSimpleDataVo.setPhone(userInfo.getPhone());
        userSimpleDataVo.setAvatar(userInfo.getAvatar());
        result.setUserInfo(userSimpleDataVo);

        return result;
    }

    /**
     * 微信授权登录
     * @param validate LoginByWechatValidate
     * @return FrontLoginReturnVo
     */
    @Override
    public FrontLoginReturnVo loginByWechat(LoginByWechatValidate validate) {

        String loginCode = validate.getLoginCode();
        String avatar = "{\"type\":\"local\",\"path\":\"images/20251111/avatar.png\"}";

        // 获取微信小程序配置
        Map<String, String> miniappConfig = configHelper.get("miniapp");
        if (miniappConfig == null || miniappConfig.isEmpty()) {
            throw new BusinessException("微信小程序配置不存在");
        }

        String appId = miniappConfig.get("miniapp_app_id");
        String appSecret = miniappConfig.get("miniapp_app_secret");
        
        if (StrUtil.isEmpty(appId) || StrUtil.isEmpty(appSecret)) {
            throw new BusinessException("微信小程序配置错误");
        }

        // 调用微信API获取openid
        String url = "https://api.weixin.qq.com/sns/jscode2session";
        Map<String, Object> params = new HashMap<>();
        params.put("appid", appId);
        params.put("secret", appSecret);
        params.put("js_code", loginCode);
        params.put("grant_type", "authorization_code");

        try {
            HttpResponse response = HttpRequest.get(url)
                    .form(params)
                    .execute();
            
            if (!response.isOk()) {
                throw new BusinessException("微信授权失败");
            }

            JSONObject result = JSONUtil.parseObj(response.body());
            
            if (result.containsKey("errcode")) {
                throw new BusinessException("微信授权失败: " + result.getStr("errmsg"));
            }

            String openid = result.getStr("openid");
            if (StrUtil.isEmpty(openid)) {
                throw new BusinessException("获取微信openid失败");
            }

            // 查询用户是否存在
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("open_id", openid);
            User userInfo = userMapper.selectOne(queryWrapper);

            if (userInfo == null) {
                // 用户不存在，创建新用户
                String phone = "";
                String nickName = "微信用户" + System.currentTimeMillis() % 100000;
                
                User newUser = new User();
                newUser.setCode(ToolUtils.makeToken());
                newUser.setSourceId(2); // 微信小程序
                newUser.setOpenId(openid);
                newUser.setNickname(nickName);
                newUser.setPhone(phone);
                newUser.setAvatar(avatar);
                newUser.setPassword(ToolUtils.makePassword("123456", ""));
                newUser.setRegisterTime(LocalDateTime.now());
                newUser.setCreateTime(LocalDateTime.now());
                newUser.setStatus(YesNoEnum.YES.getCode());
                
                int insertResult = userMapper.insert(newUser);
                if (insertResult <= 0) {
                    throw new BusinessException("用户注册失败");
                }

                // 查询新创建的用户信息
                userInfo = userMapper.selectOne(queryWrapper);
            }

            // 检查用户状态
            if (userInfo.getStatus().equals(YesNoEnum.NO.getCode())) {
                throw new BusinessException("该账号已经禁用");
            }

            return finalLoginReturn(userInfo);
            
        } catch (Exception e) {
            throw new BusinessException("微信授权登录失败: " + e.getMessage());
        }
    }

    /**
     * 绑定手机号
     * @param validate BindPhoneNumberValidate
     */
    @Override
    public void bindPhoneNumber(BindPhoneNumberValidate validate) {
        String code = validate.getCode();

        // 获取微信小程序配置
        Map<String, String> miniappConfig = configHelper.get("miniapp");
        if (miniappConfig == null || miniappConfig.isEmpty()) {
            throw new BusinessException("微信小程序配置不存在");
        }

        String appId = miniappConfig.get("miniapp_app_id");
        String appSecret = miniappConfig.get("miniapp_app_secret");

        if (StrUtil.isEmpty(appId) || StrUtil.isEmpty(appSecret)) {
            throw new BusinessException("微信小程序配置错误");
        }

        // 获取微信手机号
        Map<String, Object> phoneResult = getPhoneNumberFromWx(code, appId, appSecret);
        if (!phoneResult.containsKey("phone_info")) {
            throw new BusinessException("获取微信手机号失败");
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> phoneInfo = (Map<String, Object>) phoneResult.get("phone_info");
        String phone = (String) phoneInfo.get("phoneNumber");

        if (StrUtil.isEmpty(phone)) {
            throw new BusinessException("获取微信手机号失败");
        }

        // 获取当前登录用户信息
        UserSimpleDataVo currentUser = frontUserHelper.getUserInfo();
        if (currentUser == null) {
            throw new BusinessException("用户未登录");
        }

        // 更新用户手机号
        User user = userMapper.selectById(currentUser.getId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        user.setPhone(phone);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }

    /**
     * 从微信获取手机号
     * @param code 微信返回的code
     * @param appId 小程序appId
     * @param appSecret 小程序appSecret
     * @return Map<String, Object>
     */
    private Map<String, Object> getPhoneNumberFromWx(String code, String appId, String appSecret) {

        // 获取access_token
        String tokenUrl = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=" + appId + "&secret=" + appSecret;
        HttpResponse tokenResponse = HttpRequest.get(tokenUrl).execute();

        if (!tokenResponse.isOk()) {
            throw new BusinessException("获取微信access_token失败");
        }

        JSONObject tokenResult = JSONUtil.parseObj(tokenResponse.body());

        if (tokenResult.containsKey("errcode")) {
            throw new BusinessException("获取微信access_token失败: " + tokenResult.getStr("errmsg"));
        }

        String accessToken = tokenResult.getStr("access_token");
        if (StrUtil.isEmpty(accessToken)) {
            throw new BusinessException("获取微信access_token失败");
        }

        // 获取手机号
        String phoneUrl = "https://api.weixin.qq.com/wxa/business/getuserphonenumber?access_token=" + accessToken;

        Map<String, Object> params = new HashMap<>();
        params.put("code", code);

        HttpResponse phoneResponse = HttpRequest.post(phoneUrl)
                .header("Content-Type", "application/json")
                .body(JSONUtil.toJsonStr(params))
                .execute();

        if (!phoneResponse.isOk()) {
            throw new BusinessException("获取微信手机号失败");
        }

        JSONObject phoneResult = JSONUtil.parseObj(phoneResponse.body());

        if (phoneResult.containsKey("errcode") && !"0".equals(phoneResult.getStr("errcode"))) {
            throw new BusinessException("获取微信手机号失败: " + phoneResult.getStr("errmsg"));
        }

        return phoneResult;
    }

    /**
     * 用户注册
     * @param validate UserRegValidate
     * @return FrontLoginReturnVo
     */
    @Override
    public FrontLoginReturnVo userReg(UserRegValidate validate) {
        // 验证码是否正确
        String redisKey = "sms_code:" + validate.getType() + ":" + validate.getPhone();
        String code = (String) redisTemplate.opsForValue().get(redisKey);

        if (code == null) {
            throw new BusinessException("验证码失效");
        }

        if (!code.equals(validate.getCode())) {
            throw new BusinessException("验证码不正确");
        }

        // 清除验证码
        redisTemplate.delete(redisKey);

        // 检查手机号是否已注册
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", validate.getPhone());
        User existUser = userMapper.selectOne(queryWrapper);

        if (existUser != null) {
            throw new BusinessException("该手机号已经注册，请直接登录");
        }

        // 获取基础配置
        String defaultAvatar = "{\"type\":\"local\",\"path\":\"images/20251111/avatar.png\"}";

        // 创建新用户
        User newUser = new User();
        newUser.setCode(IdUtil.simpleUUID());
        newUser.setSourceId(4); // 手机注册
        newUser.setNickname(validate.getPhone());
        newUser.setPhone(validate.getPhone());
        newUser.setAvatar(defaultAvatar);
        newUser.setPassword(ToolUtils.makePassword(validate.getPassword(), ""));
        newUser.setRegisterTime(LocalDateTime.now());
        newUser.setCreateTime(LocalDateTime.now());
        newUser.setStatus(YesNoEnum.YES.getCode());

        // 处理推广人ID
        if (validate.getSpId() != null && !validate.getSpId().isEmpty()) {
            newUser.setParentSpreadId(Integer.parseInt(validate.getSpId()));
        }

        int insertResult = userMapper.insert(newUser);
        if (insertResult <= 0) {
            throw new BusinessException("注册失败");
        }

        // 查询新创建的用户信息
        User userInfo = userMapper.selectOne(queryWrapper);

        return finalLoginReturn(userInfo);
    }
}