// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.admin.system;

import sparkshop.common.core.PageResult;
import sparkshop.service.entity.setting.Task;
import sparkshop.service.validate.admin.system.TaskValidate;
import sparkshop.service.vo.common.ComQueryVo;

import java.util.List;

public interface ITaskService {

    /**
     * 获取全部的任务
     * @return List<Task>
     */
    List<Task> getAllTasks();

    /**
     *
     * @param queryVo ComQueryVo
     * @return PageResult<Task>
     */
    PageResult<Task> getTasksPage(ComQueryVo queryVo);

    /**
     * 编辑定时任务
     * @param validate TaskValidate
     */
    void editTask(TaskValidate validate);
}
