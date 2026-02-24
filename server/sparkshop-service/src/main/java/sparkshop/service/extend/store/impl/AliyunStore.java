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
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.DeleteObjectsRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import sparkshop.service.extend.store.IStore;
import sparkshop.service.helper.ConfigHelper;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class AliyunStore implements IStore {

    @Autowired
    ConfigHelper configHelper;

    private String uploadPath;

    private OSS ossClient;

    private String bucketName;

    /**
     * 阿里云oss存储文件
     * @param file MultipartFile
     */
    @Override
    public String upload(MultipartFile file) {

        try {

            this.initConnect();

            // 生成唯一文件名
            String dateDir = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
            String originalFilename = file.getOriginalFilename();
            assert originalFilename != null;
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String fileName = dateDir + "/" + IdUtil.simpleUUID() + fileExtension;
            InputStream inputStream = file.getInputStream();

            // 上传文件
            ossClient.putObject(bucketName, fileName, inputStream);

            return fileName;
        } catch (Exception e) {
            log.error("上传到oss失败, {}", e.getMessage());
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

        this.initConnect();

        ossClient.deleteObjects(new DeleteObjectsRequest(bucketName).withKeys(paths));
    }

    /**
     * 初始化链接
     */
    private void initConnect() {
        Map<String, String> ossConfig = configHelper.get("store_oss");
        bucketName = ossConfig.get("bucket");
        ossClient = new OSSClientBuilder()
                .build(ossConfig.get("endpoint"), ossConfig.get("accesskey_id"), ossConfig.get("accesskey_secret"));
    }
}
