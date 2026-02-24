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

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.core.PageResult;
import sparkshop.service.entity.goods.GoodsAttrTpl;
import sparkshop.service.intefaces.admin.goods.IGoodsAttrTplService;
import sparkshop.service.mapper.goods.GoodsAttrTplMapper;
import sparkshop.service.validate.admin.goods.GoodsAttrTplValidate;
import sparkshop.service.vo.admin.goods.GoodsAttrTplVo;
import sparkshop.service.vo.common.ComQueryVo;

import java.util.LinkedList;
import java.util.List;

@Service
public class GoodsAttrTplServiceImpl implements IGoodsAttrTplService {

    @Autowired
    private GoodsAttrTplMapper goodsAttrTplMapper;

    /**
     * 商户参数模板列表
     * @param queryVo ComQueryVo
     * @return PageResult<GoodsAttrTplVo>
     */
    @Override
    public PageResult<GoodsAttrTplVo> getGoodsAttrTplList(ComQueryVo queryVo) {

        long pageNo   = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        // 查出数据库原始数据
        QueryWrapper<GoodsAttrTpl> queryWrapper = new QueryWrapper<>();
        if (!StringUtils.isEmpty(queryVo.getName())) {
            queryWrapper.like("name", queryVo.getName());
        }
        queryWrapper.orderByDesc("id");
        Page<GoodsAttrTpl> goodsAttrRes = goodsAttrTplMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);

        // 转可输出vo
        List<GoodsAttrTplVo> goodsAttrTplList = new LinkedList<>();
        for (GoodsAttrTpl vo : goodsAttrRes.getRecords()) {
            GoodsAttrTplVo attr = new GoodsAttrTplVo();
            BeanUtils.copyProperties(vo, attr);

            GoodsAttrTplValidate attrValidate = JSONUtil.toBean(attr.getValue(), GoodsAttrTplValidate.class);
            attr.setAttr(attrValidate);

            goodsAttrTplList.add(attr);
        }

        // 包装成分页
        return PageResult.iPageHandle(goodsAttrRes.getTotal(), pageNo, pageSize, goodsAttrTplList);
    }

    /**
     * 添加商品参数
     * @param validate GoodsAttrTplValidate
     */
    @Override
    public void addGoodsAttrTpl(GoodsAttrTplValidate validate) {

        GoodsAttrTpl goodsAttrTpl = new GoodsAttrTpl();
        goodsAttrTpl.setName(validate.getName());
        goodsAttrTpl.setValue(JSON.toJSONString(validate));

        goodsAttrTplMapper.insert(goodsAttrTpl);
    }

    /**
     * 编辑商品参数 GoodsAttrTplValidate
     * @param validate GoodsAttrTplValidate
     */
    @Override
    public void editGoodsAttrTpl(GoodsAttrTplValidate validate) {
        GoodsAttrTpl goodsAttrTpl = new GoodsAttrTpl();
        goodsAttrTpl.setId(validate.getId());
        goodsAttrTpl.setName(validate.getName());
        goodsAttrTpl.setValue(JSON.toJSONString(validate));

        goodsAttrTplMapper.updateById(goodsAttrTpl);
    }

    /**
     * 删除商品参数
     * @param id Integer
     */
    @Override
    public void delGoodsAttrTpl(Integer id) {
        goodsAttrTplMapper.deleteById(id);
    }
}
