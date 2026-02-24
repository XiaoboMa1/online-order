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

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
import sparkshop.service.intefaces.admin.website.IAdminUserService;
import sparkshop.service.mapper.admin.AdminRoleMapper;
import sparkshop.service.mapper.admin.AdminUserMapper;
import sparkshop.service.validate.admin.website.AdminUserValidate;
import sparkshop.service.vo.admin.website.AdminUserVo;
import sparkshop.service.vo.common.ComQueryVo;

import java.util.LinkedList;
import java.util.List;

@Service
public class AdminUserServiceImpl implements IAdminUserService {

    @Autowired
    private AdminUserMapper adminUserMapper;

    @Autowired
    private AdminRoleMapper adminRoleMapper;

    /**
     * 管理员列表
     * @param queryVo ComQueryVo
     * @return PageResult<AdminUserVo>
     */
    @Override
    public PageResult<AdminUserVo> getAdminUserList(ComQueryVo queryVo) {

        long pageNo   = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        // 查出数据库原始数据
        QueryWrapper<AdminUser> queryWrapper = new QueryWrapper<>();
        if (!StringUtils.isEmpty(queryVo.getName())) {
            queryWrapper.like("name", queryVo.getName());
        }

        queryWrapper.orderByDesc("id");
        Page<AdminUser> adminUserRes = adminUserMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);

        // 转可输出vo
        List<AdminUserVo> adminUserList = new LinkedList<>();
        for (AdminUser vo : adminUserRes.getRecords()) {
            AdminUserVo adminUserVo = new AdminUserVo();
            BeanUtils.copyProperties(vo, adminUserVo);

            // 查询角色
            AdminRole roleInfo = adminRoleMapper.selectById(vo.getRoleId());
            adminUserVo.setRoleName(roleInfo.getName());

            adminUserList.add(adminUserVo);
        }

        // 包装成分页
        return PageResult.iPageHandle(adminUserRes.getTotal(), pageNo, pageSize, adminUserList);
    }

    /**
     * 添加管理员
     * @param validate AddAdminUserValidate
     */
    @Override
    public void addAdminUser(AdminUserValidate validate) {

        if (!validate.getName().matches("^[a-zA-Z]+$")) {
            throw new BusinessException("登录账号只能是字母");
        }

        AdminUser adminUser = new AdminUser();
        BeanUtils.copyProperties(validate, adminUser);

        // 设置密码
        String salt = IdUtil.simpleUUID();
        adminUser.setPassword(ToolUtils.makePassword(validate.getPassword(), salt));
        adminUser.setSalt(salt);
        adminUser.setCreateTime(ToolUtils.nowDateTime());

        adminUserMapper.insert(adminUser);
    }

    /**
     * 编辑管理员
     * @param validate EditAdminUserValidate
     */
    @Override
    public void editAdminUser(AdminUserValidate validate) {

        if (!validate.getName().matches("^[a-zA-Z]+$")) {
            throw new BusinessException("登录账号只能是字母");
        }

        AdminUser adminUser = adminUserMapper.selectById(validate.getId());
        BeanUtils.copyProperties(validate, adminUser);
        adminUser.setUpdateTime(ToolUtils.nowDateTime());

        if (!validate.getPassword().isBlank()) {
            adminUser.setPassword(ToolUtils.makePassword(validate.getPassword(), adminUser.getSalt()));
        }

        adminUserMapper.updateById(adminUser);
    }

    /**
     * 删除管理员
     * @param id Integer
     */
    @Override
    public void delAdminUser(Integer id) {

        adminUserMapper.deleteById(id);
    }
}