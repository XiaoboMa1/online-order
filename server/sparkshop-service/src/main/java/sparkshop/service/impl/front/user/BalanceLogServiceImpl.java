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

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.core.PageResult;
import sparkshop.common.exception.BusinessException;
import sparkshop.service.entity.user.User;
import sparkshop.service.entity.user.UserBalanceLog;
import sparkshop.service.helper.FrontUserHelper;
import sparkshop.service.intefaces.front.user.IBalanceLogService;
import sparkshop.service.mapper.user.UserMapper;
import sparkshop.service.mapper.user.UserBalanceLogMapper;
import sparkshop.service.vo.front.user.BalanceLogListRequestVo;
import sparkshop.service.vo.front.user.BalanceLogVo;
import sparkshop.service.vo.front.user.BalanceTotalInfoResponseVo;
import sparkshop.service.vo.front.user.UserSimpleDataVo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 余额记录服务实现
 */
@Service
public class BalanceLogServiceImpl implements IBalanceLogService {

    @Autowired
    private FrontUserHelper frontUserHelper;

    @Autowired
    private UserBalanceLogMapper userBalanceLogMapper;

    @Autowired
    private UserMapper userMapper;

    /**
     * 获取余额记录列表
     * @param param 查询参数
     * @return 余额记录列表
     */
    @Override
    public PageResult<BalanceLogVo> getBalanceList(BalanceLogListRequestVo param) {
        // 获取当前登录用户信息
        UserSimpleDataVo currentUser = frontUserHelper.getUserInfo();
        // 构建查询条件
        LambdaQueryWrapper<UserBalanceLog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserBalanceLog::getUserId, currentUser.getId());

        // 根据类型筛选
        if (param.getType() != null && !param.getType().equals(0)) {
            if (param.getType() == 1) {
                queryWrapper.eq(UserBalanceLog::getType, 1);
            } else {
                queryWrapper.in(UserBalanceLog::getType, java.util.Arrays.asList(2, 3, 4));
            }
        }

        // 按ID降序排序
        queryWrapper.orderByDesc(UserBalanceLog::getId);

        // 分页查询
        Page<UserBalanceLog> page = new Page<>(param.getPage(), param.getLimit());
        Page<UserBalanceLog> balanceLogPage = userBalanceLogMapper.selectPage(page, queryWrapper);

        // 转换数据
        List<BalanceLogVo> balanceLogVoList = new ArrayList<>();
        for (UserBalanceLog balanceLog : balanceLogPage.getRecords()) {
            BalanceLogVo balanceLogVo = new BalanceLogVo();
            BeanUtils.copyProperties(balanceLog, balanceLogVo);
            balanceLogVo.setTypeName(getTypeName(balanceLog.getType()));
            balanceLogVoList.add(balanceLogVo);
        }

        // 使用PageResult构建分页信息，与UserOrderServiceImpl保持一致
        return PageResult.iPageHandle(
            balanceLogPage.getTotal(),
            (long) param.getPage(),
            (long) param.getLimit(),
            balanceLogVoList
        );
    }

    /**
     * 获取余额统计信息
     * @return 余额统计信息
     */
    @Override
    public BalanceTotalInfoResponseVo getTotalInfo() {
        // 获取当前登录用户信息
        UserSimpleDataVo currentUser = frontUserHelper.getUserInfo();
        // 查询用户当前余额
        User user = userMapper.selectById(currentUser.getId());
        if (user == null) {
            throw new BusinessException("用户信息不存在");
        }

        // 构建响应对象
        BalanceTotalInfoResponseVo responseVo = new BalanceTotalInfoResponseVo();
        responseVo.setBalance(user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO);

        // 查询累计充值金额（类型3:后台修改, 4:自己充值）
        QueryWrapper<UserBalanceLog> rechargeWrapper = new QueryWrapper<>();
        rechargeWrapper.select("sum(balance) as rechargeAmount")
                .eq("user_id", currentUser.getId())
                .in("type", 3, 4);
        UserBalanceLog rechargeResult = userBalanceLogMapper.selectOne(rechargeWrapper);
        BigDecimal rechargeAmount = rechargeResult != null && rechargeResult.getRechargeAmount() != null ?
                rechargeResult.getRechargeAmount() : BigDecimal.ZERO;
        responseVo.setRechargeAmount(rechargeAmount);

        // 查询累计消费金额（类型1:购买消耗 2:退款返还）
        QueryWrapper<UserBalanceLog> spendWrapper = new QueryWrapper<>();
        spendWrapper.select("sum(balance) as spendAmount")
                .eq("user_id", currentUser.getId())
                .in("type", 1, 2);
        UserBalanceLog spendResult = userBalanceLogMapper.selectOne(spendWrapper);
        BigDecimal spendAmount = spendResult != null && spendResult.getSpendAmount() != null ?
                spendResult.getSpendAmount() : BigDecimal.ZERO;
        responseVo.setSpendAmount(spendAmount);

        return responseVo;
    }

    /**
     * 获取类型名称
     * @param type 类型
     * @return 类型名称
     */
    private String getTypeName(Integer type) {
        return switch (type) {
            case 1 -> "购买消耗";
            case 2 -> "退款退回";
            case 3 -> "后台修改";
            case 4 -> "自己充值";
            default -> "未知类型";
        };
    }
}