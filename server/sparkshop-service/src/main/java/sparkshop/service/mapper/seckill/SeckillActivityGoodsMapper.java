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

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import sparkshop.common.core.IBaseMapper;
import sparkshop.service.entity.seckill.SeckillActivityGoods;

import java.util.List;

/**
 * 活动商品 Mapper
 */
@Mapper
public interface SeckillActivityGoodsMapper extends IBaseMapper<SeckillActivityGoods> {

    @Insert({
            "<script>",
            "INSERT INTO `sp_seckill_activity_goods` ",
            "(`id`, `activity_id`, `sku`, `goods_id`, `image`, `goods_price`, `seckill_price`, `stock`, `sales`, `create_time`)",
            "VALUES ",
            "<foreach collection='list' item='item' index='index' separator=','>",
            "(null, #{item.activityId}, #{item.sku}, #{item.goodsId}, #{item.image}, #{item.goodsPrice}, #{item.seckillPrice}, #{item.stock}, #{item.sales}, #{item.createTime})",
            "</foreach>",
            "</script>"
    })
    void insertBatch(@Param("list") List<SeckillActivityGoods> list);
}
