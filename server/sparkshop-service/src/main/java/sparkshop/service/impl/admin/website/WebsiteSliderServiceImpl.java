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

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.core.PageResult;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.website.WebsiteSlider;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.helper.ImagesHelper;
import sparkshop.service.intefaces.admin.website.IWebsiteSliderService;
import sparkshop.service.mapper.website.WebsiteSliderMapper;
import sparkshop.service.validate.admin.goods.GoodsAddValidate;
import sparkshop.service.validate.admin.website.WebSliderValidate;
import sparkshop.service.vo.admin.goods.GoodsImageItemVo;
import sparkshop.service.vo.admin.website.WebsiteSliderVo;
import sparkshop.service.vo.common.ComQueryVo;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

@Service
public class WebsiteSliderServiceImpl implements IWebsiteSliderService {

    @Autowired
    private WebsiteSliderMapper websiteSliderMapper;

    @Autowired
    private ImagesHelper imagesHelper;

    @Autowired
    private ConfigHelper configHelper;

    /**
     * 获取幻灯列表
     * @return PageResult<WebsiteSliderVo>
     */
    @Override
    public PageResult<WebsiteSliderVo> getSliderList(ComQueryVo queryVo) {

        long pageNo   = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        QueryWrapper<WebsiteSlider> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("id");
        Page<WebsiteSlider> sliderRes = websiteSliderMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);

        List<WebsiteSliderVo> sliderList = new LinkedList<>();
        Map<String, String> domainMap = configHelper.getStoreUrlMap();
        for (WebsiteSlider vo : sliderRes.getRecords()) {
            WebsiteSliderVo slider = new WebsiteSliderVo();
            BeanUtils.copyProperties(vo, slider);

            slider.setPicUrl(imagesHelper.getFullImageOneStr(slider.getPicUrl(), domainMap));

            sliderList.add(slider);
        }

        return PageResult.iPageHandle(sliderRes.getTotal(), pageNo, pageSize, sliderList);
    }

    /**
     * 添加幻灯
     * @param validate WebSliderValidate
     */
    @Override
    public void addWebsiteSlider(WebSliderValidate validate) {

        if (validate.getPicUrl() == null) {
            throw new BusinessException("图片不能为空");
        }

        WebsiteSlider websiteSlider = new WebsiteSlider();
        BeanUtils.copyProperties(validate, websiteSlider);
        websiteSlider.setPicUrl(JSONUtil.toJsonStr(imagesHelper.getSimpleImageOne(validate.getPicUrl())));
        websiteSlider.setTargetUrl(validate.getTargetUrl());
        websiteSlider.setCreateTime(ToolUtils.nowDateTime());

        websiteSliderMapper.insert(websiteSlider);
    }

    /**
     * 编辑幻灯
     * @param validate WebSliderValidate
     */
    @Override
    public void editWebsiteSlider(WebSliderValidate validate) {

        if (validate.getPicUrl() == null) {
            throw new BusinessException("图片不能为空");
        }

        WebsiteSlider websiteSlider = new WebsiteSlider();
        BeanUtils.copyProperties(validate, websiteSlider);
        websiteSlider.setPicUrl(JSONUtil.toJsonStr(imagesHelper.getSimpleImageOne(validate.getPicUrl())));
        websiteSlider.setTargetUrl(validate.getTargetUrl());
        websiteSlider.setUpdateTime(ToolUtils.nowDateTime());

        websiteSliderMapper.updateById(websiteSlider);
    }

    /**
     * 删除幻灯
     * @param id Integer
     */
    @Override
    public void delWebsiteSlider(Integer id) {

        websiteSliderMapper.deleteById(id);
    }
}
