// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.helper;

import cn.hutool.json.JSONUtil;
import org.bouncycastle.pqc.crypto.newhope.NHOtherInfoGenerator;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import sparkshop.service.validate.admin.goods.GoodsAddValidate;
import sparkshop.service.vo.admin.goods.GoodsImageItemVo;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

@Component
public class ImagesHelper {

    /**
     * 简化图片
     * @param imagesList List<GoodsAddValidate.ImageItem>
     * @return List<GoodsImageItem>
     */
    public List<GoodsImageItemVo> getSimpleImage(List<GoodsAddValidate.ImageItem> imagesList) {

        List<GoodsImageItemVo> sliderList = new LinkedList<>();
        for (GoodsAddValidate.ImageItem imageItem : imagesList) {

            GoodsImageItemVo item = new GoodsImageItemVo();
            BeanUtils.copyProperties(imageItem, item);

            sliderList.add(item);
        }

        return sliderList;
    }

    /**
     * 简化单个图片
     * @param images GoodsAddValidate.ImageItem
     * @return GoodsImageItem
     */
    public GoodsImageItemVo getSimpleImageOne(GoodsAddValidate.ImageItem images) {

        GoodsImageItemVo item = new GoodsImageItemVo();
        BeanUtils.copyProperties(images, item);

        return item;
    }

    /**
     * 转换获取图片地址
     * @param imageList List<GoodsImageItemVo>
     * @return String
     */
    public String getGoodsLogo(List<GoodsImageItemVo> imageList, Map<String, String> storeDomain) {

        GoodsImageItemVo imageItemVo = imageList.get(0);
        return storeDomain.get(imageItemVo.getType()) + imageItemVo.getPath();
    }

    /**
     * 获取商品主图
     * @param goodsList String
     * @param storeDomain Map<String, String>
     * @return String
     */
    public String getGoodsLogoByString(String goodsList, Map<String, String> storeDomain) {

        return getGoodsLogo(JSONUtil.toList(goodsList, GoodsImageItemVo.class), storeDomain);
    }

    /**
     * 转换图片列表
     * @param goodsList String
     * @param storeDomain Map<String, String>
     * @return List<GoodsImageItemVo>
     */
    public List<GoodsImageItemVo> getGoodsImageList(String goodsList, Map<String, String> storeDomain) {
        List<GoodsImageItemVo> imageList = JSONUtil.toList(goodsList, GoodsImageItemVo.class);
        for (GoodsImageItemVo item : imageList) {
            item.setPath(storeDomain.get(item.getType()) +  item.getPath());
        }

        return imageList;
    }

    /**
     * 转换获取图片地址
     * @param imageObj String
     * @return String
     */
    public String getGoodsLogoStr(String imageObj, Map<String, String> storeDomain) {

        GoodsImageItemVo imageItemVo = JSONUtil.toBean(imageObj, GoodsImageItemVo.class);
        return storeDomain.get(imageItemVo.getType()) + imageItemVo.getPath();
    }

    /**
     * 获取完整的图片数据
     * @param imageDataList List<GoodsImageItemVo>
     * @return  List<GoodsAddValidate.ImageItem>
     */
    public List<GoodsAddValidate.ImageItem> getFullImageList(List<GoodsImageItemVo> imageDataList, Map<String, String> storeDomain) {

        List<GoodsAddValidate.ImageItem> imageList = new LinkedList<>();

        for (GoodsImageItemVo imageItemVo : imageDataList) {

            GoodsAddValidate.ImageItem item = new GoodsAddValidate.ImageItem();
            BeanUtils.copyProperties(imageItemVo, item);
            item.setUrl(storeDomain.get(imageItemVo.getType()) + imageItemVo.getPath());
            imageList.add(item);
        }

        return imageList;
    }

    /**
     * 获取完整的图片数据
     * @param image GoodsImageItemVo
     * @return  GoodsAddValidate.ImageItem
     */
    public GoodsAddValidate.ImageItem getFullImageOne(GoodsImageItemVo image, Map<String, String> storeDomain) {

        GoodsAddValidate.ImageItem item = new GoodsAddValidate.ImageItem();
        BeanUtils.copyProperties(image, item);
        item.setUrl(storeDomain.get(image.getType()) + image.getPath());

        return item;
    }

    /**
     * 获取单个完整的图片字符串
     * @param imageSrc String
     * @param storeDomain Map<String, String>
     * @return String
     */
    public String getFullImageOneStr(String imageSrc, Map<String, String> storeDomain) {

        return JSONUtil.toJsonStr(getFullImageOne(JSONUtil.toBean(imageSrc, GoodsImageItemVo.class), storeDomain));
    }

    /**
     * 获取单个完整的图片的地址
     * @param imageSrc String
     * @param storeDomain Map<String, String>
     * @return String
     */
    public String getFullImageOneUrl(String imageSrc, Map<String, String> storeDomain) {

        return getFullImageOne(JSONUtil.toBean(imageSrc, GoodsImageItemVo.class), storeDomain).getUrl();
    }

    /**
     * 获取单个图片完整对象
     * @param imageSrc String
     * @param storeDomain Map<String, String>
     * @return GoodsAddValidate.ImageItem
     */
    public GoodsAddValidate.ImageItem getFullImageOneObject(String imageSrc, Map<String, String> storeDomain) {

        return getFullImageOne(JSONUtil.toBean(imageSrc, GoodsImageItemVo.class), storeDomain);
    }
}