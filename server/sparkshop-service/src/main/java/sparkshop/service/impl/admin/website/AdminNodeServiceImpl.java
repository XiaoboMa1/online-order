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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.enums.YesNoEnum;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.ToolUtils;
import sparkshop.common.utils.TreeTableUtil;
import sparkshop.service.entity.admin.AdminNode;
import sparkshop.service.intefaces.admin.website.IAdminNodeService;
import sparkshop.service.mapper.admin.AdminNodeMapper;
import sparkshop.service.validate.admin.website.AdminNodeValidate;
import sparkshop.service.vo.admin.system.MetaVo;
import sparkshop.service.vo.admin.system.SystemMenuVo;

import java.util.ArrayList;
import java.util.List;

@Service
public class AdminNodeServiceImpl implements IAdminNodeService {

    @Autowired
    private AdminNodeMapper adminNodeMapper;

    /**
     * 获取菜单节点
     * @return List<SystemMenuVo>
     */
    @Override
    public List<SystemMenuVo> getAdminNodeList() {

        List<AdminNode> adminNodeList = adminNodeMapper.selectList(new QueryWrapper<AdminNode>().orderByDesc("sort"));

        List<SystemMenuVo> childVoList = new ArrayList<>();
        for (AdminNode item : adminNodeList) {
            SystemMenuVo childVo = new SystemMenuVo();
            BeanUtils.copyProperties(item, childVo);

            MetaVo metaVo = new MetaVo();
            metaVo.setType("menu");
            metaVo.setIcon(childVo.getIcon());
            metaVo.setHidden(childVo.getHidden().equals(YesNoEnum.YES.getCode()));
            metaVo.setTitle(childVo.getName());
            childVo.setMeta(metaVo);

            childVoList.add(childVo);
        }

        return TreeTableUtil.list2TreeList(childVoList, "id", "pid", "children");
    }

    /**
     * 添加菜单节点
     * @param validate AddAdminNodeValidate
     */
    @Override
    public void addAdminNode(AdminNodeValidate validate) {

        AdminNode adminNode = new AdminNode();
        BeanUtils.copyProperties(validate, adminNode);
        adminNode.setCreateTime(ToolUtils.nowDateTime());

        adminNodeMapper.insert(adminNode);
    }

    /**
     * 编辑菜单节点
     * @param validate AddAdminNodeValidate
     */
    @Override
    public void editAdminNode(AdminNodeValidate validate) {

        AdminNode adminNode = adminNodeMapper.selectById(validate.getId());
        BeanUtils.copyProperties(validate, adminNode);
        adminNode.setUpdateTime(ToolUtils.nowDateTime());

        adminNodeMapper.updateById(adminNode);
    }

    /**
     * 删除菜单节点
     * @param id Integer
     */
    @Override
    public void delAdminNode(Integer id) {

        AdminNode adminNode = adminNodeMapper.selectOne(Wrappers.<AdminNode>lambdaQuery().eq(AdminNode::getPid, id).last("limit 1"));
        if (adminNode != null) {
            throw new BusinessException("该菜单下有子菜单不可删除");
        }

        adminNodeMapper.deleteById(id);
    }
}