// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.admin.system;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import sparkshop.service.entity.setting.SetCity;
import sparkshop.service.entity.website.ShippingTemplates;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(title = "运费信息vo")
public class ShippingInfoVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "配置信息")
    private ShippingTemplates info;

    @Schema(title = "运费信息")
    private List<ExtendVo> extend;

    @Schema(title = "地区数据")
    private countryVo country;

    @Data
    @Schema(title = "运费扩展vo")
    public static class ExtendVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "地区名称")
        private String areaName;

        @Schema(title = "地区id")
        private String areaId;

        @Schema(title = "初始重量")
        private BigDecimal first;

        @Schema(title = "初始价格")
        private BigDecimal firstPrice;

        @Schema(title = "续费重量")
        private BigDecimal continueNum;

        @Schema(title = "续费价格")
        private BigDecimal continuePrice;
    }

    @Data
    @Schema(title = "运费地区vo")
    public static class countryVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "初始重量")
        private BigDecimal first;

        @Schema(title = "初始价格")
        private BigDecimal firstPrice;

        @Schema(title = "续费重量")
        private BigDecimal continueNum;

        @Schema(title = "续费价格")
        private BigDecimal continuePrice;

        @Schema(title = "模板id")
        private Integer tplId;

        @Schema(title = "类型")
        private Integer type;

        @Schema(title = "唯一标识")
        private String uniqid;

        @Schema(title = "城市id")
        private Integer cityId;

        @Schema(title = "城市数据")
        private SetCity city;

        @Schema(title = "省份id")
        private Integer provinceId;

        @Schema(title = "省份数据")
        private SetCity province;
    }
}