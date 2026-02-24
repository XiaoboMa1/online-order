// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.admin.website;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.ToolUtils;
import sparkshop.common.utils.TreeTableUtil;
import sparkshop.service.entity.website.ComImages;
import sparkshop.service.entity.website.ComImagesCate;
import sparkshop.service.intefaces.admin.website.IComImagesCateService;
import sparkshop.service.mapper.website.ComImagesCateMapper;
import sparkshop.service.mapper.website.ComImagesMapper;
import sparkshop.service.validate.admin.website.ImageCateValidate;
import sparkshop.service.vo.admin.website.ComImagesCateVo;

import java.util.LinkedList;
import java.util.List;

/**
 * 商品图分类
 */
@Service
public class ComImagesCateServiceImpl implements IComImagesCateService {

    @Autowired
    private ComImagesCateMapper comImagesCateMapper;

    @Autowired
    private ComImagesMapper comImagesMapper;

    /**
     * 获取全部的图片分类
     * @return List<ComImagesVo>
     */
    @Override
    public List<ComImagesCateVo> getAllImagesCate() {

        List<ComImagesCate> imageCateList = comImagesCateMapper.selectList(new QueryWrapper<ComImagesCate>().orderByDesc("id"));
        List<ComImagesCateVo> comImagesCateVo = BeanUtil.copyToList(imageCateList, ComImagesCateVo.class);

        return TreeTableUtil.list2TreeList(comImagesCateVo, "id", "pid", "children");
    }

    /**
     * 添加商品分类
     * @param validate ImageCateValidate
     */
    @Override
    public void addImageCate(ImageCateValidate validate) {

        ComImagesCate info = comImagesCateMapper.selectOne(Wrappers.<ComImagesCate>lambdaQuery()
                .eq(ComImagesCate::getPid, validate.getPid()).eq(ComImagesCate::getName, validate.getName()));
        if (info != null) {
            throw new BusinessException("该分类已经存在");
        }

        ComImagesCate imageCate = new ComImagesCate();
        BeanUtils.copyProperties(validate, imageCate);
        imageCate.setCreateTime(ToolUtils.nowDateTime());

        comImagesCateMapper.insert(imageCate);
    }

    /**
     * 编辑商品分类
     * @param validate ImageCateValidate
     */
    @Override
    public void editImageCate(ImageCateValidate validate) {

        ComImagesCate info = comImagesCateMapper.selectOne(Wrappers.<ComImagesCate>lambdaQuery()
                .eq(ComImagesCate::getPid, validate.getPid())
                .eq(ComImagesCate::getName, validate.getName())
                .ne(ComImagesCate::getId, validate.getId()));
        if (info != null) {
            throw new BusinessException("该分类已经存在");
        }

        ComImagesCate imageCate = comImagesCateMapper.selectById(validate.getId());
        BeanUtils.copyProperties(validate, imageCate);
        imageCate.setUpdateTime(ToolUtils.nowDateTime());

        comImagesCateMapper.updateById(imageCate);
    }

    /**
     * 删除商品分类
     * @param id Integer
     */
    @Override
    public void delImageCate(Integer id) {

        ComImagesCate imageCate = comImagesCateMapper.selectOne(Wrappers.<ComImagesCate>lambdaQuery()
                .eq(ComImagesCate::getPid, id).last("limit 1"));
        if (imageCate != null) {
            throw new BusinessException("该分类下有子分类不可删除");
        }

        ComImages info = comImagesMapper.selectOne(Wrappers.<ComImages>lambdaQuery().eq(ComImages::getCateId, id).last("limit 1"));
        if (info != null) {
            throw new BusinessException("该分类下有图片不可删除");
        }

        comImagesCateMapper.deleteById(id);
    }
}
