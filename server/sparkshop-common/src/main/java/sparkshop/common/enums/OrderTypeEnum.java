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
 * 订单类型枚举
 */
public enum OrderTypeEnum {

    COM_ORDER(1, "普通订单"),
    GROUPON_ORDER(2, "拼团订单"),
    SECKILL_ORDER(3, "秒杀订单"),
    BARGAIN_ORDER(4, "砍价订单");

    /**
     * 构造方法
     */
    private final int code;
    private final String msg;
    OrderTypeEnum(int code, String msg) {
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
        for (OrderTypeEnum instance : OrderTypeEnum.values()) {
            if (instance.getCode() == code) {
                return instance.getMsg();
            }
        }
        throw new IllegalArgumentException("No enum constant with id " + code);
    }
}
