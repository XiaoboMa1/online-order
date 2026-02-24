// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.extend.store;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import sparkshop.service.extend.store.impl.AliyunStore;
import sparkshop.service.extend.store.impl.LocalStore;
import sparkshop.service.extend.store.impl.QcloudStore;
import sparkshop.service.extend.store.impl.QiNiuStore;

@Component
public class StoreProvider {

    @Autowired
    LocalStore localStore;

    @Autowired
    AliyunStore aliyunStore;

    @Autowired
    QcloudStore qcloudStore;

    @Autowired
    QiNiuStore qiNiuStore;

    /**
     * 根据名称获取存储引擎
     * @param storeName String
     * @return Store
     */
    public IStore getStore(String storeName) {

        return switch (storeName) {
            case "local" -> localStore;
            case "aliyun" -> aliyunStore;
            case "qcloud" -> qcloudStore;
            case "qiniu" -> qiNiuStore;
            default -> null;
        };
    }
}
