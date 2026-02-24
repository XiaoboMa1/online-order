// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.mapper.website;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import sparkshop.common.core.IBaseMapper;
import sparkshop.service.entity.website.ShippingTemplatesRegion;

import java.util.List;

/**
 * 运费模板指定城市运费表 Mapper
 */
@Mapper
public interface ShippingTemplatesRegionMapper extends IBaseMapper<ShippingTemplatesRegion> {

    @Insert({
            "<script>",
            "INSERT INTO `sp_shipping_templates_region` ",
            "(id, province_id, tpl_id, `city_id`, `first`, `first_price`, `continue`, `continue_price`, `type`, uniqid)",
            "VALUES ",
            "<foreach collection='list' item='item' index='index' separator=','>",
            "(null, #{item.provinceId}, #{item.tplId}, #{item.cityId}, #{item.first}, #{item.firstPrice}, #{item.continueNum}, #{item.continuePrice}, #{item.type}, #{item.uniqid})",
            "</foreach>",
            "</script>"
    })
    void insertBatchRegion(@Param("list") List<ShippingTemplatesRegion> list);
}
