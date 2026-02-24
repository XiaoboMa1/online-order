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
import sparkshop.service.validate.admin.user.UserGroupAddValidate;
import sparkshop.service.validate.admin.user.UserGroupEditValidate;
import sparkshop.service.vo.admin.user.UserGroupVo;
import sparkshop.service.vo.common.ComQueryVo;

public interface IUserGroupService {

    /**
     * 用户分组列表
     * @param queryVo ComQueryVo
     * @return PageResult<UserGroupVo>
     */
    PageResult<UserGroupVo> getUserGroupList(ComQueryVo queryVo);

    /**
     * 添加用户分组
     * @param validate UserGroupValidate
     */
    void addUserGroup(UserGroupAddValidate validate);

    /**
     * 编辑用户分组
     * @param validate UserGroupEditValidate
     */
    void editUserGroup(UserGroupEditValidate validate);

    /**
     * 删除用户分组
     * @param id Integer
     */
    void delUserGroup(Integer id);
}
