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
import sparkshop.service.entity.admin.AdminRole;
import sparkshop.service.entity.admin.AdminUser;
import sparkshop.service.intefaces.admin.website.IAdminRoleService;
import sparkshop.service.mapper.admin.AdminRoleMapper;
import sparkshop.service.mapper.admin.AdminUserMapper;
import sparkshop.service.validate.admin.website.AdminRoleValidate;
import sparkshop.service.vo.admin.website.AdminRoleVo;
import sparkshop.service.vo.common.ComQueryVo;

import java.util.LinkedList;
import java.util.List;

@Service
public class AdminRoleServiceImpl implements IAdminRoleService {

    @Autowired
    private AdminRoleMapper adminRoleMapper;

    @Autowired
    private AdminUserMapper adminUserMapper;

    /**
     * 管理员角色列表
     * @param queryVo ComQueryVo
     * @return PageResult<AdminRoleVo>
     */
    @Override
    public PageResult<AdminRoleVo> getAdminRoleList(ComQueryVo queryVo) {

        long pageNo   = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        // 查出数据库原始数据
        QueryWrapper<AdminRole> queryWrapper = new QueryWrapper<>();
        if (!StringUtils.isEmpty(queryVo.getName())) {
            queryWrapper.like("name", queryVo.getName());
        }

        queryWrapper.orderByDesc("id");
        Page<AdminRole> adminRoleRes = adminRoleMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);
        // 转可输出vo
        List<AdminRoleVo> adminRoleList = BeanUtil.copyToList(adminRoleRes.getRecords(), AdminRoleVo.class);

        // 包装成分页
        return PageResult.iPageHandle(adminRoleRes.getTotal(), pageNo, pageSize, adminRoleList);
    }

    /**
     * 添加管理员角色
     * @param validate AddAdminRoleValidate
     */
    @Override
    public void addAdminRole(AdminRoleValidate validate) {

        AdminUser userInfo = adminUserMapper.selectOne(Wrappers.<AdminUser>lambdaQuery()
                .eq(AdminUser::getName, validate.getName()));
        if (userInfo != null) {
            throw new BusinessException("该角色已经存在");
        }

        AdminRole adminRole = new AdminRole();
        BeanUtils.copyProperties(validate, adminRole);
        adminRole.setCreateTime(ToolUtils.nowDateTime());

        adminRoleMapper.insert(adminRole);
    }

    /**
     * 编辑管理员角色
     * @param validate AddAdminRoleValidate
     */
    @Override
    public void editAdminRole(AdminRoleValidate validate) {

        AdminUser userInfo = adminUserMapper.selectOne(Wrappers.<AdminUser>lambdaQuery()
                .ne(AdminUser::getId, validate.getId())
                .eq(AdminUser::getName, validate.getName()));
        if (userInfo != null) {
            throw new BusinessException("该角色已经存在");
        }

        AdminRole adminRole = new AdminRole();
        BeanUtils.copyProperties(validate, adminRole);
        adminRole.setUpdateTime(ToolUtils.nowDateTime());

        adminRoleMapper.updateById(adminRole);
    }

    /**
     * 删除管理员角色
     * @param roleId Integer
     */
    @Override
    public void delAdminRole(Integer roleId) {

        if (roleId.equals(1)) {
            throw new BusinessException("超级管理员不可删除");
        }

        AdminUser userInfo = adminUserMapper.selectOne(Wrappers.<AdminUser>lambdaQuery()
                .eq(AdminUser::getRoleId, roleId));
        if (userInfo != null) {
            throw new BusinessException("该角色已被使用无法删除");
        }

        adminRoleMapper.deleteById(roleId);
    }
}