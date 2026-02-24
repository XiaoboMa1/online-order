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
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.core.PageResult;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.StringUtils;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.setting.SetExpress;
import sparkshop.service.intefaces.admin.system.ISetExpressService;
import sparkshop.service.mapper.setting.SetExpressMapper;
import sparkshop.service.validate.admin.website.SetExpressValidate;
import sparkshop.service.vo.admin.system.SetExpressVo;
import sparkshop.service.vo.common.ComQueryVo;

import java.util.LinkedList;
import java.util.List;

@Service
public class SetExpressServiceImpl implements ISetExpressService {

    @Autowired
    private SetExpressMapper setExpressMapper;

    /**
     * 获取物流公司名称
     * @param queryVo ComQueryVo
     * @return PageResult<SetExpressVo>
     */
    @Override
    public PageResult<SetExpressVo> getExpressList(ComQueryVo queryVo) {

        long pageNo   = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        // 查出数据库原始数据
        QueryWrapper<SetExpress> queryWrapper = new QueryWrapper<>();
        if (!StringUtils.isEmpty(queryVo.getName())) {
            queryWrapper.like("name", queryVo.getName());
        }

        queryWrapper.orderByDesc("id");
        Page<SetExpress> expressRes = setExpressMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);
        // 转可输出vo
        List<SetExpressVo> setExpressVoList = BeanUtil.copyToList(expressRes.getRecords(), SetExpressVo.class);

        // 包装成分页
        return PageResult.iPageHandle(expressRes.getTotal(), pageNo, pageSize, setExpressVoList);
    }

    /**
     * 新增物流公司
     * @param validate SetExpressValidate
     */
    @Override
    public void addExpress(SetExpressValidate validate) {

        SetExpress expressInfo = setExpressMapper.selectOne(Wrappers.<SetExpress>lambdaQuery()
                .eq(SetExpress::getName, validate.getName()).last("limit 1"));
        if (expressInfo != null) {
            throw new BusinessException("该物流公司已经存在");
        }

        SetExpress setExpress = new SetExpress();
        BeanUtils.copyProperties(validate, setExpress);
        setExpress.setCreateTime(ToolUtils.nowDateTime());

        setExpressMapper.insert(setExpress);
    }

    /**
     * 编辑物流公司
     * @param validate SetExpressValidate
     */
    @Override
    public void editExpress(SetExpressValidate validate) {

        SetExpress expressInfo = setExpressMapper.selectOne(Wrappers.<SetExpress>lambdaQuery()
                .eq(SetExpress::getName, validate.getName()).ne(SetExpress::getId, validate.getId()).last("limit 1"));
        if (expressInfo != null) {
            throw new BusinessException("该物流公司已经存在");
        }

        SetExpress setExpress = setExpressMapper.selectById(validate.getId());
        BeanUtils.copyProperties(validate, setExpress);
        setExpress.setUpdateTime(ToolUtils.nowDateTime());

        setExpressMapper.updateById(setExpress);
    }

    /**
     * 删除物流公司
     * @param id Integer
     */
    @Override
    public void deleteExpress(Integer id) {

        setExpressMapper.deleteById(id);
    }
}
