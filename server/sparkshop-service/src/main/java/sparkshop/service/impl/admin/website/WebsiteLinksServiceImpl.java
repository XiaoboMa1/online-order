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
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.core.PageResult;
import sparkshop.common.utils.StringUtils;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.website.WebsiteLinks;
import sparkshop.service.intefaces.admin.website.IWebsiteLinksService;
import sparkshop.service.mapper.website.WebsiteLinksMapper;
import sparkshop.service.validate.admin.website.WebsiteValidate;
import sparkshop.service.vo.admin.website.WebsiteLinksVo;
import sparkshop.service.vo.common.ComQueryVo;

import java.util.LinkedList;
import java.util.List;

@Service
public class WebsiteLinksServiceImpl implements IWebsiteLinksService {

    @Autowired
    WebsiteLinksMapper websiteLinksMapper;

    /**
     * 获取友情链接地址
     * @param queryVo ComQueryVo
     * @return PageResult<WebsiteVo>
     */
    @Override
    public PageResult<WebsiteLinksVo> getWebsiteLinksList(ComQueryVo queryVo) {

        long pageNo   = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        // 查出数据库原始数据
        QueryWrapper<WebsiteLinks> queryWrapper = new QueryWrapper<>();
        if (!StringUtils.isEmpty(queryVo.getName())) {
            queryWrapper.like("name", queryVo.getName());
        }

        queryWrapper.orderByDesc("id");
        Page<WebsiteLinks> websiteLinksRes = websiteLinksMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);
        // 转可输出vo
        List<WebsiteLinksVo> websiteLinksVoList = BeanUtil.copyToList(websiteLinksRes.getRecords(), WebsiteLinksVo.class);

        // 包装成分页
        return PageResult.iPageHandle(websiteLinksRes.getTotal(), pageNo, pageSize, websiteLinksVoList);
    }

    /**
     * 添加友情链接
     * @param validate WebsiteValidate
     */
    @Override
    public void addWebsiteLinks(WebsiteValidate validate) {

        WebsiteLinks websiteLinks = new WebsiteLinks();
        BeanUtils.copyProperties(validate, websiteLinks);
        websiteLinks.setCreateTime(ToolUtils.nowDateTime());

        websiteLinksMapper.insert(websiteLinks);
    }

    /**
     * 编辑友情链接
     * @param validate WebsiteValidate
     */
    @Override
    public void editWebsiteLinks(WebsiteValidate validate) {

        WebsiteLinks info = websiteLinksMapper.selectById(validate.getId());
        BeanUtils.copyProperties(validate, info);
        info.setUpdateTime(ToolUtils.nowDateTime());

        websiteLinksMapper.updateById(info);
    }

    /**
     * 删除友链
     * @param id Integer
     */
    @Override
    public void delWebsiteLinks(Integer id) {

        websiteLinksMapper.deleteById(id);
    }
}