// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.admin.goods;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.StringUtils;
import sparkshop.common.utils.ToolUtils;
import sparkshop.common.utils.TreeTableUtil;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.helper.ImagesHelper;
import sparkshop.service.intefaces.admin.goods.IGoodsCateService;
import sparkshop.service.entity.goods.Goods;
import sparkshop.service.entity.goods.GoodsCate;
import sparkshop.service.mapper.goods.GoodsCateMapper;
import sparkshop.service.mapper.goods.GoodsMapper;
import sparkshop.service.validate.admin.goods.GoodsAddValidate;
import sparkshop.service.validate.admin.goods.GoodsCateAddValidate;
import sparkshop.service.validate.admin.goods.GoodsCateEditValidate;
import sparkshop.service.vo.admin.goods.GoodsCateInfoVo;
import sparkshop.service.vo.admin.goods.GoodsCateVo;
import sparkshop.service.vo.admin.goods.GoodsImageItemVo;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

@Service
public class GoodsCateServiceImpl implements IGoodsCateService {

    @Autowired
    private GoodsCateMapper goodsCateMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private ImagesHelper imagesHelper;

    @Autowired
    private ConfigHelper configHelper;

    /**
     * 商品分类列表
     * @return List<GoodsCateVo>
     */
    @Override
    public List<GoodsCateVo> getCateList() {

        List<GoodsCate> selectCateList = goodsCateMapper.selectList(new QueryWrapper<GoodsCate>()
                        .select("id,pid,level,name,sub_name,`desc`,icon,big_pic,`sort`,is_recommend,status,seo_title," +
                                "seo_desc,seo_keywords,create_time,update_time")
                        .orderByDesc("sort"));
        List<GoodsCateVo> selectCateListVo = new LinkedList<>();

        Map<String, String> domainMap = configHelper.getStoreUrlMap();
        for (GoodsCate goodsCate : selectCateList) {
            GoodsCateVo goodsCateVo = new GoodsCateVo();
            BeanUtils.copyProperties(goodsCate, goodsCateVo);

            goodsCateVo.setIcon(imagesHelper.getFullImageOneUrl(goodsCate.getIcon(), domainMap));

            selectCateListVo.add(goodsCateVo);
        }

        List<GoodsCateVo> cateList = TreeTableUtil.list2TreeList(selectCateListVo, "id", "pid", "children");

        // 重新根据sort 排序
        for (GoodsCateVo cateVo : cateList) {
            if (cateVo.getChildren() != null) {
                cateVo.setChildren(ListUtil.sortByProperty(cateVo.getChildren(), "sort"));
            }
        }

        return cateList;
    }

    /**
     * 添加商品分类
     * @param validate GoodsCateAddValidate
     */
    @Override
    public void addCate(GoodsCateAddValidate validate) {

        if (validate.getIcon() == null) {
            throw new BusinessException("图标不能为空");
        }

        GoodsCate goodsCate = new GoodsCate();
        BeanUtils.copyProperties(validate, goodsCate);
        int level = 1;
        if (!validate.getPid().equals(0)) {
            level = 2;
        }
        goodsCate.setLevel(level);

        // 简化图片
        goodsCate.setIcon(JSONUtil.toJsonStr(imagesHelper.getSimpleImageOne(validate.getIcon())));
        if (validate.getBigPic() != null) {
            goodsCate.setBigPic(JSONUtil.toJsonStr(imagesHelper.getSimpleImageOne(validate.getBigPic())));
        }
        goodsCate.setCreateTime(ToolUtils.nowDateTime());

        goodsCateMapper.insert(goodsCate);
    }

    /**
     * 添加商品分类
     * @param validate GoodsCateEditValidate
     */
    @Override
    public void editCate(GoodsCateEditValidate validate) {

        if (validate.getIcon() == null) {
            throw new BusinessException("图标不能为空");
        }

        GoodsCate goodsCate = new GoodsCate();
        BeanUtils.copyProperties(validate, goodsCate);
        int level = 1;
        if (!validate.getPid().equals(0)) {
            level = 2;
        }
        goodsCate.setLevel(level);
        // 简化图片
        goodsCate.setIcon(JSONUtil.toJsonStr(imagesHelper.getSimpleImageOne(validate.getIcon())));
        if (validate.getBigPic() != null) {
            goodsCate.setBigPic(JSONUtil.toJsonStr(imagesHelper.getSimpleImageOne(validate.getBigPic())));
        }
        goodsCate.setUpdateTime(ToolUtils.nowDateTime());

        goodsCateMapper.updateById(goodsCate);
    }

    /**
     * 获取分类详情
     * @param id Integer
     * @return GoodsCateInfoVo
     */
    @Override
    public GoodsCateInfoVo getCateInfo(Integer id) {

        GoodsCate goodsCate = goodsCateMapper.selectOne(new QueryWrapper<GoodsCate>().eq("id", id));

        GoodsCateVo vo = new GoodsCateVo();
        BeanUtils.copyProperties(goodsCate, vo);

        // 格式化小图片
        Map<String, String> domainMap = configHelper.getStoreUrlMap();
        vo.setIcon(imagesHelper.getFullImageOneStr(goodsCate.getIcon(), domainMap));

        // 格式化大图片
        if (!vo.getBigPic().isBlank()) {
            vo.setBigPic(imagesHelper.getFullImageOneStr(vo.getBigPic(), domainMap));
        }

        GoodsCateInfoVo info = new GoodsCateInfoVo();
        info.setInfo(vo);

        // 查询名称
        String pName = "顶级分类";
        if (!goodsCate.getPid().equals(0)) {
            GoodsCate cateInfo = goodsCateMapper.selectOne(new QueryWrapper<GoodsCate>().eq("id", goodsCate.getPid()));
            if (!StringUtils.isEmpty(cateInfo.getName())) {
                pName = cateInfo.getName();
            }
        }
        info.setPName(pName);

        return info;
    }

    /**
     * 删除分类
     * @param id Integer
     */
    @Override
    public void delCate(Integer id) {

        List<Goods> goodsList = goodsMapper.selectList(Wrappers.<Goods>lambdaQuery()
                .eq(Goods::getCateId, id));
        if (!CollectionUtils.isEmpty(goodsList)) {
            throw new BusinessException("该分类已被使用无法删除");
        }

        GoodsCate goodsCateInfo = goodsCateMapper.selectOne(Wrappers.<GoodsCate>lambdaQuery().eq(GoodsCate::getPid, id).last("limit 1"));
        if (goodsCateInfo != null) {
            throw new BusinessException("该分类下有子分类不可删除");
        }

        goodsCateMapper.deleteById(id);
    }
}
