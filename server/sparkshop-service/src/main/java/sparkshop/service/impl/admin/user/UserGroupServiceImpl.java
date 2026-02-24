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
import sparkshop.service.entity.user.UserGroup;
import sparkshop.service.intefaces.admin.user.IUserGroupService;
import sparkshop.service.mapper.user.UserGroupMapper;
import sparkshop.service.validate.admin.user.UserGroupAddValidate;
import sparkshop.service.validate.admin.user.UserGroupEditValidate;
import sparkshop.service.vo.admin.user.UserGroupVo;
import sparkshop.service.vo.common.ComQueryVo;

import java.util.LinkedList;
import java.util.List;

@Service
public class UserGroupServiceImpl implements IUserGroupService {

    @Autowired
    private UserGroupMapper userGroupMapper;

    /**
     * 用户分组列表
     * @param queryVo ComQueryVo
     * @return PageResult<UserGroupVo>
     */
    @Override
    public PageResult<UserGroupVo> getUserGroupList(ComQueryVo queryVo) {

        long pageNo   = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        // 查出数据库原始数据
        QueryWrapper<UserGroup> queryWrapper = new QueryWrapper<>();

        if (!StringUtils.isEmpty(queryVo.getName())) {
            queryWrapper.like("name", queryVo.getName());
        }

        queryWrapper.orderByDesc("id");
        Page<UserGroup> userGroupListRes = userGroupMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);
        // 转可输出vo
        List<UserGroupVo> userGroupList = BeanUtil.copyToList(userGroupListRes.getRecords(), UserGroupVo.class);

        // 包装成分页
        return PageResult.iPageHandle(userGroupListRes.getTotal(), pageNo, pageSize, userGroupList);
    }

    /**
     * 添加用户分组
     * @param validate UserGroupValidate
     */
    @Override
    public void addUserGroup(UserGroupAddValidate validate) {

        UserGroup userGroup = new UserGroup();
        userGroup.setName(validate.getName());
        userGroup.setCreateTime(ToolUtils.nowDateTime());

        userGroupMapper.insert(userGroup);
    }

    /**
     * 编辑用户分组
     * @param validate UserGroupValidate
     */
    @Override
    public void editUserGroup(UserGroupEditValidate validate) {

        UserGroup userGroup = new UserGroup();
        userGroup.setId(validate.getId());
        userGroup.setName(validate.getName());
        userGroup.setUpdateTime(ToolUtils.nowDateTime());

        userGroupMapper.updateById(userGroup);
    }

    /**
     * 删除用户分组
     * @param id Integer
     */
    @Override
    public void delUserGroup(Integer id) {
        userGroupMapper.deleteById(id);
    }
}
