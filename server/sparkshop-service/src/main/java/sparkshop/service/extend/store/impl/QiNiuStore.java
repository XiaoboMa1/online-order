// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.extend.store.impl;

import cn.hutool.core.util.IdUtil;
import com.qiniu.http.Response;
import com.qiniu.storage.BucketManager;
import com.qiniu.storage.Configuration;
import com.qiniu.storage.Region;
import com.qiniu.storage.UploadManager;
import com.qiniu.util.Auth;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import sparkshop.service.extend.store.IStore;
import sparkshop.service.helper.ConfigHelper;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class QiNiuStore implements IStore {

    @Autowired
    ConfigHelper configHelper;

    private String uploadPath;

    /**
     * 七牛云存储文件
     * @param file MultipartFile
     */
    @Override
    public String upload(MultipartFile file) {

        try {

            // 生成唯一文件名
            String dateDir = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
            String originalFilename = file.getOriginalFilename();
            assert originalFilename != null;
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String fileName = dateDir + "/" + IdUtil.simpleUUID() + fileExtension;


            Map<String, String> kodoConfig = configHelper.get("store_qiniu");
            Configuration cfg = new Configuration(Region.autoRegion());

            // 创建上传管理器
            UploadManager uploadManager = new UploadManager(cfg);

            // 生成上传凭证
            Auth auth = Auth.create(kodoConfig.get("accesskey"), kodoConfig.get("secretkey"));
            String uploadToken = auth.uploadToken(kodoConfig.get("qiniu_bucket"));

            // 执行上传
            Response response = uploadManager.put(
                    file.getBytes(),
                    fileName,
                    uploadToken
            );

            if (!response.isOK()) {
                throw new RuntimeException(response.error);
            }

            return fileName;
        } catch (Exception e) {
            log.error("七牛云上传失败, {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /**
     * 设置上传目录
     * @param uploadPath String
     */
    @Override
    public void setUploadPath(String uploadPath) {
        this.uploadPath = uploadPath;
    }

    /**
     * 批量删除图片
     * @param paths List<String>
     */
    @Override
    public void deleteImage(List<String> paths) {

        Map<String, String> kodoConfig = configHelper.get("store_qiniu");

        Configuration cfg = new Configuration(Region.autoRegion());

        // 创建Bucket管理器
        BucketManager bucketManager = new BucketManager(
                Auth.create(kodoConfig.get("accesskey"), kodoConfig.get("secretkey")),
                cfg
        );

        try {

            // 创建批量操作
            BucketManager.BatchOperations batchOperations = new BucketManager.BatchOperations();
            batchOperations.addDeleteOp(kodoConfig.get("qiniu_bucket"), paths.toArray(new String[0]));

            // 执行批量操作
            Response response = bucketManager.batch(batchOperations);
            if (!response.isOK()) {
                throw new Exception(response.error);
            }
        } catch (Exception e) {
            log.error("七牛云批量删除失败, {}", e.getMessage());
            throw new RuntimeException("七牛云批量删除失败: " + e.getMessage(), e);
        }
    }
}
