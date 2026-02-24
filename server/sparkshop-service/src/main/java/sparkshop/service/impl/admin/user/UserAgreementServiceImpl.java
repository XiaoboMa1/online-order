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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.user.UserAgreement;
import sparkshop.service.intefaces.admin.user.IUserAgreementService;
import sparkshop.service.mapper.user.UserAgreementMapper;
import sparkshop.service.validate.admin.user.UserAgreementValidate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserAgreementServiceImpl implements IUserAgreementService {

    @Autowired
    private UserAgreementMapper userAgreementMapper;

    /**
     * 获取全部的协议
     * @return List<Map<Integer, String>>
     */
    @Override
    public Map<Integer, String> getAgreementList() {

        List<UserAgreement> agreementList = userAgreementMapper.selectList(new QueryWrapper<>());

        Map<Integer, String> returnData = new HashMap<>();
        // 写入默认数据
        returnData.put(1, "");
        returnData.put(2, "");

        for (UserAgreement userAgreement : agreementList) {
            returnData.put(userAgreement.getType(), userAgreement.getContent());
        }

        return returnData;
    }

    /**
     * 编辑协议
     * @param validate UserAgreementValidate
     */
    @Override
    public void editAgreement(UserAgreementValidate validate) {

        UserAgreement info = userAgreementMapper.selectOne(Wrappers.<UserAgreement>lambdaQuery()
                .eq(UserAgreement::getType, validate.getType()));

        if (info == null) {

            UserAgreement userAgreement = new UserAgreement();
            userAgreement.setType(validate.getType());
            userAgreement.setContent(validate.getContent());
            userAgreement.setCreateTime(ToolUtils.nowDateTime());

            userAgreementMapper.insert(userAgreement);
        } else {

            BeanUtils.copyProperties(info, validate);
            info.setUpdateTime(ToolUtils.nowDateTime());

            userAgreementMapper.updateById(info);
        }
    }
}