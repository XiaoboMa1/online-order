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
import sparkshop.service.validate.admin.user.UserLevelAddValidate;
import sparkshop.service.validate.admin.user.UserLevelEditValidate;
import sparkshop.service.vo.admin.user.UserLevelVo;
import sparkshop.service.vo.common.ComQueryVo;

public interface IUserLevelService {

    /**
     * 用户等级列表
     * @param queryVo ComQueryVo
     * @return PageResult<UserLevelVo>
     */
    PageResult<UserLevelVo> getUserLevelList(ComQueryVo queryVo);

    /**
     * 添加用户等级
     * @param validate UserLevelAddValidate
     */
    void addUserLevel(UserLevelAddValidate validate);

    /**
     * 编辑用户等级
     * @param validate UserLevelEditValidate
     */
    void editUserLevel(UserLevelEditValidate validate);

    /**
     * 删除用户等级
     * @param id Integer
     */
    void delUserLevel(Integer id);
}
