package sparkshop.service.impl.admin.user;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.core.PageResult;
import sparkshop.common.utils.StringUtils;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.user.UserLevel;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.helper.ImagesHelper;
import sparkshop.service.intefaces.admin.user.IUserLevelService;
import sparkshop.service.mapper.user.UserLevelMapper;
import sparkshop.service.validate.admin.user.UserLevelAddValidate;
import sparkshop.service.validate.admin.user.UserLevelEditValidate;
import sparkshop.service.vo.admin.user.UserLevelVo;
import sparkshop.service.vo.common.ComQueryVo;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

@Service
public class UserLevelServiceImpl implements IUserLevelService {

    @Autowired
    private UserLevelMapper userLevelMapper;

    @Autowired
    private ImagesHelper imagesHelper;

    @Autowired
    private ConfigHelper configHelper;

    /**
     * 用户等级列表
     * @param queryVo ComQueryVo
     * @return PageResult<UserLevelVo>
     */
    @Override
    public PageResult<UserLevelVo> getUserLevelList(ComQueryVo queryVo) {

        long pageNo   = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        // 查出数据库原始数据
        QueryWrapper<UserLevel> queryWrapper = new QueryWrapper<>();

        if (!StringUtils.isEmpty(queryVo.getName())) {
            queryWrapper.like("title", queryVo.getName());
        }

        queryWrapper.orderByDesc("id");
        Page<UserLevel> userLevelListRes = userLevelMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);

        // 转可输出vo
        List<UserLevelVo> userLevelList = new LinkedList<>();
        Map<String, String> storeDomain = configHelper.getStoreUrlMap();
        for (UserLevel vo : userLevelListRes.getRecords()) {
            UserLevelVo userLevelVo = new UserLevelVo();
            BeanUtils.copyProperties(vo, userLevelVo);

            userLevelVo.setIcon(imagesHelper.getFullImageOneObject(vo.getIcon(), storeDomain));
            userLevelVo.setCardBg(imagesHelper.getFullImageOneObject(vo.getCardBg(), storeDomain));

            userLevelList.add(userLevelVo);
        }

        // 包装成分页
        return PageResult.iPageHandle(userLevelListRes.getTotal(), pageNo, pageSize, userLevelList);
    }

    /**
     * 添加用户等级
     * @param validate UserLevelAddValidate
     */
    @Override
    public void addUserLevel(UserLevelAddValidate validate) {

        UserLevel userLevel = new UserLevel();
        BeanUtils.copyProperties(validate, userLevel);
        userLevel.setCreateTime(ToolUtils.nowDateTime());
        userLevel.setIcon(JSONUtil.toJsonStr(imagesHelper.getSimpleImageOne(validate.getIcon())));
        userLevel.setCardBg(JSONUtil.toJsonStr(imagesHelper.getSimpleImageOne(validate.getCardBg())));

        userLevelMapper.insert(userLevel);
    }

    /**
     * 编辑用户等级
     * @param validate UserLevelValidate
     */
    @Override
    public void editUserLevel(UserLevelEditValidate validate) {

        UserLevel userLevel = new UserLevel();
        BeanUtils.copyProperties(validate, userLevel);
        userLevel.setUpdateTime(ToolUtils.nowDateTime());
        userLevel.setIcon(JSONUtil.toJsonStr(imagesHelper.getSimpleImageOne(validate.getIcon())));
        userLevel.setCardBg(JSONUtil.toJsonStr(imagesHelper.getSimpleImageOne(validate.getCardBg())));

        userLevelMapper.updateById(userLevel);
    }

    /**
     * 删除用户等级
     * @param id Integer
     */
    @Override
    public void delUserLevel(Integer id) {
        userLevelMapper.deleteById(id);
    }
}
