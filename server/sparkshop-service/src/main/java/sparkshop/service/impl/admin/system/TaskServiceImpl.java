// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.admin.system;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.core.PageResult;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.setting.Task;
import sparkshop.service.intefaces.admin.system.ITaskService;
import sparkshop.service.mapper.setting.TaskMapper;
import sparkshop.service.validate.admin.system.TaskValidate;
import sparkshop.service.vo.common.ComQueryVo;

import java.util.List;

@Service
public class TaskServiceImpl implements ITaskService {

    @Autowired
    private TaskMapper taskMapper;

    /**
     * 获取全部的任务
     * @return List<Task>
     */
    @Override
    public List<Task> getAllTasks() {

        return taskMapper.selectList(new QueryWrapper<>());
    }

    /**
     * 任务列表
     * @param queryVo ComQueryVo
     * @return PageResult<Task>
     */
    public PageResult<Task> getTasksPage(ComQueryVo queryVo) {

        long pageNo   = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        QueryWrapper<Task> queryWrapper = new QueryWrapper<>();

        if (!queryVo.getName().isBlank()) {
            queryWrapper.like("title", queryVo.getName());
        }
        queryWrapper.orderByDesc("sort");

        Page<Task> tasks = taskMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);
        return PageResult.iPageHandle(tasks.getTotal(), pageNo, pageSize, tasks.getRecords());
    }

    /**
     * 编辑定时任务
     * @param validate TaskValidate
     */
    @Override
    public void editTask(TaskValidate validate) {

        Task task = new Task();
        BeanUtils.copyProperties(validate, task);
        task.setUpdateTime(ToolUtils.nowDateTime());

        taskMapper.updateById(task);
    }
}