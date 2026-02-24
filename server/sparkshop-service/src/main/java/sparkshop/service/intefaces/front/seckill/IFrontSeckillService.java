// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.front.seckill;

import sparkshop.service.vo.front.index.SeckillDetailVo;
import sparkshop.service.vo.front.seckill.SeckillGoodsInfoRequestVo;
import sparkshop.service.vo.front.seckill.SeckillGoodsInfoVo;
import sparkshop.service.vo.front.seckill.SeckillListRequestVo;
import sparkshop.service.vo.front.seckill.SeckillListVo;
import sparkshop.service.vo.front.seckill.SeckillTrailRequestVo;
import sparkshop.service.vo.front.seckill.SeckillTrailVo;

public interface IFrontSeckillService {

    /**
     * 获取秒杀商品详情
     * @param id 秒杀活动ID
     * @return SeckillDetailVo
     */
    SeckillDetailVo getSeckillDetail(Integer id);

    /**
     * 获取秒杀商品信息
     * @param requestVo 请求参数
     * @return SeckillGoodsInfoVo
     */
    SeckillGoodsInfoVo getGoodsInfo(SeckillGoodsInfoRequestVo requestVo);

    /**
     * 秒杀订单试算
     * @param requestVo 请求参数
     * @return SeckillTrailVo
     */
    SeckillTrailVo trail(SeckillTrailRequestVo requestVo);
    
    /**
     * 创建秒杀订单
     * @param requestVo 请求参数
     * @return Object
     */
    Object createOrder(SeckillTrailRequestVo requestVo);
    
    /**
     * 获取秒杀信息列表
     * @param requestVo 请求参数
     * @return SeckillListVo
     */
    SeckillListVo getSeckillList(SeckillListRequestVo requestVo);
}