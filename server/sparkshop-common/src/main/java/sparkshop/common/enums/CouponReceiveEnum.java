package sparkshop.common.enums;

public enum CouponReceiveEnum {

    UN_USE(1, "未使用"),
    USED(2, "已使用"),
    OVER_TIME(3, "已过期");

    /**
     * 构造方法
     */
    private final int code;
    private final String msg;

    CouponReceiveEnum(int code, String msg) {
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
        for (CouponReceiveEnum instance : CouponReceiveEnum.values()) {
            if (instance.getCode() == code) {
                return instance.getMsg();
            }
        }
        throw new IllegalArgumentException("No enum constant with id " + code);
    }
}
