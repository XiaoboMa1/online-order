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

import sparkshop.service.validate.admin.website.AdminNodeValidate;
import sparkshop.service.vo.admin.system.SystemMenuVo;

import java.util.List;

public interface IAdminNodeService {

    /**
     * 获取菜单节点
     * @return List<AdminNodeVo>
     */
    List<SystemMenuVo> getAdminNodeList();

    /**
     * 添加菜单节点
     * @param validate AddAdminNodeValidate
     */
    void addAdminNode(AdminNodeValidate validate);

    /**
     * 编辑菜单节点
     * @param validate AddAdminNodeValidate
     */
    void editAdminNode(AdminNodeValidate validate);

    /**
     * 删除菜单节点
     * @param id Integer
     */
    void delAdminNode(Integer id);
}
