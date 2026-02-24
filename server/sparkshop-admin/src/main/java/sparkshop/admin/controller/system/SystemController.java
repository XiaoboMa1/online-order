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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import sparkshop.common.core.AjaxResult;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.intefaces.admin.system.ISystemConfigService;
import sparkshop.service.vo.admin.system.BaseConfigVo;
import sparkshop.service.vo.admin.system.PayConfigVo;
import sparkshop.service.vo.admin.system.StoreConfigVo;

import java.util.Map;

@RequestMapping("admin/system")
@RestController
@Tag(name = "系统配置管理")
public class SystemController {

    @Autowired
    ConfigHelper configHelper;

    @Autowired
    ISystemConfigService iSystemConfigService;

    @GetMapping("/index")
    @Operation(summary = "获取基础配置")
    public AjaxResult<BaseConfigVo> base() {

        return AjaxResult.success(iSystemConfigService.getSystemConfig());
    }

    @PostMapping("/index")
    @Operation(summary = "保存基础配置")
    public AjaxResult<Object> saveBase(@RequestBody Map<String, String> config) {

        configHelper.saveConfig(config);
        return AjaxResult.success();
    }

    @GetMapping("/pay")
    @Operation(summary = "获取支付配置")
    public AjaxResult<PayConfigVo> pay() {

        return AjaxResult.success(iSystemConfigService.getPayConfig());
    }

    @PostMapping("/pay")
    @Operation(summary = "保存支付配置")
    public AjaxResult<Object> savePay(@RequestBody Map<String, String> config) {

        configHelper.saveConfig(config);
        return AjaxResult.success();
    }

    @GetMapping("/miniapp")
    @Operation(summary = "获取小程序配置")
    public AjaxResult<Map<String, String>> miniapp() {

        return AjaxResult.success(configHelper.get("miniapp"));
    }

    @PostMapping("/miniapp")
    @Operation(summary = "保存小程序配置")
    public AjaxResult<Object> saveMiniapp(@RequestBody Map<String, String> config) {

        configHelper.saveConfig(config);
        return AjaxResult.success();
    }

    @GetMapping("/express")
    @Operation(summary = "获取物流配置")
    public AjaxResult<Map<String, String>> express() {

        return AjaxResult.success(configHelper.get("express"));
    }

    @PostMapping("/express")
    @Operation(summary = "保存物流配置")
    public AjaxResult<Object> saveExpress(@RequestBody Map<String, String> config) {

        configHelper.saveConfig(config);
        return AjaxResult.success();
    }

    @GetMapping("/sms")
    @Operation(summary = "获取短信配置")
    public AjaxResult<Map<String, String>> sms() {

        return AjaxResult.success(configHelper.get("sms"));
    }

    @PostMapping("/sms")
    @Operation(summary = "保存短信配置")
    public AjaxResult<Object> saveSms(@RequestBody Map<String, String> config) {

        configHelper.saveConfig(config);
        return AjaxResult.success();
    }

    @GetMapping("/store")
    @Operation(summary = "获取存储配置")
    public AjaxResult<StoreConfigVo> store() {

        return AjaxResult.success(iSystemConfigService.getStoreConfig());
    }

    @PostMapping("/store")
    @Operation(summary = "保存存储配置")
    public AjaxResult<Object> saveStore(@RequestBody Map<String, String> config) {

        configHelper.saveConfig(config);
        return AjaxResult.success();
    }

    @PostMapping("/upload")
    @Operation(summary = "上传证书文件")
    public AjaxResult<Object> upload(@RequestParam("file") MultipartFile file) {

        return AjaxResult.success(iSystemConfigService.uploadFile(file));
    }
}