// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.front.user;

import sparkshop.service.vo.front.user.UserBaseInfoResponseVo;
import sparkshop.service.vo.front.user.UserInfoResponseVo;
import sparkshop.service.vo.front.user.UserUpdateInfoRequestVo;
import sparkshop.service.vo.front.user.UserUpdateInfoResponseVo;
import sparkshop.service.vo.front.user.UserChangePhoneRequestVo;
import sparkshop.service.vo.front.user.UserChangePasswordRequestVo;

/**
 * 用户服务接口
 */
public interface IFrontUserService {

    /**
     * 获取用户基础信息
     * @return 用户基础信息
     */
    UserBaseInfoResponseVo getUserBaseInfo();

    /**
     * 获取用户信息
     * @return 用户信息
     */
    UserInfoResponseVo getUserInfo();

    /**
     * 更新用户信息
     * @param request 更新用户信息请求
     */
    void updateInfo(UserUpdateInfoRequestVo request);

    /**
     * 修改手机号
     * @param request 修改手机号请求
     */
    void changePhone(UserChangePhoneRequestVo request);

    /**
     * 修改密码
     * @param request 修改密码请求
     */
    void changePassword(UserChangePasswordRequestVo request);
}