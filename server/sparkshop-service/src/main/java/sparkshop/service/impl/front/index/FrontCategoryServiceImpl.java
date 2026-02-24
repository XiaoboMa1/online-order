// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.front.index;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.service.entity.goods.GoodsCate;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.helper.ImagesHelper;
import sparkshop.service.intefaces.front.index.IFrontCategoryService;
import sparkshop.service.mapper.goods.GoodsCateMapper;
import sparkshop.service.vo.front.category.GoodsCategoryVo;

import java.util.List;
import java.util.Map;

/**
 * 前端商品分类服务实现
 */
@Service
public class FrontCategoryServiceImpl implements IFrontCategoryService {

    @Autowired
    private GoodsCateMapper goodsCateMapper;

    @Autowired
    private ImagesHelper imagesHelper;

    @Autowired
    private ConfigHelper configHelper;

    /**
     * 获取商品分类列表
     * @return List<GoodsCategoryVo>
     */
    @Override
    public List<GoodsCategoryVo> getCategoryList() {

        List<GoodsCate> goodsCateList = goodsCateMapper.selectList(new QueryWrapper<GoodsCate>()
                .select("id", "pid", "name", "icon", "level")
                .eq("status", 1)
                .orderByAsc("sort"));

        Map<String, String> storeDomain = configHelper.getStoreUrlMap();
        goodsCateList.forEach(goodsCate -> {
            goodsCate.setIcon(imagesHelper.getGoodsLogoStr(goodsCate.getIcon(), storeDomain));
        });

        return BeanUtil.copyToList(goodsCateList, GoodsCategoryVo.class);
    }
}