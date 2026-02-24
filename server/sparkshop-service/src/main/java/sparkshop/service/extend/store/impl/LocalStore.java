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
import lombok.Setter;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.extend.store.IStore;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Setter
@Component
public class LocalStore implements IStore {

    private String uploadPath;

    /**
     * 本地存储文件
     * @param file MultipartFile
     */
    @Override
    public String upload(MultipartFile file) {

        try {
            // 1. 生成日期目录名（格式：20250817）
            String dateDir = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);

            // 2. 构建目标路径（开发环境专用）
            Path uploadPath = Paths.get(this.uploadPath, dateDir);

            // 3. 创建目录（如果不存在）
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // 4. 设置新的文件名称
            String originalFilename = file.getOriginalFilename();
            String fileExtension = null;
            if (originalFilename != null) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String fileName = IdUtil.simpleUUID() + fileExtension;
            Path targetPath = uploadPath.resolve(fileName).normalize();

            // 5. 保存文件
            file.transferTo(targetPath);

            return "images/" + dateDir + "/" + fileName;
        } catch (Exception e) {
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

        for (String path : paths) {
            ToolUtils.deleteFile(this.uploadPath + path);
        }
    }
}
