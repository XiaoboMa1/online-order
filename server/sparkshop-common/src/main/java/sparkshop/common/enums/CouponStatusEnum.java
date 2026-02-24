package sparkshop.common.enums;

public enum CouponStatusEnum {

    PROGRESS(1, "进行中"),
    CANCEL(2, "已作废"),
    OVER(3, "已过期"),
    RECEIVE_ALL(4, "已领完");

    /**
     * 构造方法
     */
    private final int code;

    private final String msg;

    CouponStatusEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    /**
     * 根据编码获取Msg
     *
     * @param code 类型
     * @return String
     */
    public static String getMsgByCode(Integer code){
        for(CouponStatusEnum enumItem: CouponStatusEnum.values()) {
            if (enumItem.getCode() == code) {
                return enumItem.getMsg();
            }
        }
        return null;
    }

    /**
     * 获取状态码
     *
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
}
