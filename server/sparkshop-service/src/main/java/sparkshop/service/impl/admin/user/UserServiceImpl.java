// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.admin.user;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sparkshop.common.core.PageResult;
import sparkshop.common.enums.SourceEnum;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.StringUtils;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.user.*;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.helper.ImagesHelper;
import sparkshop.service.intefaces.admin.user.IUserService;
import sparkshop.service.mapper.user.*;
import sparkshop.service.validate.admin.user.UserBalanceValidate;
import sparkshop.service.validate.admin.user.UserAddValidate;
import sparkshop.service.validate.admin.user.UserEditValidate;
import sparkshop.service.vo.admin.user.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class UserServiceImpl implements IUserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserGroupMapper userGroupMapper;

    @Autowired
    private UserLevelMapper userLevelMapper;

    @Autowired
    private UserLabelMapper userLabelMapper;

    @Autowired
    private UserLabelRelationMapper userLabelRelationMapper;

    @Autowired
    private UserBalanceLogMapper userBalanceLogMapper;

    @Autowired
    private ImagesHelper imagesHelper;

    @Autowired
    private ConfigHelper configHelper;

    /**
     * 用户列表
     * @param queryVo UserQueryVo
     * @return PageResult<UserVo>
     */
    @Override
    public PageResult<UserVo> getUserList(UserQueryVo queryVo) {

        long pageNo   = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        // 查出数据库原始数据
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        buildWhere(queryWrapper, queryVo);

        queryWrapper.orderByDesc("id");
        Page<User> userListRes = userMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);

        // 转可输出vo
        List<UserVo> userList = new LinkedList<>();
        Map<String, String> storeDomainMap = configHelper.getStoreUrlMap();
        for (User vo : userListRes.getRecords()) {
            UserVo userVo = new UserVo();
            BeanUtils.copyProperties(vo, userVo);

            UserGroup userGroup = userGroupMapper.selectById(vo.getGroupId());
            userVo.setGroupV2(userGroup);

            userVo.setAvatar(imagesHelper.getFullImageOneObject(vo.getAvatar(), storeDomainMap));

            userList.add(userVo);
        }

        // 包装成分页
        return PageResult.iPageHandle(userListRes.getTotal(), pageNo, pageSize, userList);
    }

    /**
     * 构建查询
     * @param queryWrapper QueryWrapper<User>
     */
    private void buildWhere(QueryWrapper<User> queryWrapper, UserQueryVo queryVo) {
        if (queryVo.getVipLevel() != null && queryVo.getVipLevel() > 0) {
            queryWrapper.eq("vip_level", queryVo.getVipLevel());
        }

        if (queryVo.getVipLevel() != null && queryVo.getGroupId() > 0) {
            queryWrapper.eq("group_id", queryVo.getGroupId());
        }

        if (queryVo.getVipLevel() != null && queryVo.getSourceId() > 0) {
            queryWrapper.eq("source_id", queryVo.getSourceId());
        }

        if (!StringUtils.isEmpty(queryVo.getPhone())) {
            queryWrapper.eq("phone", queryVo.getPhone());
        }

        if (!StringUtils.isEmpty(queryVo.getNickname())) {
            queryWrapper.like("nickname", queryVo.getNickname());
        }

        if (!StringUtils.isEmpty(queryVo.getLabelId())) {
            String[] labelIds = queryVo.getLabelId().split(",");
            List<Integer> labelIdStrArr = Arrays.stream(labelIds).map(Integer::parseInt).collect(Collectors.toList());

            List<UserLabelRelation> userLabelRelations = userLabelRelationMapper
                    .selectList(new QueryWrapper<UserLabelRelation>().in("label_id", labelIdStrArr));
            List<Integer> userIds = userLabelRelations.stream().map(UserLabelRelation::getUserId).collect(Collectors.toList());

            queryWrapper.in("id", userIds);
        }

        if (!StringUtils.isEmpty(queryVo.getRegisterStartTime())) {
            queryWrapper.between("register_time", queryVo.getRegisterStartTime() + " 00:00:00", queryVo.getRegisterEndTime() + " 23:59:59");
        }

        if (!StringUtils.isEmpty(queryVo.getLastVisitStartTime())) {
            queryWrapper.between("last_visit_time", queryVo.getLastVisitStartTime() + " 00:00:00", queryVo.getLastVisitEndTime() + " 23:59:59");
        }
    }

    /**
     * 用户基础信息
     * @return UserBaseDataVo
     */
    @Override
    public UserBaseDataVo getUserBase() {

        UserBaseDataVo userBaseDataVo = new UserBaseDataVo();
        // 来源
        Map<Integer, String> source = Stream.of(SourceEnum.values())
                .collect(Collectors.toMap(SourceEnum::getCode, SourceEnum::getMsg));
        userBaseDataVo.setSource(source);

        // 用户分组
        List<UserGroup> userGroupList = userGroupMapper.selectList(new QueryWrapper<UserGroup>().select("id,name"));
        List<UserGroupDataVo> userGroupDataVoList = BeanUtil.copyToList(userGroupList, UserGroupDataVo.class);
        userBaseDataVo.setGroup(userGroupDataVoList);

        // 用户等级
        List<UserLevel> userLevelList = userLevelMapper.selectList(new QueryWrapper<UserLevel>().select("id,title,level"));
        List<UserLevelDataVo> userLevelDataVoList = BeanUtil.copyToList(userLevelList, UserLevelDataVo.class);
        userBaseDataVo.setLevel(userLevelDataVoList);

        // 用户标签
        List<UserLabel> userLabelList = userLabelMapper.selectList(new QueryWrapper<UserLabel>().select("id,name"));
        List<UserLabelDataVo> userLabelDataVoList = BeanUtil.copyToList(userLabelList, UserLabelDataVo.class);
        userBaseDataVo.setLabel(userLabelDataVoList);

        return userBaseDataVo;
    }

    /**
     * 添加用户
     * @param validate UserValidate
     */
    @Override
    public void addUser(UserAddValidate validate) {

        if (validate.getPassword().isBlank()) {
            throw new BusinessException("密码不能为空");
        }

        if (validate.getRegisterTime() == null) {
            throw new BusinessException("注册时间不能为空");
        }

        User user = new User();
        BeanUtils.copyProperties(validate, user);
        user.setAvatar(JSONUtil.toJsonStr(imagesHelper.getSimpleImageOne(validate.getAvatar())));
        user.setPassword(ToolUtils.makePassword(validate.getPassword(), ""));
        user.setRegisterTime(ToolUtils.time2LocalDateTime(validate.getRegisterTime()));
        user.setCreateTime(ToolUtils.nowDateTime());

        userMapper.insert(user);
    }

    /**
     * 编辑用户
     * @param validate UserEditValidate
     */
    @Override
    public void editUser(UserEditValidate validate) {

        if (validate.getRegisterTime() == null) {
            throw new BusinessException("注册时间不能为空");
        }

        User user = userMapper.selectById(validate.getId());
        String password =  user.getPassword();
        BeanUtils.copyProperties(validate, user);
        if (!StringUtils.isEmpty(validate.getPassword())) {
            user.setPassword(ToolUtils.makePassword(validate.getPassword(), ""));
        } else {
            user.setPassword(password);
        }
        user.setAvatar(JSONUtil.toJsonStr(imagesHelper.getSimpleImageOne(validate.getAvatar())));
        user.setUpdateTime(ToolUtils.nowDateTime());

        userMapper.updateById(user);
    }

    /**
     * 更改余额
     * @param validate UserBalanceValidate
     */
    @Override
    @Transactional
    public void changeBalance(UserBalanceValidate validate) {

        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", validate.getUserId());
        queryWrapper.last(" for update");

        User userInfo = userMapper.selectOne(queryWrapper);

        // 用户拥有的余额小于减去的金额，则减去余额
        if (validate.getType().equals(2) && (userInfo.getBalance().compareTo(validate.getBalance())) < 0) {
            validate.setBalance(userInfo.getBalance());
        }

        // 记录日志
        UserBalanceLog userBalanceLog = new UserBalanceLog();
        userBalanceLog.setType(validate.getType());
        userBalanceLog.setUserId(validate.getUserId());
        userBalanceLog.setBalance((validate.getType().equals(1) ? validate.getBalance()
                : BigDecimal.ZERO.subtract(validate.getBalance())));
        userBalanceLog.setRemark("后台修改余额");
        userBalanceLog.setCreateTime(ToolUtils.nowDateTime());

        userBalanceLogMapper.insert(userBalanceLog);

        // 增加
        if (validate.getType().equals(1)) {
            User userSet = new User();
            userSet.setId(validate.getUserId());
            userSet.setBalance(userInfo.getBalance().add(validate.getBalance()));

            userMapper.updateById(userSet);
        } else { // 减少
            User userSet = new User();
            userSet.setId(validate.getUserId());
            userSet.setBalance(userInfo.getBalance().subtract(validate.getBalance()));

            userMapper.updateById(userSet);
        }
    }
}
