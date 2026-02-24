// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.mapper.seckill;

import org.apache.ibatis.annotations.Mapper;
import sparkshop.common.core.IBaseMapper;
import sparkshop.service.entity.seckill.SeckillOrder;

/**
 * 秒杀订单与订单关联表 Mapper
 */
@Mapper
public interface SeckillOrderMapper extends IBaseMapper<SeckillOrder> {

}
