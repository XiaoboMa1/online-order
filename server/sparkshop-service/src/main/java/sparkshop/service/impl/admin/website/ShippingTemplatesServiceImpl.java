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

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sparkshop.common.core.PageResult;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.setting.SetCity;
import sparkshop.service.entity.website.ShippingTemplates;
import sparkshop.service.entity.website.ShippingTemplatesRegion;
import sparkshop.service.intefaces.admin.website.IShippingTemplatesService;
import sparkshop.service.mapper.setting.SetCityMapper;
import sparkshop.service.mapper.website.ShippingTemplatesMapper;
import sparkshop.service.mapper.website.ShippingTemplatesRegionMapper;
import sparkshop.service.validate.admin.system.ShippingTemplatesValidate;
import sparkshop.service.vo.admin.system.ShippingInfoVo;
import sparkshop.service.vo.admin.system.ShippingTemplatesVo;
import sparkshop.service.vo.common.ComQueryVo;

import java.math.BigDecimal;
import java.util.*;

@Service
public class ShippingTemplatesServiceImpl implements IShippingTemplatesService {

    @Autowired
    private ShippingTemplatesMapper shippingTemplatesMapper;

    @Autowired
    private ShippingTemplatesRegionMapper shippingTemplatesRegionMapper;

    @Autowired
    private SetCityMapper setCityMapper;

    /**
     * 获取运费模板列表
     * @param queryVo ComQueryVo
     * @return PageResult<ShippingTemplates>
     */
    @Override
    public PageResult<ShippingTemplatesVo> getShippingTplList(ComQueryVo queryVo) {

        long pageNo   = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        // 查出数据库原始数据
        QueryWrapper<ShippingTemplates> queryWrapper = new QueryWrapper<>();
        if (!StringUtils.isEmpty(queryVo.getName())) {
            queryWrapper.like("name", queryVo.getName());
        }
        queryWrapper.orderByDesc("id");
        Page<ShippingTemplates> tplRes = shippingTemplatesMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);
        // 转可输出vo
        List<ShippingTemplatesVo> tplList = BeanUtil.copyToList(tplRes.getRecords(), ShippingTemplatesVo.class);

