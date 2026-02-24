// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.admin.website;

import sparkshop.common.core.PageResult;
import sparkshop.service.validate.admin.website.AdminRoleValidate;
import sparkshop.service.vo.admin.website.AdminRoleVo;
import sparkshop.service.vo.common.ComQueryVo;

public interface IAdminRoleService {

    /**
     * 管理员角色列表
     * @param queryVo ComQueryVo
     * @return PageResult<AdminRoleVo>
     */
    PageResult<AdminRoleVo> getAdminRoleList(ComQueryVo queryVo);

    /**
     * 添加管理员角色
     * @param validate AddAdminRoleValidate
     */
    void addAdminRole(AdminRoleValidate validate);

    /**
     * 编辑管理员角色
     * @param validate AddAdminRoleValidate
     */
    void editAdminRole(AdminRoleValidate validate);

    /**
     * 删除角色
     * @param roleId Integer
     */
    void delAdminRole(Integer roleId);
}
