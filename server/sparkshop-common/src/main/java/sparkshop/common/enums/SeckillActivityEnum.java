package sparkshop.common.enums;

public enum SeckillActivityEnum {

    UN_OPEN(1, "未开启"),
    PROGRESS(2, "进行中"),
    OVER(3, "已结束");

    /**
     * 构造方法
     */
    private final int code;

    private final String msg;

    SeckillActivityEnum(int code, String msg) {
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
        for(SeckillActivityEnum enumItem: SeckillActivityEnum.values()) {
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
