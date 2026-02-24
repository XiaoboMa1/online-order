// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.admin.user;

import sparkshop.common.core.PageResult;
import sparkshop.service.validate.admin.user.UserBalanceValidate;
import sparkshop.service.validate.admin.user.UserAddValidate;
import sparkshop.service.validate.admin.user.UserEditValidate;
import sparkshop.service.vo.admin.user.UserBaseDataVo;
import sparkshop.service.vo.admin.user.UserQueryVo;
import sparkshop.service.vo.admin.user.UserVo;

public interface IUserService {

    /**
     * 用户列表
     * @param queryVo UserQueryVo
     * @return PageResult<UserVo>
     */
    PageResult<UserVo> getUserList(UserQueryVo queryVo);

    /**
     * 用户基础信息
     * @return UserBaseDataVo
     */
    UserBaseDataVo getUserBase();

    /**
     * 添加用户
     * @param validate UserValidate
     */
    void addUser(UserAddValidate validate);

    /**
     * 编辑用户
     * @param validate UserEditValidate
     */
    void editUser(UserEditValidate validate);

    /**
     * 更改余额
     * @param validate UserBalanceValidate
     */
    void changeBalance(UserBalanceValidate validate);
}
