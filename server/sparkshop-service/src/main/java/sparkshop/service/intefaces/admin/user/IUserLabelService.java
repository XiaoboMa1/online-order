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
import sparkshop.service.validate.admin.user.UserLabelAddValidate;
import sparkshop.service.validate.admin.user.UserLabelEditValidate;
import sparkshop.service.vo.admin.user.UserLabelVo;
import sparkshop.service.vo.common.ComQueryVo;

public interface IUserLabelService {

    /**
     * 用户标签列表
     * @param queryVo ComQueryVo
     * @return PageResult<UserLabelVo>
     */
    PageResult<UserLabelVo> getUserLabelList(ComQueryVo queryVo);

    /**
     * 添加用户标签
     * @param validate UserLabelAddValidate
     */
    void addUserLabel(UserLabelAddValidate validate);

    /**
     * 编辑用户标签
     * @param validate UserLabelEditValidate
     */
    void editUserLabel(UserLabelEditValidate validate);

    /**
     * 删除用户标签
     * @param id Integer
     */
    void delUserLabel(Integer id);
}
