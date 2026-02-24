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
 * 售后订单状态枚举
 */
public enum RefundOrderStatusEnum {

    PENDING_APPROVAL(1, "待审批"),
    REFUNDED(2, "已退款"),
    REJECTED(3, "已拒绝"),
    CANCELED(4, "取消");

    /**
     * 构造方法
     */
    private final int code;
    private final String msg;
    RefundOrderStatusEnum(int code, String msg) {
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
        for (RefundOrderStatusEnum instance : RefundOrderStatusEnum.values()) {
            if (instance.getCode() == code) {
                return instance.getMsg();
            }
        }
        throw new IllegalArgumentException("No enum constant with id " + code);
    }
}