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

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.core.PageResult;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.StringUtils;
import sparkshop.service.entity.goods.Goods;
import sparkshop.service.entity.goods.GoodsRule;
import sparkshop.service.entity.goods.GoodsRuleExtend;
import sparkshop.service.entity.goods.GoodsRuleTpl;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.helper.ImagesHelper;
import sparkshop.service.intefaces.admin.goods.IGoodsRuleService;
import sparkshop.service.mapper.goods.GoodsMapper;
import sparkshop.service.mapper.goods.GoodsRuleExtendMapper;
import sparkshop.service.mapper.goods.GoodsRuleMapper;
import sparkshop.service.mapper.goods.GoodsRuleTplMapper;
import sparkshop.service.vo.admin.goods.*;
import sparkshop.service.validate.admin.goods.GoodsRuleTplValidate;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

@Service
public class GoodsRuleServiceImpl implements IGoodsRuleService {

    @Autowired
    private GoodsRuleTplMapper goodsRuleTplMapper;

    @Autowired
    private GoodsRuleMapper goodsRuleMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private GoodsRuleExtendMapper goodsRuleExtendMapper;

    @Autowired
    private ImagesHelper imagesHelper;

    @Autowired
    private ConfigHelper configHelper;

    /**
     * 商品规格模板
     * @param queryVo GoodsRuleQueryVo
     * @return PageResult<GoodsRuleTplVo>
     */
    @Override
    public PageResult<GoodsRuleTplVo> getRuleList(GoodsRuleQueryVo queryVo) {

        long pageNo   = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        // 查出数据库原始数据
        QueryWrapper<GoodsRuleTpl> queryWrapper = new QueryWrapper<>();
        if (!StringUtils.isEmpty(queryVo.getName())) {
            queryWrapper.like("name", queryVo.getName());
        }
        queryWrapper.orderByDesc("id");
        Page<GoodsRuleTpl> goodsRuleList = goodsRuleTplMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);

        // 转可输出vo
        List<GoodsRuleTplVo> goodsRuleTolList = new LinkedList<>();
        for (GoodsRuleTpl vo : goodsRuleList.getRecords()) {
            GoodsRuleTplVo rule = new GoodsRuleTplVo();
            BeanUtils.copyProperties(vo, rule);

            JSONArray jsonArray = JSONUtil.parseArray(rule.getValue());
            List<GoodsRuleItemVo> ruleItemList = JSONUtil.toList(jsonArray, GoodsRuleItemVo.class);

            StringBuilder title = new StringBuilder();
            StringBuilder items = new StringBuilder();
            for (GoodsRuleItemVo item : ruleItemList) {

                title.append(item.getTitle()).append(",");
                items.append(String.join(",", item.getItem())).append(" | ");
            }
            title.deleteCharAt(title.length() - 1);
            rule.setTitle(title.toString());
            rule.setItem(items.toString());

            goodsRuleTolList.add(rule);
        }

