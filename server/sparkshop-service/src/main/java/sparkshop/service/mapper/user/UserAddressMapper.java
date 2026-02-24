// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.mapper.user;

import org.apache.ibatis.annotations.Mapper;
import sparkshop.common.core.IBaseMapper;
import sparkshop.service.entity.user.UserAddress;

/**
 * 用户地址Mapper
 */
@Mapper
public interface UserAddressMapper extends IBaseMapper<UserAddress> {
}