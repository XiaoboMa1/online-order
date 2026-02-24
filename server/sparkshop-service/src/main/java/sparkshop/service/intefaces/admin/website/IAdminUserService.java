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
import sparkshop.service.validate.admin.website.AdminUserValidate;
import sparkshop.service.vo.admin.website.AdminUserVo;
import sparkshop.service.vo.common.ComQueryVo;

public interface IAdminUserService {

    /**
     * 获取管理员列表
     * @param queryVo ComQueryVo
     * @return PageResult<AdminUserVo>
     */
    PageResult<AdminUserVo> getAdminUserList(ComQueryVo queryVo);

    /**
     * 添加管理员
     * @param validate AddAdminUserValidate
     */
    void addAdminUser(AdminUserValidate validate);

    /**
     * 编辑管理员
     * @param validate EditAdminUserValidate
     */
    void editAdminUser(AdminUserValidate validate);

    /**
     * 删除管理员
     * @param id Integer
     */
    void delAdminUser(Integer id);
}
