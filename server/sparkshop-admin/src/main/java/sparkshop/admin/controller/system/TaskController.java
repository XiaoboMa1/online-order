// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.admin.controller.system;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import sparkshop.common.core.AjaxResult;
import sparkshop.common.core.PageResult;
import sparkshop.service.entity.setting.Task;
import sparkshop.service.intefaces.admin.system.ITaskService;
import sparkshop.service.validate.admin.system.TaskValidate;
import sparkshop.service.vo.common.ComQueryVo;

@RequestMapping("admin/task")
@RestController
@Tag(name = "定时任务管理")
public class TaskController {

    @Autowired
    private ITaskService iTaskService;

    @GetMapping("/index")
    @Operation(summary = "定时任务列表")
    public AjaxResult<PageResult<Task>> index(ComQueryVo queryVo) {

        return AjaxResult.success(iTaskService.getTasksPage(queryVo));
    }

    @PostMapping("/edit")
    @Operation(summary = "编辑定时任务")
    public AjaxResult<Object> edit(@RequestBody @Validated TaskValidate validate) {

        iTaskService.editTask(validate);
        return AjaxResult.success();
    }

    @PostMapping("/pause")
    @Operation(summary = "暂停任务")
    public AjaxResult<Object> pause(Integer taskId) {

        return AjaxResult.success();
    }

    @PostMapping("/resume")
    @Operation(summary = "恢复任务")
    public AjaxResult<Object> resume(Integer taskId) {

        return AjaxResult.success();
    }

    @GetMapping("/del")
    @Operation(summary = "删除任务")
    public AjaxResult<Object> del(Integer taskId) {

        return AjaxResult.success();
    }
}
