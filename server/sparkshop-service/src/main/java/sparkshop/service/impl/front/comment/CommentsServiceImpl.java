// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.front.comment;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.core.PageResult;
import sparkshop.service.entity.order.OrderComment;
import sparkshop.service.intefaces.front.comment.ICommentsService;
import sparkshop.service.mapper.order.OrderCommentMapper;
import sparkshop.service.vo.front.comment.CommentQueryVo;
import sparkshop.service.vo.front.comment.CommentResponseVo;
import sparkshop.service.vo.front.comment.CommentVo;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CommentsServiceImpl implements ICommentsService {

    @Autowired
    private OrderCommentMapper orderCommentMapper;

    /**
     * 获取商品评论
     * @param queryVo 查询参数
     * @return CommentResponseVo
     */
    @Override
    public CommentResponseVo getComments(CommentQueryVo queryVo) {
        Integer limit = queryVo.getLimit();
        Integer goodsId = queryVo.getGoodsId();
        Integer type = queryVo.getType();

        // 构建查询条件
        QueryWrapper<OrderComment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("goods_id", goodsId);
        
        // 如果type不为0，则添加类型过滤
        if (type != null && type != 0) {
            queryWrapper.eq("type", type);
        }
        
        queryWrapper.orderByDesc("id");
        
        // 分页查询
        Page<OrderComment> page = new Page<>(1, limit);
        Page<OrderComment> orderCommentPage = orderCommentMapper.selectPage(page, queryWrapper);
        
        // 转换为VO
        List<CommentVo> commentVoList = new ArrayList<>();
        for (OrderComment orderComment : orderCommentPage.getRecords()) {
            CommentVo commentVo = BeanUtil.copyProperties(orderComment, CommentVo.class);
            
            // 处理用户名加密（参考PHP中的encryptName函数）
            if (StrUtil.isNotBlank(commentVo.getUserName()) && commentVo.getUserName().length() > 1) {
                String userName = commentVo.getUserName();
                commentVo.setUserName(userName.charAt(0) + "*".repeat(userName.length() - 1));
            }
            
            // 处理sku，将※替换为空格
            if (StrUtil.isNotBlank(commentVo.getSku())) {
                commentVo.setSku(commentVo.getSku().replace("※", " "));
            }
            
            // 处理图片
            if (StrUtil.isNotBlank(orderComment.getPictures())) {
                commentVo.setPictures(Arrays.asList(orderComment.getPictures().split(",")));
            } else {
                commentVo.setPictures(new ArrayList<>());
            }
            
            // 格式化时间
            if (orderComment.getCreateTime() != null) {
                commentVo.setCreateTime(orderComment.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            }
            
            commentVoList.add(commentVo);
        }
        
        // 使用PageResult构建分页信息
        PageResult<CommentVo> commentListVo = PageResult.iPageHandle(
            orderCommentPage.getTotal(),
            orderCommentPage.getCurrent(),
            (long) limit,
            commentVoList
        );
        
        // 查询评论数量统计
        LambdaQueryWrapper<OrderComment> countWrapper = new LambdaQueryWrapper<>();
        countWrapper.eq(OrderComment::getGoodsId, goodsId);
        countWrapper.select(OrderComment::getType, OrderComment::getId);
        List<OrderComment> commentCountList = orderCommentMapper.selectList(countWrapper);
        
        // 统计各类型评论数量
        Map<String, Integer> numMap = new HashMap<>();
        Map<Integer, Long> typeCountMap = commentCountList.stream()
                .collect(Collectors.groupingBy(OrderComment::getType, Collectors.counting()));
        
        // 将类型转换为字符串键
        for (Map.Entry<Integer, Long> entry : typeCountMap.entrySet()) {
            numMap.put(entry.getKey().toString(), entry.getValue().intValue());
        }
        
        // 构建响应
        CommentResponseVo responseVo = new CommentResponseVo();
        responseVo.setList(commentListVo);
        responseVo.setNum(numMap);
        
        return responseVo;
    }
}