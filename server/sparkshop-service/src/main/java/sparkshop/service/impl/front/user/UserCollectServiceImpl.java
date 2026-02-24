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
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.core.PageResult;
import sparkshop.common.exception.BusinessException;
import sparkshop.service.entity.user.User;
import sparkshop.service.entity.user.UserCollection;
import sparkshop.service.entity.user.UserLevel;
import sparkshop.service.entity.order.Order;
import sparkshop.service.entity.order.OrderRefund;
import sparkshop.service.entity.coupon.CouponReceiveLog;
import sparkshop.service.helper.FrontUserHelper;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.intefaces.front.user.IUserCollectService;
import sparkshop.service.mapper.user.UserMapper;
import sparkshop.service.mapper.user.UserLevelMapper;
import sparkshop.service.mapper.user.UserCollectionMapper;
import sparkshop.service.mapper.order.OrderMapper;
import sparkshop.service.mapper.order.OrderRefundMapper;
import sparkshop.service.mapper.coupon.CouponReceiveLogMapper;
import sparkshop.service.validate.front.user.UserCollectAddValidate;
import sparkshop.service.vo.common.ComPageVo;
import sparkshop.service.vo.front.user.UserCollectVo;
import sparkshop.service.vo.front.user.UserSimpleDataVo;
import sparkshop.service.vo.front.user.UserBaseInfoResponseVo;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户收藏服务实现
 */
@Service
public class UserCollectServiceImpl implements IUserCollectService {

    @Autowired
    private UserCollectionMapper userCollectionMapper;

    @Autowired
    private FrontUserHelper frontUserHelper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserLevelMapper userLevelMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderRefundMapper orderRefundMapper;

    @Autowired
    private CouponReceiveLogMapper couponReceiveLogMapper;

    @Autowired
    private ConfigHelper configHelper;

    /**
     * 获取用户收藏列表
     * @param pageVo 分页参数
     * @return 收藏列表
     */
    @Override
    public PageResult<UserCollectVo> getCollectList(ComPageVo pageVo) {
        // 获取当前登录用户信息
        UserSimpleDataVo userInfo = frontUserHelper.getUserInfo();
        // 设置分页参数
        long pageNo = pageVo.getPage();
        long pageSize = pageVo.getLimit();

        // 构建查询条件
        LambdaQueryWrapper<UserCollection> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserCollection::getUserId, userInfo.getId());
        queryWrapper.orderByDesc(UserCollection::getId);

        // 执行分页查询
        Page<UserCollection> pageResult = userCollectionMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);
        // 转换为VO对象
        List<UserCollectVo> collectVoList = BeanUtil.copyToList(pageResult.getRecords(), UserCollectVo.class);

        // 返回分页结果
        return PageResult.iPageHandle(pageResult.getTotal(), pageNo, pageSize, collectVoList);
    }

    /**
     * 添加收藏
     * @param validate 收藏数据
     */
    @Override
    public void addCollect(UserCollectAddValidate validate) {
        // 获取当前登录用户信息
        UserSimpleDataVo userInfo = frontUserHelper.getUserInfo();
        if (userInfo == null) {
            throw new BusinessException(403, "请先登录");
        }

        // 检查是否已经收藏过该商品
        UserCollection existingCollection = userCollectionMapper.selectOne(
                new LambdaQueryWrapper<UserCollection>()
                        .eq(UserCollection::getGoodsId, validate.getGoodsId())
                        .eq(UserCollection::getUserId, userInfo.getId())
        );

        if (existingCollection == null) {
            // 创建新的收藏记录
            UserCollection userCollection = new UserCollection();
            userCollection.setUserId(userInfo.getId());
            userCollection.setGoodsId(validate.getGoodsId());
            userCollection.setGoodsName(validate.getGoodsName());
            userCollection.setGoodsPic(validate.getGoodsPic());
            userCollection.setPrice(validate.getPrice());
            userCollection.setCreateTime(LocalDateTime.now());

            userCollectionMapper.insert(userCollection);
        }
    }

    /**
     * 根据ID移除收藏
     * @param id 收藏id
     */
    @Override
    public void removeById(Integer id) {
        // 获取当前登录用户信息
        UserSimpleDataVo userInfo = frontUserHelper.getUserInfo();
        if (userInfo == null) {
            throw new BusinessException(403, "请先登录");
        }

        // 根据用户ID和商品ID删除收藏记录
        userCollectionMapper.delete(
                new LambdaQueryWrapper<UserCollection>()
                        .eq(UserCollection::getUserId, userInfo.getId())
                        .eq(UserCollection::getId, id)
        );
    }

    /**
     * 获取用户收藏数量
     * @param userId 用户ID
     * @return 收藏数量
     */
    @Override
    public Integer getUserCollectionCount(Integer userId) {
        LambdaQueryWrapper<UserCollection> collectionWrapper = new LambdaQueryWrapper<>();
        collectionWrapper.eq(UserCollection::getUserId, userId);
        return userCollectionMapper.selectCount(collectionWrapper).intValue();
    }
}