        // 包装成分页
        return PageResult.iPageHandle(goodsRuleList.getTotal(), pageNo, pageSize, goodsRuleTolList);
    }

    /**
     * 新增商品规格
     * @param validate GoodsRuleTplValidate
     */
    @Override
    public void addGoodRule(GoodsRuleTplValidate validate) {

        GoodsRuleTpl goodsRuleInfo = goodsRuleTplMapper.selectOne(new QueryWrapper<GoodsRuleTpl>().eq("name", validate.getName()));
        if (goodsRuleInfo != null) {
            throw new BusinessException("该规格已经存在");
        }

        List<GoodsRuleItemVo> value = new LinkedList<>();
        Map<String, Integer> uniqueItemName = new HashMap<>();

        for (GoodsRuleItemVo item : validate.getRuleItem()) {
            if (uniqueItemName.get(item.getTitle()) != null && uniqueItemName.get(item.getTitle()).equals(1)) {
                throw new BusinessException("规则名" + item.getTitle() + "已经存在");
            }

            if (item.getItem() == null) {
                throw new BusinessException("规则名" + item.getTitle() + "的规则值缺失，请补充");
            }

            int itemsLen = item.getItem().size();
            List<String> itemStr = item.getItem();
            itemStr.removeIf(s -> s == null || s.isEmpty() || s.trim().isEmpty());

            if (itemsLen > itemStr.size()) {
                throw new BusinessException("规则名" + item.getTitle() + "的规则值重复，请认真检查");
            }

            uniqueItemName.put(item.getTitle(), 1);
            value.add(item);
        }

        GoodsRuleTpl tpl = new GoodsRuleTpl();
        tpl.setName(validate.getName());
        tpl.setValue(JSON.toJSONString(value));

        goodsRuleTplMapper.insert(tpl);
    }

    /**
     * 编辑商品规格
     * @param validate GoodsRuleTplValidate
     */
    @Override
    public void editGoodRule(GoodsRuleTplValidate validate) {

        GoodsRuleTpl goodsRuleInfo = goodsRuleTplMapper.selectOne(new QueryWrapper<GoodsRuleTpl>()
                .eq("name", validate.getName())
                .ne("id", validate.getId())
        );
        if (goodsRuleInfo != null) {
            throw new BusinessException("该规格已经存在");
        }

        List<GoodsRuleItemVo> value = new LinkedList<>();
        Map<String, Integer> uniqueItemName = new HashMap<>();

        for (GoodsRuleItemVo item : validate.getRuleItem()) {
            if (uniqueItemName.get(item.getTitle()) != null && uniqueItemName.get(item.getTitle()).equals(1)) {
                throw new BusinessException("规则名" + item.getTitle() + "已经存在");
            }

            if (item.getItem() == null) {
                throw new BusinessException("规则名" + item.getTitle() + "的规则值缺失，请补充");
            }

            int itemsLen = item.getItem().size();
            List<String> itemStr = item.getItem();
            itemStr.removeIf(s -> s == null || s.isEmpty() || s.trim().isEmpty());

            if (itemsLen > itemStr.size()) {
                throw new BusinessException("规则名" + item.getTitle() + "的规则值重复，请认真检查");
            }

            uniqueItemName.put(item.getTitle(), 1);
            value.add(item);
        }

        GoodsRuleTpl tpl = new GoodsRuleTpl();
        tpl.setId(validate.getId());
        tpl.setName(validate.getName());
        tpl.setValue(JSON.toJSONString(value));

        goodsRuleTplMapper.updateById(tpl);
    }

    /**
     * 删除商品规格
     * @param id Integer
     */
    @Override
    public void delGoodRule(Integer id) {
        goodsRuleTplMapper.deleteById(id);
    }

    /**
     * 根据商品id获取规格
     * @param goodsId Integer
     * @return GoodsRuleReturnVo
     */
    @Override
    public GoodsRuleReturnVo getRuleByGoodsId(Integer goodsId) {

        GoodsRuleReturnVo returnVo = new GoodsRuleReturnVo();
        GoodsRule ruleData = goodsRuleMapper.selectOne(Wrappers.<GoodsRule>lambdaQuery()
                .eq(GoodsRule::getGoodsId, goodsId).last("limit 1"));
        returnVo.setRuleData(ruleData);

        Goods goodsInfo = goodsMapper.selectById(goodsId);
        GoodsRuleReturnVo.GoodsInfo goodsData = new GoodsRuleReturnVo.GoodsInfo();
        goodsData.setStock(goodsInfo.getStock());
        returnVo.setGoodsInfo(goodsData);

        Map<String, String> storeDomain = configHelper.getStoreUrlMap();
        List<GoodsRuleExtend> goodsRuleExtend = goodsRuleExtendMapper.selectList(Wrappers.<GoodsRuleExtend>lambdaQuery()
                .eq(GoodsRuleExtend::getGoodsId, goodsId));
        List<GoodsRuleExtend> formatedGoodsRuleExtend = new LinkedList<>();
        for (GoodsRuleExtend item : goodsRuleExtend) {
            item.setImage(imagesHelper.getGoodsLogoStr(item.getImage(), storeDomain));
            formatedGoodsRuleExtend.add(item);
        }
        returnVo.setExtend(formatedGoodsRuleExtend);

        return returnVo;
    }
}
