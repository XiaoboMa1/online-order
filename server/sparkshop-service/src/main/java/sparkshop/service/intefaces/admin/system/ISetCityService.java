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

import sparkshop.service.validate.admin.system.SetCityValidate;
import sparkshop.service.vo.admin.system.SetCityVo;

import java.util.List;

public interface ISetCityService {

    /**
     * 获取所有的城市数据
     * @return List<SetCityVo>
     */
    List<SetCityVo> getAllCity();

    /**
     * 添加城市
     * @param validate SetCityValidate
     */
    void addCity(SetCityValidate validate);

    /**
     * 编辑城市
     * @param validate SetCityValidate
     */
    void editCity(SetCityValidate validate);

    /**
     * 删除城市
     * @param id Integer
     */
    void delCity(Integer id);

    /**
     * 获取所有的地区
     * @param level Integer
     * @return List<SetCityVo>
     */
    List<SetCityVo> getArea(Integer level);
}