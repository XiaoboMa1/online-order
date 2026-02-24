// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.extend.express;

import java.util.Map;

/**
 * 物流服务接口
 */
public interface IExpress {

    /**
     * 查询物流信息
     * @param param 查询参数
     * @return 物流信息
     */
    ExpressResult search(Map<String, Object> param);

    /**
     * 物流查询结果
     */
    class ExpressResult {
        /**
         * 状态码 0:成功 201:快递单号错误 203:快递公司不存在 204:快递公司识别失败 205:没有信息 207:该单号被限制，错误单号
         */
        private Integer status;
        
        /**
         * 消息
         */
        private String message;
        
        /**
         * 是否成功
         */
        private Boolean success;
        
        /**
         * 物流信息JSON字符串
         */
        private String data;
        
        /**
         * 物流状态 0：快递收件(揽件)1.在途中 2.正在派件 3.已签收 4.派送失败 5.疑难件 6.退件签收
         */
        private Integer deliveryStatus;
        
        /**
         * 是否结束
         */
        private Boolean isEnd;

        public ExpressResult() {}

        public ExpressResult(Integer status, String message, Boolean success, String data, Integer deliveryStatus, Boolean isEnd) {
            this.status = status;
            this.message = message;
            this.success = success;
            this.data = data;
            this.deliveryStatus = deliveryStatus;
            this.isEnd = isEnd;
        }

        public static ExpressResult success(String data, Integer deliveryStatus, Boolean isEnd) {
            return new ExpressResult(0, "查询成功", true, data, deliveryStatus, isEnd);
        }

        public static ExpressResult error(Integer status, String message) {
            return new ExpressResult(status, message, false, null, null, false);
        }

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public Boolean getSuccess() {
            return success;
        }

        public void setSuccess(Boolean success) {
            this.success = success;
        }

        public String getData() {
            return data;
        }

        public void setData(String data) {
            this.data = data;
        }

        public Integer getDeliveryStatus() {
            return deliveryStatus;
        }

        public void setDeliveryStatus(Integer deliveryStatus) {
            this.deliveryStatus = deliveryStatus;
        }

        public Boolean getIsEnd() {
            return isEnd;
        }

        public void setIsEnd(Boolean isEnd) {
            this.isEnd = isEnd;
        }
    }
}