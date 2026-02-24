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
import sparkshop.service.entity.goods.GoodsAttr;
import sparkshop.service.entity.goods.GoodsRuleExtend;

import java.util.List;

/**
 * 商品属性表 Mapper
 */
@Mapper
public interface GoodsAttrMapper extends IBaseMapper<GoodsAttr> {

    @Insert({
            "<script>",
            "INSERT INTO `sp_goods_attr` ",
            "(id, `goods_id`, `name`, `value`, `create_time`)",
            "VALUES ",
            "<foreach collection='list' item='item' index='index' separator=','>",
            "(null, #{item.goodsId}, #{item.name}, #{item.value}, #{item.createTime})",
            "</foreach>",
            "</script>"
    })
    void insertBatch(@Param("list") List<GoodsAttr> list);
}
