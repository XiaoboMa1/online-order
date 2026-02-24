// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.mapper.goods;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import sparkshop.common.core.IBaseMapper;
import sparkshop.service.entity.goods.GoodsRuleExtend;

import java.util.List;

/**
 * 商品规格表 Mapper
 */
@Mapper
public interface GoodsRuleExtendMapper extends IBaseMapper<GoodsRuleExtend> {

    @Insert({
            "<script>",
            "INSERT INTO `sp_goods_rule_extend` ",
            "(id, goods_id, sku, `stock`, `sales`, `price`, `image`, `unique`, `cost_price`, `bar_code`, `original_price`, `weight`, `volume`, `spu`, `create_time`)",
            "VALUES ",
            "<foreach collection='list' item='item' index='index' separator=','>",
            "(null, #{item.goodsId}, #{item.sku}, #{item.stock}, 0, #{item.price}, #{item.image}, #{item.unique}, #{item.costPrice}, '', #{item.originalPrice}, #{item.weight}, #{item.volume}, #{item.spu}, #{item.createTime})",
            "</foreach>",
            "</script>"
    })
    void insertBatch(@Param("list") List<GoodsRuleExtend> list);
}
