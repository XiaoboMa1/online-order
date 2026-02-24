// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.admin.helper;

import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import sparkshop.service.entity.setting.Task;
import sparkshop.service.intefaces.admin.system.ITaskService;
import sparkshop.service.job.AutoAppraiseJob;
import sparkshop.service.job.AutoReceiveJob;
import sparkshop.service.job.SeckillOverTimeJob;

import java.util.List;

@Component
@Slf4j
public class QuartzJobInitRunner implements CommandLineRunner {

    @Autowired
    private Scheduler scheduler; // 注入Quartz调度器

    @Autowired
    private ITaskService iTaskService;

    @Override
    public void run(String... args) throws Exception {

        // 1. 从数据库获取所有需要动态管理的定时任务配置
        List<Task> taskList = iTaskService.getAllTasks();

        if (!CollectionUtils.isEmpty(taskList)) {

            // 2. 遍历配置，动态添加到Scheduler
            for (Task task : taskList) {

                String jobName = "job_" + task.getId(); // 确保JobKey唯一
                String jobGroup = "group_dynamic";
                String cronExpression = task.getFrequency(); // 例如 "0 */10 * * * *"

                // 构建JobDetail
                JobBuilder jobBuilder = switch (task.getTaskFlag()) {
                    case "AutoReceive" -> JobBuilder.newJob(AutoReceiveJob.class);
                    case "AutoAppraise" -> JobBuilder.newJob(AutoAppraiseJob.class);
                    default -> JobBuilder.newJob(SeckillOverTimeJob.class);
                };

                JobDetail jobDetail = jobBuilder.withIdentity(jobName, jobGroup).build();

                // 构建CronTrigger
                CronTrigger trigger = TriggerBuilder.newTrigger()
                        .withIdentity("trigger_" + task.getId(), jobGroup) // 确保TriggerKey唯一
                        .withSchedule(CronScheduleBuilder.cronSchedule(cronExpression))
                        .startNow() // 立即生效
                        .build();

                // 3. 将JobDetail和Trigger注册到Scheduler
                try {
                    if (!scheduler.checkExists(jobDetail.getKey())) {
                        scheduler.scheduleJob(jobDetail, trigger);
                    }
                } catch (SchedulerException e) {
                    log.error("定时任务错误, {}", e.getMessage());
                }
            }

            // 4. 启动调度器（如果尚未启动）
            if (!scheduler.isStarted()) {
                scheduler.start();
            }
            System.out.println("所有动态定时任务已加载完毕.");
        }
    }
}
