// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.admin.seckill;

import sparkshop.common.core.PageResult;
import sparkshop.service.validate.admin.seckill.SeckillTimeAddValidate;
import sparkshop.service.validate.admin.seckill.SeckillTimeEditValidate;
import sparkshop.service.vo.admin.seckill.SeckillTimeVo;
import sparkshop.service.vo.common.ComQueryVo;

public interface ISeckillTimeService {

    /**
     * 获取秒杀时间列表
     * @param queryVo ComQueryVo
     * @return PageResult<SeckillTimeVo>
     */
    PageResult<SeckillTimeVo> getSeckillTimeList(ComQueryVo queryVo);

    /**
     * 添加秒杀时间
     * @param validate SeckillTimeValidate
     */
    void addSeckillTime(SeckillTimeAddValidate validate);

    /**
     * 编辑秒杀时间
     * @param validate SeckillTimeEditValidate
     */
    void editSeckillTime(SeckillTimeEditValidate validate);

    /**
     * 删除秒杀时间
     * @param id Integer
     */
    void delSeckillTime(Integer id);
}
