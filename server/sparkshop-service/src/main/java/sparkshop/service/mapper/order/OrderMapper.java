// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.mapper.order;

import org.apache.ibatis.annotations.Mapper;
import sparkshop.common.core.IBaseMapper;
import sparkshop.service.entity.order.Order;

/**
 * 订单主表 Mapper
 */
@Mapper
public interface OrderMapper extends IBaseMapper<Order> {

}
