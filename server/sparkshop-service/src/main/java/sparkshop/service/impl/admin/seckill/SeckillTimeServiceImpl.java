// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.admin.seckill;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.core.PageResult;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.seckill.SeckillActivity;
import sparkshop.service.entity.seckill.SeckillTime;
import sparkshop.service.intefaces.admin.seckill.ISeckillTimeService;
import sparkshop.service.mapper.seckill.SeckillActivityMapper;
import sparkshop.service.mapper.seckill.SeckillTimeMapper;
import sparkshop.service.validate.admin.seckill.SeckillTimeAddValidate;
import sparkshop.service.validate.admin.seckill.SeckillTimeEditValidate;
import sparkshop.service.vo.admin.seckill.SeckillTimeVo;
import sparkshop.service.vo.common.ComQueryVo;

import java.util.LinkedList;
import java.util.List;

@Service
public class SeckillTimeServiceImpl implements ISeckillTimeService {

    @Autowired
    SeckillTimeMapper seckillTimeMapper;

    @Autowired
    SeckillActivityMapper seckillActivityMapper;

    /**
     * 获取秒杀时间列表
     * @param queryVo ComQueryVo
     * @return PageResult<SeckillTimeVo>
     */
    @Override
    public PageResult<SeckillTimeVo> getSeckillTimeList(ComQueryVo queryVo) {

        long pageNo   = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        // 查出数据库原始数据
        QueryWrapper<SeckillTime> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("sort");

        Page<SeckillTime> seckillRes = seckillTimeMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);

        // 转可输出vo
        List<SeckillTimeVo> seckillTimeList = new LinkedList<>();
        for (SeckillTime seckillTime : seckillRes.getRecords()) {

            SeckillTimeVo vo = new SeckillTimeVo();
            BeanUtils.copyProperties(seckillTime, vo);
            if (vo.getStatus().equals(1)) {
                vo.setStatusTxt("有效");
            } else {
                vo.setStatusTxt("无效");
            }

            seckillTimeList.add(vo);
        }

        return PageResult.iPageHandle(seckillRes.getTotal(), pageNo, pageSize, seckillTimeList);
    }

    /**
     * 添加秒杀时间
     * @param validate SeckillTimeAddValidate
     */
    @Override
    public void addSeckillTime(SeckillTimeAddValidate validate) {

        // 校验数据局格式
        QueryWrapper<SeckillTime> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);
        List<SeckillTime> oldData = seckillTimeMapper.selectList(queryWrapper);
        checkTime(validate.getStartHour(), validate.getContinueHour(), oldData);

        SeckillTime seckillTime = new SeckillTime();
        BeanUtils.copyProperties(validate, seckillTime);
        seckillTime.setCreateTime(ToolUtils.nowDateTime());

        seckillTimeMapper.insert(seckillTime);
    }

    /**
     * 编辑秒杀时间
     * @param validate SeckillTimeValidate
     */
    @Override
    public void editSeckillTime(SeckillTimeEditValidate validate) {

        // 校验数据局格式
        QueryWrapper<SeckillTime> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);
        queryWrapper.ne("id", validate.getId());
        List<SeckillTime> oldData = seckillTimeMapper.selectList(queryWrapper);
        checkTime(validate.getStartHour(), validate.getContinueHour(), oldData);

        SeckillTime seckillTime = seckillTimeMapper.selectById(validate.getId());
        BeanUtils.copyProperties(validate, seckillTime);
        seckillTime.setUpdateTime(ToolUtils.nowDateTime());

        seckillTimeMapper.updateById(seckillTime);
    }

    /**
     * 删除秒杀时间
     * @param id Integer
     */
    @Override
    public void delSeckillTime(Integer id) {

        SeckillActivity info = seckillActivityMapper.selectOne(new QueryWrapper<SeckillActivity>()
                .eq("seckill_time_id", id).last("limit 1"));
        if (info != null) {
            throw new BusinessException("该时间段下有秒杀商品不可删除");
        }

        seckillTimeMapper.deleteById(id);
    }

    /**
     * 检测时间是否重合
     * @param startHour Integer
     * @param continueHour Integer
     * @param oldData List<SeckillTime>
     */
    private void checkTime(Integer startHour, Integer continueHour, List<SeckillTime> oldData) {

        // 检测时间的有效性
        List<Integer> addTimeMap = new LinkedList<>();
        for (int i = 0; i < continueHour; i++) {
            addTimeMap.add(startHour + i);
        }

        List<Integer> oldTimeArr = new LinkedList<>();
        for (SeckillTime seckillTime : oldData) {

            for (int i = 0; i < seckillTime.getContinueHour(); i++) {
                oldTimeArr.add(seckillTime.getStartHour() + i);
            }
        }

        // 处理是否有交集
        if (addTimeMap.stream().anyMatch(oldTimeArr::contains)) {
            throw new BusinessException("时段已经存在");
        }
    }
}
