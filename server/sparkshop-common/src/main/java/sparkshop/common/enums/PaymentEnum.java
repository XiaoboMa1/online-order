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
public enum PaymentEnum {

    WX_PAY(1, "微信"),
    ALI_PAY(2, "支付宝"),
    WALLET_PAY(3, "余额");

    /**
     * 构造方法
     */
    private final int code;
    private final String msg;
    PaymentEnum(int code, String msg) {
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

    /**
     * 根据编码获取Msg
     *
     * @param code 类型
     * @return String
     */
    public static String getPayWayMsg(Integer code){
        switch (code) {
            case 1:
                return "微信";
            case 2:
                return "支付宝";
            case 3:
                return "余额";
        }
        return "未知";
    }
}
