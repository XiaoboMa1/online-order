// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.job;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import sparkshop.common.enums.OrderStatusEnum;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.order.Order;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.mapper.order.OrderMapper;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@Component
public class AutoAppraiseJob extends QuartzJobBean {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private ConfigHelper configHelper;

    /**
     * 订单自动评价
     * @param context JobExecutionContext
     * @throws JobExecutionException
     */
    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        // 交易完成的订单数
        long orderNum = orderMapper.selectCount(Wrappers.<Order>lambdaQuery()
                .eq(Order::getStatus, OrderStatusEnum.COMPLETE.getCode())
                .eq(Order::getUserComments, 1)
        );

        Map<String, String> systemConfig = configHelper.get("shop_base");
        int autoAppraiseDay =  Integer.parseInt(systemConfig.get("auto_goods_appraise"));

        long limit = 1000;
        long page = 1;
        long pageSize = (long) Math.ceil((double) orderNum / limit);
        for (long i = 0; i < pageSize; i++) {

            long offset = (page - 1) * limit;
            List<Order> orderList = orderMapper.selectList(Wrappers.<Order>lambdaQuery()
                    .select(Order::getId,  Order::getUserId, Order::getReceivedTime)
                    .eq(Order::getStatus, OrderStatusEnum.COMPLETE.getCode())
                    .eq(Order::getUserComments, 1)
                    .last("limit " + offset + "," + limit)
            );

            if (!CollectionUtils.isEmpty(orderList)) {

                for (Order order : orderList) {

                    LocalDateTime overTime = LocalDateTimeUtil.offset(order.getDeliveryTime(), autoAppraiseDay, ChronoUnit.DAYS);
                    if (overTime.isAfter(ToolUtils.nowDateTime())) {

                        // TODO 调用前端的api自动评价
                    }
                }
            }

            page += 1;
        }
    }
}
