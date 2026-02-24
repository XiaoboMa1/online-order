// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.admin.system;

import cn.hutool.core.util.IdUtil;
import com.beust.jcommander.internal.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.ResourceUtils;
import org.springframework.web.multipart.MultipartFile;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.intefaces.admin.system.ISystemConfigService;
import sparkshop.service.vo.admin.system.BaseConfigVo;
import sparkshop.service.vo.admin.system.PayConfigVo;
import sparkshop.service.vo.admin.system.StoreConfigVo;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
public class SystemConfigServiceImpl implements ISystemConfigService {

    @Autowired
    ConfigHelper configHelper;

    @Value("${upload.upload-path}/")
    private String uploadPath;

    /**
     * 获取基础配置
     * @return BaseConfigVo
     */
    @Override
    public BaseConfigVo getSystemConfig() {

        return BaseConfigVo.builder()
                .base(configHelper.get("base"))
                .shopBase(configHelper.get("shop_base"))
                .shopUserLevel(configHelper.get("shop_user_level"))
                .shopRefund(configHelper.get("shop_refund"))
                .build();
    }

    /**
     * 获取支付配置
     * @return PayConfigVo
     */
    @Override
    public PayConfigVo getPayConfig() {

        return PayConfigVo.builder()
                .alipay(configHelper.get("alipay"))
                .balance(configHelper.get("balance_pay"))
                .wechat(configHelper.get("wechat_pay"))
                .build();
    }

    /**
     * 获取存储配置
     * @return StoreConfigVo
     */
    @Override
    public StoreConfigVo getStoreConfig() {

        return StoreConfigVo.builder()
                .aliyun(configHelper.get("store_oss"))
                .qcloud(configHelper.get("store_tencent"))
                .qiniu(configHelper.get("store_qiniu"))
                .store(configHelper.get("store"))
                .build();
    }

    /**
     * 上传文件
     * @param file MultipartFile
     * @return String
     */
    @Override
    public Map<String, String> uploadFile(MultipartFile file) {

        try {
            // 1. 生成日期目录名（格式：20250817）
            String dateDir = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);

            // 2. 构建目标路径
            Path fileUploadPath = Paths.get(uploadPath, "files", dateDir);

            // 3. 创建目录（如果不存在）
            if (!Files.exists(fileUploadPath)) {
                Files.createDirectories(fileUploadPath);
            }

            // 4. 设置新的文件名称
            String originalFilename = file.getOriginalFilename();
            String fileExtension = null;
            if (originalFilename != null) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String fileName = IdUtil.simpleUUID() + fileExtension;
            Path targetPath = fileUploadPath.resolve(fileName).normalize();

            // 5. 保存文件
            file.transferTo(targetPath);

            Map<String, String> fileReturnMap = new HashMap<>();
            fileReturnMap.put("name", originalFilename);
            fileReturnMap.put("path", "files/" + dateDir + "/" + fileName);
            return fileReturnMap;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}