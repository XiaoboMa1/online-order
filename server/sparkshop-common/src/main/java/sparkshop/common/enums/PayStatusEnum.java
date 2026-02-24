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

public enum PayStatusEnum {

    PREPAY(1, "待支付"),
    PAYED(2, "已支付"),
    REFUND(3, "已退款"),
    PART_REFUND(4, "部分退款"),
    PART_PAY(5, "部分支付"),
    PAY_ERROR(6, "支付异常");

    /**
     * 构造方法
     */
    private final int code;
    private final String msg;
    PayStatusEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    /**
     * 获取状态码
     *
     * @author fzr
     * @return Long
     */
    public int getCode() {
        return this.code;
    }

    /**
     * 获取提示
     *
     * @author fzr
     * @return String
     */
    public String getMsg() {
        return this.msg;
    }

    public static String getMsgByCode(int code) {
        for (PayStatusEnum instance : PayStatusEnum.values()) {
            if (instance.getCode() == code) {
                return instance.getMsg();
            }
        }
        throw new IllegalArgumentException("No enum constant with id " + code);
    }
}
