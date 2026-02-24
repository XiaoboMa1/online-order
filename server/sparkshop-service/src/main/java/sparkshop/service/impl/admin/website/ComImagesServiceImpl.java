// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.admin.website;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import sparkshop.common.core.PageResult;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.website.ComImages;
import sparkshop.service.extend.store.IStore;
import sparkshop.service.extend.store.StoreProvider;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.intefaces.admin.website.IComImagesService;
import sparkshop.service.mapper.website.ComImagesMapper;
import sparkshop.service.validate.admin.website.UploadValidate;
import sparkshop.service.vo.admin.website.ComImagesVo;
import sparkshop.service.vo.admin.website.ImageSearchVo;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 商品图片
 */
@Service
@Slf4j
public class ComImagesServiceImpl implements IComImagesService {

    @Autowired
    private ComImagesMapper comImagesMapper;

    @Autowired
    private ConfigHelper configHelper;

    @Autowired
    StoreProvider storeProvider;

    @Value("${upload.upload-path}/")
    private String uploadPath;

    /**
     * 图片列表
     * @param imageSearchVo ImageSearchVo
     * @return PageResult<ComImagesVo>
     */
    @Override
    public PageResult<ComImagesVo> getImageList(ImageSearchVo imageSearchVo) {

        long pageNo   = imageSearchVo.getPage();
        long pageSize = imageSearchVo.getLimit();

        QueryWrapper<ComImages> queryWrapper = new QueryWrapper<>();
        if (imageSearchVo.getCateId() > 0) {
            queryWrapper.eq("cate_id", imageSearchVo.getCateId());
        }
        queryWrapper.orderByDesc("id");

        Page<ComImages> comImagesList = comImagesMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);
        Map<String, String> storeDomain = configHelper.getStoreUrlMap();

        List<ComImagesVo> imageList = new LinkedList<>();
        for (ComImages vo : comImagesList.getRecords()) {
            ComImagesVo image = new ComImagesVo();
            BeanUtils.copyProperties(vo, image);
            image.setPath(image.getUrl());
            image.setUrl(storeDomain.get(image.getType()) + image.getUrl());

            imageList.add(image);
        }

        return PageResult.iPageHandle(comImagesList.getTotal(), pageNo, pageSize, imageList);
    }

    /**
     * 上传文件
     * @param validate UploadValidate
     */
    @Override
    public void uploadFile(UploadValidate validate) {

        try {

            // 获取当前的存储引擎
            Map<String, String> storeDomain = configHelper.getNowStoreDomain();

            // 同一个存储引擎，同一张图片不重复传
            String sha1 = ToolUtils.getFileSHA1(validate.getFile());
            ComImages imageInfo = comImagesMapper.selectOne(Wrappers.<ComImages>lambdaQuery()
                            .eq(ComImages::getCateId, validate.getCateId())
                            .eq(ComImages::getSha1, sha1)
                            .eq(ComImages::getType, storeDomain.get("type"))
                            .last("limit 1"));

            if (imageInfo == null) {
                IStore storeEngine = storeProvider.getStore(storeDomain.get("type"));
                storeEngine.setUploadPath(uploadPath + "images/");
                String path = storeEngine.upload(validate.getFile());

                ComImages imagesSave = new ComImages();
                imagesSave.setCateId(validate.getCateId());
                imagesSave.setName(validate.getFile().getOriginalFilename());
                imagesSave.setSha1(sha1);
                imagesSave.setUrl(path);
                imagesSave.setType(storeDomain.get("type"));
                imagesSave.setCreateTime(ToolUtils.nowDateTime());

                comImagesMapper.insert(imagesSave);
            }

        } catch (Exception e) {
            log.error("上传文件失败, {}", e.getMessage());
            throw new BusinessException(e.getMessage());
        }
    }

    /**
     * 批量删除图片
     * @param ids String
     */
    @Override
    public void deleteImages(String ids) {

        try {

            List<Integer> idsList = Arrays.stream(ids.split(",")).map(Integer::parseInt).collect(Collectors.toList());
            List<ComImages> imagesList = comImagesMapper.selectList(Wrappers.<ComImages>lambdaQuery().in(ComImages::getId, idsList));

            // 根据不同的存储引擎，去删除对应的文件
            Map<String, List<String>> engineUrls = new HashMap<>();
            for (ComImages images : imagesList) {

                List<String> urls;
                if (engineUrls.get(images.getType()) != null) {
                    urls = engineUrls.get(images.getType());
                } else {
                    urls = new ArrayList<>();
                }

                urls.add(images.getUrl());
                engineUrls.put(images.getType(), urls);
            }

            // 删除物理文件
            engineUrls.forEach((type, urlList) -> {

                IStore storeEngine = storeProvider.getStore(type);
                storeEngine.deleteImage(urlList);
            });

            // 删除数据库文件
            comImagesMapper.deleteByIds(idsList);
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }
    }
}
