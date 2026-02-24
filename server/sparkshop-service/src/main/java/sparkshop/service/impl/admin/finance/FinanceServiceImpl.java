// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.admin.finance;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.core.PageResult;
import sparkshop.service.entity.user.UserBalanceRecharge;
import sparkshop.service.intefaces.admin.finance.IFinanceService;
import sparkshop.service.mapper.user.UserBalanceRechargeMapper;
import sparkshop.service.vo.admin.user.UserBalanceRechargeQueryVo;
import sparkshop.service.vo.admin.user.UserBalanceRechargeVo;

import java.util.LinkedList;
import java.util.List;

@Service
public class FinanceServiceImpl implements IFinanceService {

    @Autowired
    private UserBalanceRechargeMapper userBalanceRechargeMapper;

    /**
     * 获取余额充值记录
     * @param queryVo UserBalanceRechargeQueryVo
     * @return PageResult<UserBalanceRechargeVo>
     */
    @Override
    public PageResult<UserBalanceRechargeVo> getUserBalanceRechargeLog(UserBalanceRechargeQueryVo queryVo) {

        long pageNo   = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        // 查出数据库原始数据
        QueryWrapper<UserBalanceRecharge> queryWrapper = new QueryWrapper<>();
        if (queryVo.getUserId() != null && queryVo.getUserId() > 0) {
            queryWrapper.eq("user_id", queryVo.getUserId());
        }

        if (queryVo.getStatus() > 0) {
            queryWrapper.eq("status", queryVo.getStatus());
        }

        if (!queryVo.getDate().isBlank()) {
            queryWrapper.between("create_time", queryVo.getDate() + " 00:00:00", queryVo.getDate() + " 23:59:59");
        }

        queryWrapper.orderByDesc("id");
        Page<UserBalanceRecharge> balanceRechargeRes = userBalanceRechargeMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);
        // 转可输出vo
        List<UserBalanceRechargeVo> rechargeList = BeanUtil.copyToList(balanceRechargeRes.getRecords(), UserBalanceRechargeVo.class);

        // 包装成分页
        return PageResult.iPageHandle(balanceRechargeRes.getTotal(), pageNo, pageSize, rechargeList);
    }
}