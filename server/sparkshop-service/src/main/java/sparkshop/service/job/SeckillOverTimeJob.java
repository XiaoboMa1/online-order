// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.job;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Component;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.seckill.SeckillActivity;
import sparkshop.service.mapper.seckill.SeckillActivityMapper;

@Component
public class SeckillOverTimeJob extends QuartzJobBean {

    @Autowired
    private SeckillActivityMapper seckillActivityMapper;

    /**
     * 秒杀超时
     * @param context JobExecutionContext
     * @throws JobExecutionException
     */
    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {

        SeckillActivity seckillActivity = new SeckillActivity();
        seckillActivity.setStatus(3);
        seckillActivity.setUpdateTime(ToolUtils.nowDateTime());

        seckillActivityMapper.update(seckillActivity, Wrappers.<SeckillActivity>lambdaQuery()
                .lt(SeckillActivity::getEndTime, ToolUtils.nowDateTime()));

    }
}
