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
import sparkshop.service.entity.user.UserAddress;
import sparkshop.service.vo.admin.system.SetCityVo;
import sparkshop.service.vo.front.user.UserAddressQueryVo;

import java.util.List;

/**
 * 用户地址服务接口
 */
public interface IUserAddressService {
    
    /**
     * 获取用户默认地址
     * @return 用户默认地址
     */
    UserAddress getDefaultAddress();
    
    /**
     * 获取用户地址列表（分页）
     * @param queryVo 查询参数
     * @return 用户地址分页列表
     */
    PageResult<UserAddress> getUserAddress(UserAddressQueryVo queryVo);

    /**
     * 获取区域数据
     * @return List<SetCityVo>
     */
    List<SetCityVo> getArea();

    /**
     * 添加用户地址
     * @param userAddress 用户地址信息
     */
    void addAddress(UserAddress userAddress);
}