        // 包装成分页
        return PageResult.iPageHandle(tplRes.getTotal(), pageNo, pageSize, tplList);
    }

    /**
     * 添加模板
     * @param validate ShippingTemplatesValidate
     */
    @Override
    @Transactional
    public void addShippingTpl(ShippingTemplatesValidate validate) {

        checkParam(validate);
        operateData(validate, 1);
    }

    /**
     * 编辑模板
     * @param validate ShippingTemplatesValidate
     */
    @Override
    @Transactional
    public void editShippingTpl(ShippingTemplatesValidate validate) {

        checkParam(validate);
        operateData(validate, 2);
    }

    /**
     * 删除模板
     * @param id Integer
     */
    @Override
    public void delShippingTpl(Integer id) {

        ShippingTemplates tplParam = new ShippingTemplates();
        tplParam.setId(id);
        tplParam.setIsDel(2);

        shippingTemplatesMapper.updateById(tplParam);
    }

    /**
     * 获取模板信息
     * @param id Integer
     * @return ShippingInfoVo
     */
    @Override
    public ShippingInfoVo getShippingInfo(Integer id) {

        ShippingInfoVo returnVo = new ShippingInfoVo();

        List<ShippingTemplatesRegion> extendList = shippingTemplatesRegionMapper
                .selectList(Wrappers.<ShippingTemplatesRegion>lambdaQuery().eq(ShippingTemplatesRegion::getTplId, id));

        List<ShippingInfoVo.countryVo> extend = new LinkedList<>();
        for (ShippingTemplatesRegion item : extendList) {

            ShippingInfoVo.countryVo country = new ShippingInfoVo.countryVo();
            // 全国数据
            if (item.getProvinceId().equals(0) && item.getCityId().equals(0)) {

                BeanUtils.copyProperties(item, country);
                returnVo.setCountry(country);
            } else {

                SetCity provinceInfo = setCityMapper.selectOne(Wrappers.<SetCity>lambdaQuery()
                        .eq(SetCity::getId, item.getProvinceId()).last("limit 1"));
                SetCity cityInfo = setCityMapper.selectOne(Wrappers.<SetCity>lambdaQuery()
                        .eq(SetCity::getId, item.getCityId()).last("limit 1"));

                BeanUtils.copyProperties(item, country);
                country.setProvince(provinceInfo);
                country.setCity(cityInfo);

                extend.add(country);
            }
        }

        // 整理模板数据
        Map<String, List<ShippingInfoVo.countryVo>> extendMap = new HashMap<>();
        for (ShippingInfoVo.countryVo item : extend) {

            List<ShippingInfoVo.countryVo> val = extendMap.get(item.getUniqid());
            if (val == null) {
                val = new LinkedList<>();
            }

            val.add(item);
            extendMap.put(item.getUniqid(), val);
        }
        returnVo.setExtend(formatShowParam(extendMap));

        // 模板信息
        returnVo.setInfo(shippingTemplatesMapper.selectOne(Wrappers.<ShippingTemplates>lambdaQuery()
                .eq(ShippingTemplates::getId, id)));

        return returnVo;
    }

    /**
     * 检测入参
     * @param validate ShippingTemplatesValidate
     */
    private void checkParam(ShippingTemplatesValidate validate) {

        String text = "";
        String text2 = "";

        if (validate.getType().equals(1)) {
            text = "首重";
            text2 = "续件重";
        } else if (validate.getType().equals(2)) {
            text = "首件";
            text2 = "续件个数";
        } else {
            text = "首体积";
            text2 = "续件体积";
        }

        // 校验无效值
        List<String> first = validate.getFirst().stream()
                .filter(str -> str != null && !str.isEmpty())
                .toList();

        if (first.size() != validate.getFirst().size()) {
            throw new BusinessException(text + "数量必须大于0");
        }

        List<String> continueNum = validate.getContinueNum().stream()
                .filter(str -> str != null && !str.isEmpty())
                .toList();

        if (continueNum.size() != validate.getContinueNum().size()) {
            throw new BusinessException(text2 + "数量必须大于0");
        }
    }

    /**
     * 操作入库
     * @param validate ShippingTemplatesValidate
     * @param type Integer
     */
    private void operateData(ShippingTemplatesValidate validate, Integer type) {

        ShippingTemplates tplParam = new ShippingTemplates();
        tplParam.setName(validate.getName());
        tplParam.setSort(validate.getSort());
        tplParam.setType(validate.getType());

        if (type == 2) {

            tplParam.setId(validate.getId());
            tplParam.setUpdateTime(ToolUtils.nowDateTime());
            shippingTemplatesMapper.updateById(tplParam);
            shippingTemplatesRegionMapper.delete(new QueryWrapper<ShippingTemplatesRegion>().eq("tpl_id", validate.getId()));
        } else {

            tplParam.setCreateTime(ToolUtils.nowDateTime());
            shippingTemplatesMapper.insert(tplParam);
        }

        List<ShippingTemplatesRegion> regionMap = new LinkedList<>();
        for (int i = 0; i < validate.getAreaId().size(); i++) {

            String element = validate.getAreaId().get(i);
            List<String> dataMap = Arrays.stream(element.split("\\|")).toList();
            String groupId = RandomUtil.randomString(6);

            for (int j = 0; j < dataMap.size(); j++) {

                String item = dataMap.get(j);
                List<String> regionData = Arrays.stream(item.split("-")).toList();
                ShippingTemplatesRegion region = new ShippingTemplatesRegion();
                region.setProvinceId(Integer.parseInt(regionData.get(1)));
                region.setTplId(tplParam.getId());
                region.setCityId(Integer.parseInt(regionData.get(2)));
                region.setFirst(new BigDecimal(validate.getFirst().get(i)));
                region.setFirstPrice(new BigDecimal(validate.getFirstPrice().get(i)));
                region.setContinueNum(new BigDecimal(validate.getContinueNum().get(i)));
                region.setContinuePrice(new BigDecimal(validate.getContinuePrice().get(i)));
                region.setType(validate.getType());
                region.setUniqid(groupId);

                regionMap.add(region);
            }
        }

        shippingTemplatesRegionMapper.insertBatchRegion(regionMap);
    }

    /**
     * 格式化显示数据
     * @param extendMap Map<String, List<ShippingInfoVo.countryVo>>
     * @return List<ShippingInfoVo.ExtendVo>
     */
    private List<ShippingInfoVo.ExtendVo> formatShowParam(Map<String, List<ShippingInfoVo.countryVo>> extendMap) {
        List<ShippingInfoVo.ExtendVo> extendVoList = new LinkedList<>();

        extendMap.forEach((key, value) -> {

            String areaStr = "";
            String areaId = "";
            List<ShippingInfoVo.countryVo> provinceGroup = new ArrayList<>();
            List<ShippingInfoVo.countryVo> cityGroup = new ArrayList<>();
            BigDecimal first = BigDecimal.ZERO;
            BigDecimal firstPrice = BigDecimal.ZERO;
            BigDecimal continueNum = BigDecimal.ZERO;
            BigDecimal continuePrice = BigDecimal.ZERO;

            for (ShippingInfoVo.countryVo item : value) {

                if (item.getProvinceId() > 0 && item.getCityId().equals(0)) {
                    provinceGroup.add(item);
                    areaId += "2-" + item.getProvinceId() + "-0|";
                } else if (item.getProvinceId() > 0 && item.getCityId() > 0) {
                    cityGroup.add(item);
                    areaId += "3-" + item.getProvinceId() + "-" + item.getCityId() + "|";
                }

                first = item.getFirst();
                firstPrice = item.getFirstPrice();
                continueNum = item.getContinueNum();
                continuePrice = item.getContinuePrice();
            }

            for (ShippingInfoVo.countryVo province : provinceGroup) {
                areaStr += province.getProvince().getName() + "(全省)、";
            }

            if (cityGroup.get(0) != null) {
                areaStr += cityGroup.get(0).getProvince().getName() + "(";
            }

            for (ShippingInfoVo.countryVo city : cityGroup) {
                areaStr += city.getCity().getName() + "、";
            }

            areaStr = areaStr.substring(0, areaStr.length() - 1);

            if (cityGroup.get(0) != null) {
                areaStr += ")";
            }

            areaId = areaId.substring(0, areaId.length() - 1);

            ShippingInfoVo.ExtendVo returnVo = new ShippingInfoVo.ExtendVo();
            returnVo.setAreaId(areaId);
            returnVo.setAreaName(areaStr);
            returnVo.setFirst(first);
            returnVo.setFirstPrice(firstPrice);
            returnVo.setContinueNum(continueNum);
            returnVo.setContinuePrice(continuePrice);

            extendVoList.add(returnVo);
        });

        return extendVoList;
    }
}
