// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.mapper.coupon;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import sparkshop.common.core.IBaseMapper;
import sparkshop.service.entity.coupon.Coupon;
import sparkshop.service.entity.coupon.CouponGoods;

import java.util.List;

/**
 * 优惠券 Mapper
 */
@Mapper
public interface CouponMapper extends IBaseMapper<Coupon> {

    @Insert({
            "<script>",
            "INSERT INTO `sp_coupon_goods` ",
            "(id, `coupon_id`, `goods_id`, `create_time`)",
            "VALUES ",
            "<foreach collection='list' item='item' index='index' separator=','>",
            "(null, #{item.couponId}, #{item.goodsId}, #{item.createTime})",
            "</foreach>",
            "</script>"
    })
    void insertBatch(@Param("list") List<CouponGoods> list);

    @Select("SELECT * FROM `sp_coupon_goods` WHERE `id` = #{id} FOR UPDATE")
    Coupon selectForUpdate(@Param("id") Long id);
}
