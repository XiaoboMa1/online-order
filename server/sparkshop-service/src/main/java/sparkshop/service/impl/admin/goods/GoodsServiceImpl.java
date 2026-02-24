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

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import sparkshop.common.core.PageResult;
import sparkshop.common.enums.DelStatusEnum;
import sparkshop.common.enums.ShowEnum;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.ToolUtils;
import sparkshop.common.utils.TreeTableUtil;
import sparkshop.service.entity.goods.*;
import sparkshop.service.entity.user.UserLabel;
import sparkshop.service.entity.website.ShippingTemplates;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.helper.ImagesHelper;
import sparkshop.service.intefaces.admin.goods.IGoodsService;
import sparkshop.service.mapper.goods.*;
import sparkshop.service.mapper.user.UserLabelMapper;
import sparkshop.service.mapper.website.ShippingTemplatesMapper;
import sparkshop.service.validate.admin.goods.GoodsAddValidate;
import sparkshop.service.validate.admin.goods.GoodsShelfValidate;
import sparkshop.service.vo.admin.goods.*;
import sparkshop.service.vo.admin.user.UserLabelDataVo;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class GoodsServiceImpl implements IGoodsService {

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private GoodsCateMapper goodsCateMapper;

    @Autowired
    private GoodsRuleTplMapper goodsRuleTplMapper;

    @Autowired
    private GoodsRuleMapper goodsRuleMapper;

    @Autowired
    private GoodsAttrTplMapper goodsAttrTplMapper;

    @Autowired
    private UserLabelMapper userLabelMapper;

    @Autowired
    private ShippingTemplatesMapper shippingTemplatesMapper;

    @Autowired
    private ImagesHelper imagesHelper;

    @Autowired
    private GoodsRuleExtendMapper goodsRuleExtendMapper;

    @Autowired
    private GoodsContentMapper goodsContentMapper;

    @Autowired
    private GoodsAttrMapper goodsAttrMapper;

    @Autowired
    private ConfigHelper configHelper;

    /**
     * 商品列表
     * @param queryVo GoodsQueryVo
     * @return PageResult<GoodsVo>
     */
    @Override
    public PageResult<GoodsVo> getGoodsList(GoodsQueryVo queryVo) {

        long pageNo   = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        QueryWrapper<Goods> queryWrapper = new QueryWrapper<>();

        if (!StringUtils.isEmpty(queryVo.getName())) {
            queryWrapper.like("name", queryVo.getName());
        }

        if (queryVo.getType() != null && queryVo.getType() > 0) {
            queryWrapper.like("type", queryVo.getType());
        }

        if (queryVo.getCateId() != null && queryVo.getCateId() > 0) {
            queryWrapper.eq("cate_id", queryVo.getCateId());
        }

        // 销售中
        if (queryVo.getTabType().equals(2)) {
            queryWrapper.eq("is_show", ShowEnum.SHELF.getCode()).eq("is_del", DelStatusEnum.USE.getCode());
        } else if (queryVo.getTabType().equals(3)) { // 仓库中的
            queryWrapper.eq("is_show", ShowEnum.UNSHELF.getCode()).eq("is_del", DelStatusEnum.USE.getCode());
        } else if (queryVo.getTabType().equals(4)) { // 预警中
            queryWrapper.eq("is_show", ShowEnum.SHELF.getCode()).eq("is_del", DelStatusEnum.USE.getCode()).lt("stock", 10);
        } else if (queryVo.getTabType().equals(5)) { // 回收站中
            queryWrapper.eq("is_del", DelStatusEnum.DEL.getCode());
        }

        queryWrapper.orderByDesc("id");
        Page<Goods> goodsRes = goodsMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);

        Map<String, String> storeDomain = configHelper.getStoreUrlMap();
        List<GoodsVo> goodsList = new LinkedList<>();
        for (Goods vo : goodsRes.getRecords()) {
            GoodsVo goods = new GoodsVo();
            BeanUtils.copyProperties(vo, goods);

            // 关联的分类名
            GoodsCate cateInfo = goodsCateMapper.selectById(goods.getCateId());
            goods.setCate(cateInfo.getName());

            goods.setSliderImage(imagesHelper.getGoodsLogo(JSONUtil.toList(vo.getSliderImage(), GoodsImageItemVo.class), storeDomain));

            goodsList.add(goods);
        }

        return PageResult.iPageHandle(goodsRes.getTotal(), pageNo, pageSize, goodsList);
    }

    /**
     * 获取商品添加基础信息
     * @return GoodsAddVo
     */
    @Override
    public GoodsAddVo getGoodsAddInfo() {

        GoodsAddVo goodsAddVo = new GoodsAddVo();

        // 规格信息
        List<GoodsRuleTpl> ruleList = goodsRuleTplMapper.selectList(new QueryWrapper<>());
        List<GoodsAddVo.GoodsRuleSimpleVo> ruleVoList = new LinkedList<>();
        for (GoodsRuleTpl ruleTpl : ruleList) {

            GoodsAddVo.GoodsRuleSimpleVo vo = new GoodsAddVo.GoodsRuleSimpleVo();
            vo.setId(ruleTpl.getId());
            vo.setName(ruleTpl.getName());
            vo.setValue(JSONUtil.toList(ruleTpl.getValue(), GoodsAddVo.GoodsRuleSimpleValueVo.class));

            ruleVoList.add(vo);
        }
        goodsAddVo.setRule(ruleVoList);

        // 商品分类
        List<GoodsCate> cateList = goodsCateMapper.selectList(Wrappers.<GoodsCate>lambdaQuery().eq(GoodsCate::getStatus, 1));
        List<GoodsCateSimpleVo> goodsCateVoList = new LinkedList<>();
        for (GoodsCate cate : cateList) {

            GoodsCateSimpleVo vo = new GoodsCateSimpleVo();
            vo.setId(cate.getId());
            vo.setPid(cate.getPid());
            vo.setName(cate.getName());

            goodsCateVoList.add(vo);
        }

        if (!CollectionUtils.isEmpty(goodsCateVoList)) {
            goodsAddVo.setCate(TreeTableUtil.list2TreeList(goodsCateVoList, "id", "pid", "children"));
        }

        // 商品参数
        List<GoodsAttrTpl> attrList = goodsAttrTplMapper.selectList(new QueryWrapper<>());
        List<GoodsAddVo.GoodsAttrTplSimpleVo> goodsAttrVoList = new LinkedList<>();
        for (GoodsAttrTpl attrTpl : attrList) {

            GoodsAddVo.GoodsAttrTplSimpleVo vo = new GoodsAddVo.GoodsAttrTplSimpleVo();
            vo.setId(attrTpl.getId());
            vo.setName(attrTpl.getName());
            vo.setValue(JSONUtil.toBean(attrTpl.getValue(), GoodsAddVo.GoodsAttrSimpleValueVo.class));

            goodsAttrVoList.add(vo);
        }
        goodsAddVo.setAttr(goodsAttrVoList);

        // 用户标签
        List<UserLabel> labelList = userLabelMapper.selectList(new QueryWrapper<>());
        List<UserLabelDataVo> labelDataVoList = BeanUtil.copyToList(labelList, UserLabelDataVo.class);
        goodsAddVo.setLabel(labelDataVoList);

        // 运费模板
        List<ShippingTemplates> templatesList = shippingTemplatesMapper.selectList(Wrappers.<ShippingTemplates>lambdaQuery()
                .eq(ShippingTemplates::getIsDel, DelStatusEnum.USE.getCode()));
        List<GoodsAddVo.ShippingSimpleVo> shippingSimpleVoList = BeanUtil.copyToList(templatesList, GoodsAddVo.ShippingSimpleVo.class);
        goodsAddVo.setTpl(shippingSimpleVoList);

        return goodsAddVo;
    }

    /**
     * 添加商品
     * @param validate GoodsAddValidate
     */
    @Override
    @Transactional
    public void addGoods(GoodsAddValidate validate) {

        // 检测数据
        checkParam(validate);
        // 处理入库
        goodsTemplate(validate, "add");
    }

    /**
     * 编辑商品
     * @param validate GoodsAddValidate
     */
    @Override
    public void editGoods(GoodsAddValidate validate) {

        // 检测数据
        checkParam(validate);
        // 处理入库
        goodsTemplate(validate, "edit");
    }

    /**
     * 获取编辑基础信息
     * @param id Integer
     * @return GoodsEditVo
     */
    @Override
    public GoodsEditVo getGoodsEditInfo(Integer id) {

        GoodsEditVo goodsEditVo = new GoodsEditVo();
        Map<String, String> storeDomain = configHelper.getStoreUrlMap();

        GoodsAddVo goodsBase = getGoodsAddInfo();
        BeanUtils.copyProperties(goodsBase, goodsEditVo);

        // 商品信息
        Goods goods = goodsMapper.selectById(id);
        goods.setSliderImage(JSONUtil.toJsonStr(imagesHelper.getFullImageList(JSONUtil.toList(goods.getSliderImage(), GoodsImageItemVo.class), storeDomain)));
        goodsEditVo.setInfo(goods);

        // 商品规格
        GoodsRule goodsRule = goodsRuleMapper.selectOne(Wrappers.<GoodsRule>lambdaQuery().eq(GoodsRule::getGoodsId, id).last("limit 1"));
        goodsEditVo.setRuleData(goodsRule);

        // 商品规格扩展信息
        List<GoodsRuleExtend> goodsRuleExtend = goodsRuleExtendMapper.selectList(Wrappers.<GoodsRuleExtend>lambdaQuery().eq(GoodsRuleExtend::getGoodsId, id));
        if (!CollectionUtils.isEmpty(goodsRuleExtend)) {

            for (GoodsRuleExtend ruleExtend : goodsRuleExtend) {
                ruleExtend.setImage(JSONUtil.toJsonStr(imagesHelper.getFullImageOneObject(ruleExtend.getImage(), storeDomain)));
            }
        }
        goodsEditVo.setExtend(goodsRuleExtend);

        // 商品详情
        GoodsContent goodsContent = goodsContentMapper.selectOne(Wrappers.<GoodsContent>lambdaQuery().eq(GoodsContent::getGoodsId, id));
        goodsEditVo.setContent(goodsContent);

        // 商品参数
        List<GoodsAttr> goodsAttrList = goodsAttrMapper.selectList(Wrappers.<GoodsAttr>lambdaQuery().eq(GoodsAttr::getGoodsId, id));
        goodsEditVo.setAttrData(goodsAttrList);

        return goodsEditVo;
    }

    /**
     * 上下架商品
     * @param validate GoodsShelfValidate
     */
    @Override
    public void shelfGoods(GoodsShelfValidate validate) {

        Goods goods = new Goods();
        goods.setIsShow(validate.getIsShow());
        goodsMapper.update(goods, Wrappers.<Goods>lambdaQuery().in(Goods::getId, validate.getIds()));
    }

    /**
     * 删除商品
     * @param id Integer
     */
    @Override
    public void delGoods(Integer id) {

        Goods goods = new Goods();
        goods.setIsShow(ShowEnum.UNSHELF.getCode()); // 下架
        goods.setIsDel(DelStatusEnum.DEL.getCode());
        goods.setId(id);

        goodsMapper.updateById(goods);
    }

    /**
     * 恢复商品
     * @param id Integer
     */
    @Override
    public void removeGoods(Integer id) {

        Goods goods = new Goods();
        goods.setIsDel(DelStatusEnum.USE.getCode());
        goods.setId(id);

        goodsMapper.updateById(goods);
    }

    /**
     * 商品操作模板
     * @param validate GoodsAddValidate
     * @param mode String
     */
    private void goodsTemplate(GoodsAddValidate validate, String mode) {

        // 处理基础数据
        Integer goodsId = dealBase(validate, mode);

        if (mode.equals("add")) {
            validate.setId(goodsId);
        }

        // 处理规格数据
        dealRule(validate, mode);
        // 处理商品内容
        dealContent(validate, mode);
        // 处理物流
        dealExpress(validate);
        // 处理其他信息
        dealOther(validate, mode);
    }

    /**
     * 处理基础数据
     * @param validate GoodsAddValidate
     */
    private Integer dealBase(GoodsAddValidate validate, String mode) {

        // 检测商品的唯一性
        Goods goodsInfo;
        if (mode.equals("edit")) {
            goodsInfo = goodsMapper.selectOne(Wrappers.<Goods>lambdaQuery()
                    .eq(Goods::getName, validate.getName())
                    .eq(Goods::getCateId, validate.getCateId())
                    .ne(Goods::getId, validate.getId())
                    .eq(Goods::getIsDel, 2)
                    .last("limit 1")
            );
        } else {
            goodsInfo = goodsMapper.selectOne(Wrappers.<Goods>lambdaQuery()
                    .eq(Goods::getName, validate.getName())
                    .eq(Goods::getCateId, validate.getCateId())
                    .eq(Goods::getIsDel, 2)
                    .last("limit 1")
            );
        }

        if (goodsInfo != null) {
            throw new BusinessException("该商品已经存在");
        }

        Integer goodsId;
        Goods goodsData = new Goods();
        if (mode.equals("edit")) {
            goodsData = goodsMapper.selectById(validate.getId());
        }

        goodsData.setType(validate.getType());
        goodsData.setName(validate.getName());
        goodsData.setSubName(validate.getSubName());
        goodsData.setCateId(validate.getCateId());
        goodsData.setUnit(validate.getUnit());
        goodsData.setSliderImage(JSONUtil.toJsonStr(imagesHelper.getSimpleImage(validate.getSliderImage())));
        goodsData.setIsShow(validate.getIsShow());

        if (mode.equals("edit")) {

            goodsData.setUpdateTime(ToolUtils.nowDateTime());
            goodsMapper.updateById(goodsData);
            goodsId = validate.getId();
        } else {
            goodsData.setCreateTime(ToolUtils.nowDateTime());
            goodsMapper.insert(goodsData);
            goodsId = goodsData.getId();
        }

        return goodsId;
    }

    /**
     * 处理规格数据
     * @param validate GoodsAddValidate
     */
    private void dealRule(GoodsAddValidate validate, String mode) {

        Integer goodsStock = 0;
        List<BigDecimal> priceList = new LinkedList<>();
        List<BigDecimal> originalPriceList = new LinkedList<>();

        // 如果是多规格
        if (validate.getSpec().equals(2)) {

            GoodsRule goodsRule = new GoodsRule();
            goodsRule.setGoodsId(validate.getId());
            goodsRule.setRule(JSONUtil.toJsonStr(validate.getPreItem()));

            if (mode.equals("edit")) {

                GoodsRule goodRuleData = goodsRuleMapper.selectOne(Wrappers.<GoodsRule>lambdaQuery()
                        .eq(GoodsRule::getGoodsId, validate.getId())
                        .last("limit 1"));
                if (goodRuleData == null) {
                    goodsRuleMapper.insert(goodsRule);
                } else {
                    goodRuleData.setRule(JSONUtil.toJsonStr(validate.getPreItem()));
                    goodsRuleMapper.updateById(goodRuleData);
                }
            } else {
                goodsRuleMapper.insert(goodsRule);
            }

            List<GoodsRuleExtend> itemsList = new LinkedList<>();
            for (GoodsAddValidate.RuleValueItem valueItem : validate.getFinalData()) {

                GoodsRuleExtend extend = new GoodsRuleExtend();
                extend.setSku(String.join("※", valueItem.getSku()));
                extend.setGoodsId(validate.getId());
                extend.setUnique(IdUtil.simpleUUID());
                extend.setPrice(valueItem.getPrice());
                extend.setStock(validate.getStock());
                extend.setImage(JSONUtil.toJsonStr(imagesHelper.getSimpleImageOne(valueItem.getImage())));
                extend.setCostPrice(valueItem.getCostPrice());
                extend.setOriginalPrice(valueItem.getOriginalPrice());
                extend.setWeight(valueItem.getWeight());
                extend.setVolume(valueItem.getVolume());
                extend.setSpu(valueItem.getSpu());
                extend.setCreateTime(ToolUtils.nowDateTime());

                goodsStock += valueItem.getStock();
                priceList.add(valueItem.getPrice());
                originalPriceList.add(valueItem.getOriginalPrice());

                itemsList.add(extend);
            }

            if (mode.equals("edit")) {

                // 规则存的则更新，新增的插入，多余的删除
                List<GoodsRuleExtend> ruleExtendList = goodsRuleExtendMapper.selectList(Wrappers.<GoodsRuleExtend>lambdaQuery()
                        .eq(GoodsRuleExtend::getGoodsId, validate.getId())
                );

                Map<String, Integer> sku2Id = ruleExtendList.stream()
                        .collect(Collectors.toMap(
                            GoodsRuleExtend::getSku,
                            GoodsRuleExtend::getId,
                            (existingId, newId) -> existingId  // 如果有重复的SKU，保留第一个ID
                        ));

                // 需要新增的数据
                List<GoodsRuleExtend> needInsertData = new LinkedList<>();

                for (GoodsRuleExtend item : itemsList) {

                    if (sku2Id.get(item.getSku()) == null) {
                        needInsertData.add(item);
                    } else {
                        // 存在的，更新
                        GoodsRuleExtend itemGoodsRuleExtend = goodsRuleExtendMapper.selectById(sku2Id.get(item.getSku()));
                        Integer originalId = itemGoodsRuleExtend.getId(); // 保存原始ID
                        BeanUtils.copyProperties(item, itemGoodsRuleExtend);
                        itemGoodsRuleExtend.setId(originalId); // 恢复ID，防止被覆盖为null
                        goodsRuleExtendMapper.updateById(itemGoodsRuleExtend);
                        sku2Id.remove(item.getSku());
                    }
                }

                // 本次新增的插入
                if (!needInsertData.isEmpty()) {
                    goodsRuleExtendMapper.insertBatch(needInsertData);
                }

                // 已经删除的，则删掉
                if (!sku2Id.isEmpty()) {
                    goodsRuleExtendMapper.deleteByIds(sku2Id.values().stream().toList());
                }
            } else {
                goodsRuleExtendMapper.insertBatch(itemsList);
            }
        }

        // 完善商品的价格信息
        Goods goodsData = goodsMapper.selectById(validate.getId());
        goodsData.setSpec(validate.getSpec());
        goodsData.setPrice(validate.getPrice());
        goodsData.setCostPrice(validate.getCostPrice());
        goodsData.setOriginalPrice(validate.getOriginalPrice());
        goodsData.setStock(validate.getStock());
        goodsData.setSpu(validate.getSpu());
        goodsData.setWeight(validate.getWeight());
        goodsData.setVolume(validate.getVolume());

        // 如果是多规格，则取规格中最小的值去渲染页面中的数据
        if (validate.getSpec().equals(2)) {
            goodsData.setStock(goodsStock);
            goodsData.setPrice(Collections.min(priceList));
            goodsData.setOriginalPrice(Collections.min(originalPriceList));
        }

        goodsMapper.updateById(goodsData);
    }

    /**
     * 处理商品内容
     * @param validate GoodsAddValidate
     */
    private void dealContent(GoodsAddValidate validate, String mode) {

        GoodsContent goodsContent = new GoodsContent();
        if (mode.equals("edit")) {
            goodsContent = goodsContentMapper.selectOne(Wrappers.<GoodsContent>lambdaQuery()
                    .eq(GoodsContent::getGoodsId, validate.getId()).last("limit 1"));
        }
        goodsContent.setGoodsId(validate.getId());
        goodsContent.setContent(validate.getContent());

        if (mode.equals("edit")) {
            goodsContentMapper.updateById(goodsContent);
        } else {
            goodsContentMapper.insert(goodsContent);
        }
    }

    /**
     * 处理物流
     * @param validate GoodsAddValidate
     */
    private void dealExpress(GoodsAddValidate validate) {

        Goods goodsData = goodsMapper.selectById(validate.getId());
        goodsData.setFreight(validate.getFreight());
        goodsData.setPostage(validate.getPostage());
        goodsData.setShippingTplId(validate.getShippingTplId());

        goodsMapper.updateById(goodsData);
    }

    /**
     * 处理其他信息
     * @param validate GoodsAddValidate
     */
    private void dealOther(GoodsAddValidate validate, String mode) {

        Goods goodsData = goodsMapper.selectById(validate.getId());
        goodsData.setSeoTitle(validate.getSeoTitle());
        goodsData.setSeoKeywords(validate.getSeoKeywords());
        goodsData.setSeoDesc(validate.getSeoDesc());
        goodsData.setIsHot(validate.getIsHot());
        goodsData.setIsRecommend(validate.getIsRecommend());
        goodsData.setIsNew(validate.getIsNew());
        goodsData.setUserLabel(validate.getLabelId());

        goodsMapper.updateById(goodsData);

        if (validate.getAttrTplId() != null || validate.getAttrItem() != null) {

            List<GoodsAttr> goodsAttrList = new LinkedList<>();
            for (int i = 0; i < validate.getAttrItem().size(); i++) {

                GoodsAttr goodsAttr = new GoodsAttr();
                goodsAttr.setGoodsId(validate.getId());
                goodsAttr.setName(validate.getAttrItem().get(i));
                goodsAttr.setValue(validate.getAttrValue().get(i));
                goodsAttr.setCreateTime(ToolUtils.nowDateTime());

                goodsAttrList.add(goodsAttr);
            }

            if (mode.equals("edit")) {
                goodsAttrMapper.delete(Wrappers.<GoodsAttr>lambdaQuery().eq(GoodsAttr::getGoodsId, validate.getId()));
            }

            if (!CollectionUtils.isEmpty(goodsAttrList)) {
                goodsAttrMapper.insertBatch(goodsAttrList);
            }
        }
    }

    /**
     * 检测参数
     * @param validate GoodsAddValidate
     */
    private void checkParam(GoodsAddValidate validate) {

        if (validate.getCateId() == null) {
            throw new BusinessException("请选择商品分类");
        }

        // 单规格
        if (validate.getSpec().equals(1)) {

            if (validate.getPrice() == null || validate.getPrice().compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException("请输入大于等于0的售价");
            }

            if (validate.getStock() == null || validate.getStock() < 0) {
                throw new BusinessException("请输入大于等于0的库存");
            }
        } else { // 多规格

            if (validate.getFinalData() == null || CollectionUtils.isEmpty(validate.getFinalData())) {
                throw new BusinessException("请生成商品规格");
            }

            for (GoodsAddValidate.RuleValueItem item : validate.getFinalData()) {

                if (item.getPrice() == null || item.getPrice().compareTo(BigDecimal.ZERO) < 0) {
                    throw new BusinessException("规格售价要大于等于0元");
                }

                if (item.getStock() == null || item.getStock() < 0) {
                    throw new BusinessException("规格库存要大于等于0");
                }

                StringBuilder skuStr = new StringBuilder();
                for (String sku : item.getSku()) {
                    skuStr.append(sku).append(',');
                }

                if (skuStr.substring(0, skuStr.length() - 1).length() > 128) {
                    throw new BusinessException("规格名过长");
                }
            }
        }

        if (validate.getFreight().equals(1) && (validate.getPostage() == null ||
                validate.getPostage().compareTo(BigDecimal.ZERO) < 0)) {
            throw new BusinessException("请设置大于等于0的邮费");
        }

        if (validate.getAttrTplId() != null || !validate.getAttrItem().isEmpty()) {

            if (validate.getAttrItem().size() != validate.getAttrValue().size()) {
                throw new BusinessException("商品参数值存在空值，请认真检查");
            }
        }
    }
}