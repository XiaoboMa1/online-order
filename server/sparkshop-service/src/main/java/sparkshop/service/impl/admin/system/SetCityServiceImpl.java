// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.admin.system;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.TreeTableUtil;
import sparkshop.service.entity.setting.SetCity;
import sparkshop.service.intefaces.admin.system.ISetCityService;
import sparkshop.service.mapper.setting.SetCityMapper;
import sparkshop.service.validate.admin.system.SetCityValidate;
import sparkshop.service.vo.admin.system.SetCityVo;

import java.util.ArrayList;
import java.util.List;

@Service
public class SetCityServiceImpl implements ISetCityService {

    @Autowired
    private SetCityMapper setCityMapper;

    /**
     * 获取所有的城市数据
     * @return List<SetCityVo>
     */
    @Override
    public List<SetCityVo> getAllCity() {

        List<SetCity> cityList = setCityMapper.selectList(new QueryWrapper<>());
        List<SetCityVo> cityVoList = BeanUtil.copyToList(cityList, SetCityVo.class);

        return TreeTableUtil.list2TreeList(cityVoList, "id", "pid", "children");
    }

    /**
     * 添加城市
     * @param validate SetCityValidate
     */
    @Override
    public void addCity(SetCityValidate validate) {

        SetCity setCity = new SetCity();
        BeanUtils.copyProperties(validate, setCity);

        setCityMapper.insert(setCity);
    }

    /**
     * 编辑城市
     * @param validate SetCityValidate
     */
    @Override
    public void editCity(SetCityValidate validate) {

        SetCity setCity = setCityMapper.selectById(validate.getId());
        BeanUtils.copyProperties(validate, setCity);

        setCityMapper.updateById(setCity);
    }

    /**
     * 删除城市
     * @param id Integer
     */
    @Override
    public void delCity(Integer id) {

        SetCity setCity = setCityMapper.selectOne(Wrappers.<SetCity>lambdaQuery()
                .eq(SetCity::getPid, id).last("limit 1"));
        if (setCity != null) {
            throw new BusinessException("该地区下有子地区不可删除");
        }

        setCityMapper.deleteById(id);
    }

    /**
     * 获取所有的地区
     * @param level Integer
     * @return List<SetCityVo>
     */
    @Override
    public List<SetCityVo> getArea(Integer level) {

        List<SetCity> cityList = setCityMapper.selectList(new QueryWrapper<SetCity>().le("level", level));
        List<SetCityVo> cityVoList = BeanUtil.copyToList(cityList, SetCityVo.class);

        return TreeTableUtil.list2TreeList(cityVoList, "id", "pid", "children");
    }
}