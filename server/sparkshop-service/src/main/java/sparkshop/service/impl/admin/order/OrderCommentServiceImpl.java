// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.admin.order;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.core.PageResult;
import sparkshop.service.entity.order.OrderComment;
import sparkshop.service.intefaces.admin.order.IOrderCommentService;
import sparkshop.service.mapper.order.OrderCommentMapper;
import sparkshop.service.vo.admin.order.CommentQueryVo;
import sparkshop.service.vo.admin.order.OrderCommentVo;

import java.util.LinkedList;
import java.util.List;

@Service
public class OrderCommentServiceImpl implements IOrderCommentService {

    @Autowired
    private OrderCommentMapper orderCommentMapper;

    /**
     * 订单评价列表
     * @param queryVo CommentQueryVo
     * @return PageResult<OrderCommentVo>
     */
    @Override
    public PageResult<OrderCommentVo> getOrderComments(CommentQueryVo queryVo) {

        long pageNo   = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        // 查出数据库原始数据
        QueryWrapper<OrderComment> queryWrapper = new QueryWrapper<>();
        if (queryVo.getType() > 0) {
            queryWrapper.eq("type", queryVo.getType());
        }

        if (!StringUtils.isEmpty(queryVo.getTime())) {
            String[] timeMap = queryVo.getTime().split(",");
            queryWrapper.between("create_time", timeMap[0] + " 00:00:00", timeMap[1] + " 23:59:59");
        }

        queryWrapper.orderByDesc("id");
        Page<OrderComment> orderCommentRes = orderCommentMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);
        // 转可输出vo
        List<OrderCommentVo> orderCommentList = BeanUtil.copyToList(orderCommentRes.getRecords(), OrderCommentVo.class);

        // 包装成分页
        return PageResult.iPageHandle(orderCommentRes.getTotal(), pageNo, pageSize, orderCommentList);
    }

    /**
     * 商品评价
     * @param id Integer
     */
    @Override
    public void delOrderComment(Integer id) {
        orderCommentMapper.deleteById(id);
    }
}
