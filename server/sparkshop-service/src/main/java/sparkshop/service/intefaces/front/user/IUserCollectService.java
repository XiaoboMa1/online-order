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

import sparkshop.common.core.PageResult;
import sparkshop.service.validate.front.user.UserCollectAddValidate;
import sparkshop.service.vo.common.ComPageVo;
import sparkshop.service.vo.front.user.UserCollectVo;
import sparkshop.service.vo.front.user.UserBaseInfoResponseVo;

/**
 * 用户收藏服务接口
 */
public interface IUserCollectService {

    /**
     * 添加/取消收藏
     * @param validate 收藏数据
     */
    void addCollect(UserCollectAddValidate validate);

    /**
     * 根据ID移除收藏
     * @param id 收藏id
     */
    void removeById(Integer id);

    /**
     * 获取用户收藏列表
     * @param pageVo 分页参数
     * @return 收藏列表
     */
    PageResult<UserCollectVo> getCollectList(ComPageVo pageVo);

    /**
     * 获取用户收藏数量
     * @param userId 用户ID
     * @return 收藏数量
     */
    Integer getUserCollectionCount(Integer userId);

}