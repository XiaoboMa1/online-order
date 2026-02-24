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
import sparkshop.service.entity.seckill.SeckillActivityGoods;
import sparkshop.service.validate.admin.seckill.SeckillAddValidate;
import sparkshop.service.validate.admin.seckill.SeckillEditValidate;
import sparkshop.service.vo.admin.goods.SeckillActivityGoodsVo;
import sparkshop.service.vo.admin.seckill.SeckillActivityVo;
import sparkshop.service.vo.admin.seckill.SeckillQueryVo;

import java.util.List;

public interface ISeckillService {

    /**
     * 获取秒杀商品列表
     * @param queryVo SeckillQueryVo
     * @return PageResult<SeckillActivityVo>
     */
    PageResult<SeckillActivityVo> getSeckillList(SeckillQueryVo queryVo);

    /**
     * 添加秒杀
     * @param validate SeckillAddValidate
     */
    void addSeckill(SeckillAddValidate validate);

    /**
     * 编辑秒杀
     * @param validate SeckillEditValidate
     */
    void editSeckill(SeckillEditValidate validate);

    /**
     * 编辑活动信息
     * @param activityId Integer
     * @return List<SeckillActivityGoodsVo>
     */
    List<SeckillActivityGoodsVo> getActivityInfo(Integer activityId);

    /**
     * 删除秒杀
     * @param activityId Integer
     */
    void delSeckill(Integer activityId);
}
