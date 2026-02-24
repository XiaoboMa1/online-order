// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.admin.user;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.core.PageResult;
import sparkshop.common.utils.StringUtils;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.user.UserLabel;
import sparkshop.service.intefaces.admin.user.IUserLabelService;
import sparkshop.service.mapper.user.UserLabelMapper;
import sparkshop.service.validate.admin.user.UserLabelAddValidate;
import sparkshop.service.validate.admin.user.UserLabelEditValidate;
import sparkshop.service.vo.admin.user.UserLabelVo;
import sparkshop.service.vo.common.ComQueryVo;

import java.util.LinkedList;
import java.util.List;

@Service
public class UserLabelServiceImpl implements IUserLabelService {

    @Autowired
    private UserLabelMapper userLabelMapper;

    /**
     * 用户标签列表
     * @param queryVo ComQueryVo
     * @return PageResult<UserLabelVo>
     */
    @Override
    public PageResult<UserLabelVo> getUserLabelList(ComQueryVo queryVo) {

        long pageNo   = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        // 查出数据库原始数据
        QueryWrapper<UserLabel> queryWrapper = new QueryWrapper<>();

        if (!StringUtils.isEmpty(queryVo.getName())) {
            queryWrapper.like("name", queryVo.getName());
        }

        queryWrapper.orderByDesc("id");
        Page<UserLabel> userLabelListRes = userLabelMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);
        // 转可输出vo
        List<UserLabelVo> userLabelList = BeanUtil.copyToList(userLabelListRes.getRecords(), UserLabelVo.class);

        // 包装成分页
        return PageResult.iPageHandle(userLabelListRes.getTotal(), pageNo, pageSize, userLabelList);
    }

    /**
     * 添加用户标签
     * @param validate UserLabelAddValidate
     */
    @Override
    public void addUserLabel(UserLabelAddValidate validate) {

        UserLabel userLabel = new UserLabel();
        userLabel.setName(validate.getName());
        userLabel.setCreateTime(ToolUtils.nowDateTime());

        userLabelMapper.insert(userLabel);
    }

    /**
     * 编辑用户标签
     * @param validate UserLabelValidate
     */
    @Override
    public void editUserLabel(UserLabelEditValidate validate) {

        UserLabel userLabel = new UserLabel();
        userLabel.setId(validate.getId());
        userLabel.setName(validate.getName());
        userLabel.setCreateTime(ToolUtils.nowDateTime());

        userLabelMapper.updateById(userLabel);
    }

    /**
     * 删除用户标签
     * @param id Integer
     */
    @Override
    public void delUserLabel(Integer id) {
        userLabelMapper.deleteById(id);
    }
}
