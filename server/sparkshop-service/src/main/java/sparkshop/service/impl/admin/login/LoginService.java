// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.admin.login;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.CircleCaptcha;
import cn.hutool.json.JSONUtil;
import cn.hutool.jwt.JWT;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import sparkshop.common.constant.SparkShopConstant;
import sparkshop.service.entity.admin.AdminNode;
import sparkshop.service.entity.admin.AdminRole;
import sparkshop.service.entity.admin.AdminUser;
import sparkshop.common.enums.MenuEnum;
import sparkshop.common.enums.SuperAdminEnum;
import sparkshop.common.enums.YesNoEnum;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.*;
import sparkshop.service.mapper.admin.AdminRoleMapper;
import sparkshop.service.validate.admin.login.LoginValidate;
import sparkshop.service.vo.admin.login.CaptchaVo;
import sparkshop.service.vo.admin.login.LoginReturnVo;
import sparkshop.service.vo.admin.system.MetaVo;
import sparkshop.service.vo.admin.system.SystemMenuVo;
import sparkshop.service.vo.admin.system.SystemUserVo;
import sparkshop.service.mapper.admin.AdminNodeMapper;
import sparkshop.service.mapper.admin.AdminUserMapper;
import sparkshop.service.intefaces.admin.login.ILoginService;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class LoginService implements ILoginService {

    @Autowired
    private AdminUserMapper adminUserMapper;

    @Autowired
    private AdminNodeMapper adminNodeMapper;

    @Autowired
    private AdminRoleMapper adminRoleMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 处理后台登录
     * @param validate LoginValidate
     * @return LoginReturnVo
     */
    @Override
    public LoginReturnVo doLogin(LoginValidate validate) {

        String redisKey = "captcha:" + validate.getKey();
        // 验证码校验[忽略大小写]
        String captchaCode = String.valueOf(redisTemplate.opsForValue().get(redisKey)).toLowerCase();
        if (!captchaCode.toLowerCase().equals(validate.getCaptcha())) {
            throw new BusinessException("验证码错误");
        }
        redisTemplate.delete(redisKey);

        String username = validate.getUsername();
        String password = validate.getPassword();

        AdminUser sysAdmin = adminUserMapper.selectOne(Wrappers.<AdminUser>lambdaQuery()
                .eq(AdminUser::getName, username)
                .last("limit 1"));

        if (sysAdmin == null) {
            throw new BusinessException("账号密码错误");
        }

        String md5Pwd = ToolUtils.makePassword(password, sysAdmin.getSalt());
        if (!md5Pwd.equals(sysAdmin.getPassword())) {
            throw new BusinessException("账号密码错误");
        }

        // 更新登录信息
        sysAdmin.setLastLoginIp(IpUtils.getIpAddress());
        sysAdmin.setLastLoginTime(ToolUtils.nowDateTime());
        adminUserMapper.updateById(sysAdmin);

        LoginReturnVo vo = new LoginReturnVo();
        // 用户基础休息
        SystemUserVo userVo = new SystemUserVo();
        userVo.setId(sysAdmin.getId());
        userVo.setRoleId(sysAdmin.getRoleId());
        userVo.setUserName(sysAdmin.getName());

        vo.setUserInfo(userVo);
        vo.setToken(JWT.create()
                .setPayload("adminId", sysAdmin.getId())
                .setPayload("nickname", sysAdmin.getNickname())
                .setPayload("roleId", sysAdmin.getRoleId())
                .setKey(SparkShopConstant.CommonData.passwordSalt.getBytes())
                .sign());

        // 获取用户的权限菜单
        List<AdminNode> menu;
        Map<String, Integer> authMap = new HashMap<>();
        String filed = "id,pid,name,auth,path,icon,component,hidden,is_menu,sort";
        if (sysAdmin.getRoleId().equals(SuperAdminEnum.SUPER.getCode())) {
            menu = adminNodeMapper.selectList(new QueryWrapper<AdminNode>().select(filed)
                    .eq("status", YesNoEnum.YES.getCode())
                    .eq("is_menu", MenuEnum.YES.getCode())
                    .orderByDesc("sort")
            );
        } else {
            AdminRole roleInfo = adminRoleMapper.selectById(sysAdmin.getRoleId());
            menu = adminNodeMapper.selectList(new QueryWrapper<AdminNode>().select(filed)
                    .eq("status", YesNoEnum.YES.getCode())
                    .eq("is_menu", MenuEnum.YES.getCode())
                    .in("id", Arrays.stream(roleInfo.getRoleNode().split(","))
                            .map(Integer::parseInt)
                            .collect(Collectors.toList()))
                    .orderByDesc("sort")
            );
        }

        List<SystemMenuVo> childVoList = new ArrayList<>();
        for (AdminNode item : menu) {
            SystemMenuVo childVo = new SystemMenuVo();
            BeanUtils.copyProperties(item, childVo);

            MetaVo metaVo = new MetaVo();
            metaVo.setType("menu");
            metaVo.setIcon(childVo.getIcon());
            metaVo.setHidden(childVo.getHidden().equals(YesNoEnum.YES.getCode()));
            metaVo.setTitle(childVo.getName());
            childVo.setMeta(metaVo);

            childVo.setName(childVo.getName() + childVo.getPath()); // 确保名称唯一

            childVoList.add(childVo);

            authMap.put("/admin/" + item.getAuth(), 1);
        }

        // 数据拷贝
        List<SystemMenuVo> menuList = TreeTableUtil.list2TreeList(childVoList, "id", "pid", "children");
        vo.setMenu(menuList);

        redisTemplate.delete(redisKey);
        if (!sysAdmin.getRoleId().equals(SuperAdminEnum.SUPER.getCode())) {
            // 设置权限路由数据，并设置过期时间为1个月
            redisTemplate.opsForValue().set("auth:user:" + sysAdmin.getId(), JSONUtil.toJsonStr(authMap), 24 * 30, TimeUnit.HOURS);
        }

        return vo;
    }

    /**
     * 获取图形验证码
     * @return CaptchaVo
     */
    @Override
    public CaptchaVo getCaptcha() {

        // 创建一个图像验证码宽度为100，高度为48，包含4个字符，干扰线10个
        CircleCaptcha circleCaptcha = CaptchaUtil.createCircleCaptcha(100, 48, 4, 10);
        // 获取验证码的文本
        String captchaText = circleCaptcha.getCode();
        // 获取验证码图片的Base64编码
        String captchaImageBase64Data = circleCaptcha.getImageBase64Data();
        // captchaId
        String captchaId = UUID.randomUUID().toString();
        // 保存验证码文本到Redis中
        redisTemplate.opsForValue().set("captcha:" + captchaId, captchaText, 3600, TimeUnit.SECONDS);

        CaptchaVo captchaVo = new CaptchaVo();
        captchaVo.setCaptchaId(captchaId);
        captchaVo.setCaptchaImage(captchaImageBase64Data);

        return captchaVo;
    }
}
