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
 * 退款订单状态枚举
 */
public enum RefundStatusEnum {

    REFUND_APPLYING(1, "退款申请中"),
    REFUND_APPROVING(2, "退款审批中"),
    REFUNDED(3, "已退款");

    /**
     * 构造方法
     */
    private final int code;
    private final String msg;
    RefundStatusEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    /**
     * 获取状态码
     * @return int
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
        for (RefundStatusEnum instance : RefundStatusEnum.values()) {
            if (instance.getCode() == code) {
                return instance.getMsg();
            }
        }
        throw new IllegalArgumentException("No enum constant with id " + code);
    }
}