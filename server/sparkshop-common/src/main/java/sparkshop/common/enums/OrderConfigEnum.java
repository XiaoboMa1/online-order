// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.common.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * 订单配置枚举
 */
public class OrderConfigEnum {

    /**
     * 支付状态映射
     */
    public static final Map<Integer, String> PAY_STATUS = new HashMap<Integer, String>() {{
        put(1, "待支付");
        put(2, "已支付");
        put(3, "已退款");
        put(4, "部分退款");
        put(5, "部分支付");
        put(6, "支付异常");
    }};

    /**
     * 支付方式映射
     */
    public static final Map<Integer, String> PAY_WAY = new HashMap<Integer, String>() {{
        put(1, "微信");
        put(2, "支付宝");
        put(3, "余额");
    }};

    /**
     * 订单状态映射
     */
    public static final Map<Integer, String> ORDER_STATUS = new HashMap<Integer, String>() {{
        put(1, "待确认");
        put(2, "待支付");
        put(3, "待发货");
        put(4, "待收货");
        put(5, "部分发货");
        put(6, "交易完成");
        put(7, "已取消");
        put(8, "已关闭");
        put(9, "库存不足");
    }};

    /**
     * 订单类型映射
     */
    public static final Map<Integer, String> ORDER_TYPE = new HashMap<Integer, String>() {{
        put(1, "普通订单");
        put(2, "拼团订单");
        put(3, "秒杀订单");
        put(4, "砍价订单");
    }};

    /**
     * 退款订单状态映射
     */
    public static final Map<Integer, String> REFUND_STATUS = new HashMap<Integer, String>() {{
        put(1, "退款申请中");
        put(2, "退款确认中");
        put(3, "已退款");
    }};

    /**
     * 售后订单状态映射
     */
    public static final Map<Integer, String> REFUND_ORDER_STATUS = new HashMap<Integer, String>() {{
        put(1, "待商家确认");
        put(2, "已退款");
        put(3, "已拒绝");
        put(4, "取消");
    }};

    /**
     * 退款类型映射
     */
    public static final Map<Integer, String> REFUND_TYPE = new HashMap<Integer, String>() {{
        put(1, "仅退款");
        put(2, "退款退货");
    }};

    /**
     * 仅退款步骤映射
     */
    public static final Map<Integer, String> REFUND_STEP = new HashMap<Integer, String>() {{
        put(1, "申请仅退款");
        put(2, "平台审核");
        put(3, "退款完毕");
    }};

    /**
     * 退款退货步骤映射
     */
    public static final Map<Integer, String> REFUND_GOODS_STEP = new HashMap<Integer, String>() {{
        put(1, "申请退货退款");
        put(2, "平台确认");
        put(3, "用户退货");
        put(4, "平台审核");
        put(5, "退款完毕");
    }};

    /**
     * 支付方式
     */
    public static final Map<Integer, String> PAY_ID_TYPE = new HashMap<Integer, String>() {{
        put(1, "wechat_pay");
        put(2, "alipay");
        put(3, "balance");
    }};

    /**
     * 根据支付状态码获取状态描述
     * @param code 状态码
     * @return 状态描述
     */
    public static String getPayStatusMsg(int code) {
        String msg = PAY_STATUS.get(code);
        if (msg == null) {
            throw new IllegalArgumentException("No pay status constant with code " + code);
        }
        return msg;
    }

    /**
     * 根据支付方式码获取支付方式描述
     * @param code 支付方式码
     * @return 支付方式描述
     */
    public static String getPayWayMsg(int code) {
        String msg = PAY_WAY.get(code);
        if (msg == null) {
            throw new IllegalArgumentException("No pay way constant with code " + code);
        }
        return msg;
    }

    /**
     * 根据订单状态码获取状态描述
     * @param code 状态码
     * @return 状态描述
     */
    public static String getOrderStatusMsg(int code) {
        String msg = ORDER_STATUS.get(code);
        if (msg == null) {
            throw new IllegalArgumentException("No order status constant with code " + code);
        }
        return msg;
    }

    /**
     * 根据订单类型码获取类型描述
     * @param code 类型码
     * @return 类型描述
     */
    public static String getOrderTypeMsg(int code) {
        String msg = ORDER_TYPE.get(code);
        if (msg == null) {
            throw new IllegalArgumentException("No order type constant with code " + code);
        }
        return msg;
    }

    /**
     * 根据退款状态码获取状态描述
     * @param code 状态码
     * @return 状态描述
     */
    public static String getRefundStatusMsg(int code) {
        String msg = REFUND_STATUS.get(code);
        if (msg == null) {
            throw new IllegalArgumentException("No refund status constant with code " + code);
        }
        return msg;
    }

    /**
     * 根据售后订单状态码获取状态描述
     * @param code 状态码
     * @return 状态描述
     */
    public static String getRefundOrderStatusMsg(int code) {
        String msg = REFUND_ORDER_STATUS.get(code);
        if (msg == null) {
            throw new IllegalArgumentException("No refund order status constant with code " + code);
        }
        return msg;
    }

    /**
     * 根据退款类型码获取类型描述
     * @param code 类型码
     * @return 类型描述
     */
    public static String getRefundTypeMsg(int code) {
        String msg = REFUND_TYPE.get(code);
        if (msg == null) {
            throw new IllegalArgumentException("No refund type constant with code " + code);
        }
        return msg;
    }

    /**
     * 根据仅退款步骤码获取步骤描述
     * @param code 步骤码
     * @return 步骤描述
     */
    public static String getRefundStepMsg(int code) {
        String msg = REFUND_STEP.get(code);
        if (msg == null) {
            throw new IllegalArgumentException("No refund step constant with code " + code);
        }
        return msg;
    }

    /**
     * 根据退款退货步骤码获取步骤描述
     * @param code 步骤码
     * @return 步骤描述
     */
    public static String getRefundGoodsStepMsg(int code) {
        String msg = REFUND_GOODS_STEP.get(code);
        if (msg == null) {
            throw new IllegalArgumentException("No refund goods step constant with code " + code);
        }
        return msg;
    }
}