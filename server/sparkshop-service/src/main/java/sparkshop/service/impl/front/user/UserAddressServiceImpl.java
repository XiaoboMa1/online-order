// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.front.user;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sparkshop.common.core.PageResult;
import sparkshop.common.enums.YesNoEnum;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.TreeTableUtil;
import sparkshop.service.entity.setting.SetCity;
import sparkshop.service.entity.user.UserAddress;
import sparkshop.service.helper.FrontUserHelper;
import sparkshop.service.intefaces.front.user.IUserAddressService;
import sparkshop.service.mapper.setting.SetCityMapper;
import sparkshop.service.mapper.user.UserAddressMapper;
import sparkshop.service.vo.admin.system.SetCityVo;
import sparkshop.service.vo.front.user.UserAddressQueryVo;
import sparkshop.service.vo.front.user.UserSimpleDataVo;

import java.util.List;

/**
 * 用户地址服务实现
 */
@Service
public class UserAddressServiceImpl implements IUserAddressService {

    @Autowired
    private UserAddressMapper userAddressMapper;

    @Autowired
    private FrontUserHelper frontUserHelper;

    @Autowired
    private SetCityMapper setCityMapper;

    /**
     * 获取用户默认地址
     * @return 用户默认地址
     */
    @Override
    public UserAddress getDefaultAddress() {
        // 获取当前登录用户信息
        UserSimpleDataVo userInfo = frontUserHelper.getUserInfo();
        if (userInfo == null) {
            throw new BusinessException(403, "请先登录");
        }

        // 查询用户的默认地址
        return userAddressMapper.selectOne(
                new LambdaQueryWrapper<UserAddress>()
                        .eq(UserAddress::getUserId, userInfo.getId())
                        .eq(UserAddress::getIsDefault, YesNoEnum.YES.getCode())
                        .eq(UserAddress::getIsDel, YesNoEnum.YES.getCode())
        );
    }

    /**
     * 获取用户地址列表（分页）
     * @param queryVo 查询参数
     * @return 用户地址分页列表
     */
    @Override
    public PageResult<UserAddress> getUserAddress(UserAddressQueryVo queryVo) {
        // 获取当前登录用户信息
        UserSimpleDataVo userInfo = frontUserHelper.getUserInfo();
        if (userInfo == null) {
            throw new BusinessException(403, "请先登录");
        }

        // 设置分页参数
        long pageNo = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        // 构建查询条件
        LambdaQueryWrapper<UserAddress> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserAddress::getUserId, userInfo.getId());
        queryWrapper.eq(UserAddress::getIsDel, YesNoEnum.YES.getCode());
        queryWrapper.orderByDesc(UserAddress::getIsDefault, UserAddress::getId);

        // 执行分页查询
        Page<UserAddress> pageResult = userAddressMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);

        // 返回分页结果
        return PageResult.iPageHandle(pageResult.getTotal(), pageNo, pageSize, pageResult.getRecords());
    }

    /**
     * 获取区域数据
     * @return List<SetCityVo>
     */
    @Override
    public List<SetCityVo> getArea() {

        List<SetCity> cityList = setCityMapper.selectList(new QueryWrapper<SetCity>()
                .eq("is_show", 1));

        List<SetCityVo> cityVoList = BeanUtil.copyToList(cityList, SetCityVo.class);
        return TreeTableUtil.list2TreeList(cityVoList, "id", "pid", "children");
    }

    /**
     * 添加用户地址
     * @param userAddress 用户地址信息
     */
    @Override
    @Transactional
    public void addAddress(UserAddress userAddress) {
        // 获取当前登录用户信息
        UserSimpleDataVo userInfo = frontUserHelper.getUserInfo();
        if (userInfo == null) {
            throw new BusinessException(403, "请先登录");
        }

        // 设置用户ID
        userAddress.setUserId(userInfo.getId());
        userAddress.setIsDel(YesNoEnum.YES.getCode());
        
        // 如果设置为默认地址，需要将其他地址设为非默认
        if (userAddress.getIsDefault() != null && userAddress.getIsDefault().equals(YesNoEnum.YES.getCode())) {
            // 将该用户的其他地址设为非默认
            userAddressMapper.update(null,
                new LambdaUpdateWrapper<UserAddress>()
                    .eq(UserAddress::getUserId, userInfo.getId())
                    .eq(UserAddress::getIsDefault, YesNoEnum.YES.getCode())
                    .set(UserAddress::getIsDefault, YesNoEnum.NO.getCode())
            );
        } else {
            // 如果没有设置默认值，默认设为非默认
            userAddress.setIsDefault(YesNoEnum.NO.getCode());
        }

        // 插入新地址
        userAddressMapper.insert(userAddress);
    }
}