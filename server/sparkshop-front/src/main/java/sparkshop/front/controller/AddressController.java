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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sparkshop.common.core.AjaxResult;
import sparkshop.common.core.PageResult;
import sparkshop.service.entity.user.UserAddress;
import sparkshop.service.intefaces.front.user.IUserAddressService;
import sparkshop.service.vo.admin.system.SetCityVo;
import sparkshop.service.vo.front.user.UserAddressQueryVo;

import java.util.List;

@RestController
@RequestMapping("api/address")
@Tag(name = "地址接口")
public class AddressController {

    @Autowired
    private IUserAddressService userAddressService;

    @GetMapping("/getDefaultAddress")
    @Operation(summary = "获取用户默认地址")
    public AjaxResult<UserAddress> getDefaultAddress() {

        return AjaxResult.success(userAddressService.getDefaultAddress());
    }

    @GetMapping("/getUserAddress")
    @Operation(summary = "获取用户地址列表（分页）")
    public AjaxResult<PageResult<UserAddress>> getUserAddress(UserAddressQueryVo queryVo) {

        return AjaxResult.success(userAddressService.getUserAddress(queryVo));
    }

    @GetMapping("/area")
    @Operation(summary = "获取区域数据")
    public AjaxResult<List<SetCityVo>> getArea() {

        return AjaxResult.success(userAddressService.getArea());
    }

    @PostMapping("/add")
    @Operation(summary = "添加用户地址")
    public AjaxResult<Object> addAddress(@RequestBody UserAddress userAddress) {
        
        userAddressService.addAddress(userAddress);
        return AjaxResult.success();
    }
}
