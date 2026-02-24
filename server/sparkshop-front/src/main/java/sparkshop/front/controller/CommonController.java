// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.front.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import sparkshop.common.core.AjaxResult;
import sparkshop.service.intefaces.front.common.ICommonService;
import sparkshop.service.vo.common.ComUploadVo;
import sparkshop.service.vo.common.SmsRequestVo;
import jakarta.validation.Valid;

@RestController
@RequestMapping("api/common")
@Tag(name = "通用接口")
public class CommonController {

    @Autowired
    private ICommonService commonService;

    @PostMapping("/upload")
    @Operation(summary = "上传图片")
    public AjaxResult<ComUploadVo> upload(MultipartFile file) {

        return AjaxResult.success(commonService.upload(file));
    }

    @PostMapping("/sendMsg")
    @Operation(summary = "发送短信验证码")
    public AjaxResult<Object> sendMsg(@Valid @RequestBody SmsRequestVo smsRequest) {

        commonService.sendSmsCode(smsRequest);
        return AjaxResult.success();
    }
}
