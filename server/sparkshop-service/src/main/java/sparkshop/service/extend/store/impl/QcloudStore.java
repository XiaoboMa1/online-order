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
import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.model.DeleteObjectsRequest;
import com.qcloud.cos.model.PutObjectRequest;
import com.qcloud.cos.region.Region;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import sparkshop.service.extend.store.IStore;
import sparkshop.service.helper.ConfigHelper;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Slf4j
public class QcloudStore implements IStore {

    @Autowired
    ConfigHelper configHelper;

    private String uploadPath;

    private COSClient cosClient;

    private String bucketName;

    /**
     * 腾讯云存储文件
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

            File tempFile = File.createTempFile("temp", null);
            file.transferTo(tempFile);

            PutObjectRequest request = new PutObjectRequest(
                    bucketName,
                    fileName,
                    tempFile
            );
            cosClient.putObject(request);

            return fileName;
        } catch (Exception e) {
            log.error("腾讯云上传错误, {}", e.getMessage());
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

        try {

            this.initConnect();

            // 将文件路径转换为KeyVersion对象
            List<DeleteObjectsRequest.KeyVersion> keyList = paths.stream()
                    .map(DeleteObjectsRequest.KeyVersion::new)
                    .collect(Collectors.toList());

            // 创建批量删除请求
            DeleteObjectsRequest deleteObjectsRequest = new DeleteObjectsRequest(bucketName);
            deleteObjectsRequest.setKeys(keyList);

            // 执行批量删除
            cosClient.deleteObjects(deleteObjectsRequest);
        } catch (Exception e) {
            log.error("腾讯云删除错误, {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /**
     * 初始化链接
     */
    private void initConnect() {
        Map<String, String> cosConfig = configHelper.get("store_tencent");
        bucketName = cosConfig.get("tencent_bucket");

        COSCredentials cred = new BasicCOSCredentials(cosConfig.get("secret_id"), cosConfig.get("secret_key"));
        Region region = new Region(cosConfig.get("tencent_endpoint"));
        ClientConfig config = new ClientConfig(region);

        cosClient = new COSClient(cred, config);
    }
}
