package sparkshop.common.enums;

public enum SourceEnum {

    MINIAPP(2, "miniapp"),
    PC(3, "PC"),
    H5(4, "H5"),
    APP(5, "APP");

    /**
     * 构造方法
     */
    private final int code;
    private final String msg;
    SourceEnum(int code, String msg) {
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
}
