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

/**
 * 支付枚举
 */
public enum OrderStatusEnum {

    PRE_MAKE_SURE(1, "待确认"),
    PRE_PAY(2, "待支付"),
    PRE_DELIVERY(3, "待发货"),
    PRE_RECEIVE(4, "待收货"),
    PART_RECEIVE(5, "部分发货"),
    COMPLETE(6, "交易完成"),
    CANCEL(7, "已取消"),
    CLOSE(8, "已关闭"),
    STOCK_ERROR(9, "库存不足");

    /**
     * 构造方法
     */
    private final int code;
    private final String msg;
    OrderStatusEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    /**
     * 获取状态码
     * @return Long
     */
    public int getCode() {
        return this.code;
    }

    /**
     * 获取提示
     * @return String
     */
    public String getMsg() {
        return this.msg;
    }

    public static String getMsgByCode(int code) {
        for (OrderStatusEnum instance : OrderStatusEnum.values()) {
            if (instance.getCode() == code) {
                return instance.getMsg();
            }
        }
        throw new IllegalArgumentException("No enum constant with id " + code);
    }
}
