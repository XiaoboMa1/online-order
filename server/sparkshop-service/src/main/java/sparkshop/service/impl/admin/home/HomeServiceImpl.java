// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.admin.home;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.admin.AdminUser;
import sparkshop.service.helper.AdminUserHelper;
import sparkshop.service.intefaces.admin.home.IHomeService;
import sparkshop.service.entity.order.Order;
import sparkshop.service.entity.user.User;
import sparkshop.service.entity.user.UserPv;
import sparkshop.service.mapper.admin.AdminUserMapper;
import sparkshop.service.mapper.order.OrderMapper;
import sparkshop.service.mapper.user.UserMapper;
import sparkshop.service.mapper.user.UserPvMapper;
import sparkshop.service.validate.admin.login.PasswordValidate;
import sparkshop.service.vo.admin.home.HomeDataVo;
import sparkshop.service.vo.admin.home.OrderChartsData;
import sparkshop.service.vo.admin.home.OrderData;
import sparkshop.service.vo.admin.home.RegData;
import sparkshop.service.vo.admin.login.AdminLoginDataVo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

import static sparkshop.common.constant.DateConstant.DATE_FORMAT_YEAR_MONTH_DAY;

@Service
public class HomeServiceImpl implements IHomeService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserPvMapper userPvMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private AdminUserHelper adminUserHelper;

    @Autowired
    private AdminUserMapper adminUserMapper;

    /**
     * 首页统计数据
     * @return HomeDataVo
     */
    @Override
    public HomeDataVo getHomeData() {

        HomeDataVo homeDataVo = new HomeDataVo();
        // 销售数据
        homeDataVo.setSellData(sellAmountData());
        // 访问数据
        homeDataVo.setPvData(userPVData());
        // 订单量
        homeDataVo.setOrderData(orderData());
        // 用户注册数据
        homeDataVo.setUserData(userData());
        // 订单统计图
        homeDataVo.setOrderChartsData(fifteenDayOrderData());
        // 注册统计图
        homeDataVo.setRegData(registerData());

        return homeDataVo;
    }

    /**
     * 编辑密码
     * @param validate PasswordValidate
     */
    @Override
    public void changePassword(PasswordValidate validate) {

        AdminLoginDataVo adminUser = adminUserHelper.getUserInfo();
        AdminUser userInfo = adminUserMapper.selectById(adminUser.getAdminId());

        String md5Pwd = ToolUtils.makePassword(validate.getOldPwd(), userInfo.getSalt());
        if (!md5Pwd.equals(userInfo.getPassword())) {
            throw new BusinessException("旧密码错误");
        }

        String salt = IdUtil.simpleUUID();
        userInfo.setSalt(salt);
        userInfo.setPassword(ToolUtils.makePassword(validate.getNewPwd(), salt));
        adminUserMapper.updateById(userInfo);
    }

    /**
     * 销售金额数据
     * @return OrderData
     */
    private OrderData sellAmountData() {

        OrderData orderData = new OrderData();

        // 今日销售额
        String today = DateUtil.today();
        Order todayData = getDataByDate(today, today);
        if (todayData == null) {
            orderData.setTodayData(new BigDecimal(0));
        } else {
            orderData.setTodayData(todayData.getSumPayAmount());
        }

        // 昨日销售额
        String yesterday = DateUtil.yesterday().toString(DATE_FORMAT_YEAR_MONTH_DAY);
        Order yesterdayData = getDataByDate(yesterday, yesterday);
        if (yesterdayData == null) {
            orderData.setDayRatio("--");
        } else {
            BigDecimal ratio;
            BigDecimal zero = new BigDecimal(0);

            if (BigDecimal.ZERO.compareTo(yesterdayData.getSumPayAmount()) == 0) {
                ratio = zero;
            } else {
                BigDecimal todayPayPrice = zero;
                if (todayData != null) {
                    todayPayPrice = todayData.getSumPayAmount();
                }

                ratio = (todayPayPrice.subtract(yesterdayData.getSumPayAmount()))
                        .divide(yesterdayData.getSumPayAmount(), 2, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal(100));
            }

            orderData.setDayRatio(ratio.toString());
        }

        // 周环比销售
        String weekDay = DateUtil.offsetDay(new Date(), -7).toString(DATE_FORMAT_YEAR_MONTH_DAY);
        Order weekData = getDataByDate(weekDay, weekDay);

        String preWeekDateStart = DateUtil.offsetDay(new Date(), -14).toString(DATE_FORMAT_YEAR_MONTH_DAY);
        String preWeekDateEnd = DateUtil.offsetDay(new Date(), -8).toString(DATE_FORMAT_YEAR_MONTH_DAY);
        Order preWeekData = getDataByDate(preWeekDateStart, preWeekDateEnd);

        if (preWeekData == null) {
            orderData.setWeekRatio("--");
        } else {

            BigDecimal ratio2;
            BigDecimal zero = new BigDecimal(0);

            if (BigDecimal.ZERO.compareTo(preWeekData.getSumPayAmount()) == 0) {
                ratio2 = zero;
            } else {
                BigDecimal weekPrice = zero;
                if (weekData != null) {
                    weekPrice = weekData.getSumPayAmount();
                }

                ratio2 = (weekPrice.subtract(preWeekData.getSumPayAmount()))
                        .divide(preWeekData.getSumPayAmount(), 2, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal(100));
            }

            orderData.setWeekRatio(ratio2.toString());
        }

        // 本月销售额
        Date date = DateUtil.parse(DateUtil.today());
        Order monthData = orderMapper.selectOne(new QueryWrapper<Order>()
                        .select("sum(pay_price) as sumPayAmount")
                        .eq("pay_status", 2)
                        .ge("create_time", LocalDateTimeUtil.parse(DateUtil.format(date, "yyyy-MM-01") + "T00:00:00"))
        );
        if (monthData == null) {
            orderData.setMonthData(new BigDecimal(0));
        } else {
            orderData.setMonthData(monthData.getSumPayAmount());
        }

        return orderData;
    }

    /**
     * 用户pv数据
     * @return OrderData
     */
    private OrderData userPVData() {

        OrderData orderData = new OrderData();

        // 今日访问数据
        String today = DateUtil.today();
        UserPv todayData = getPvByDate(today, today);
        if (todayData == null) {
            orderData.setTodayData(new BigDecimal(0));
        } else {
            orderData.setTodayData(todayData.getTotalPv());
        }

        // 昨日访问数据
        String yesterday = DateUtil.yesterday().toString(DATE_FORMAT_YEAR_MONTH_DAY);
        UserPv yesterdayData = getPvByDate(yesterday, yesterday);
        if (yesterdayData == null) {
            orderData.setDayRatio("--");
        } else {
            BigDecimal ratio;
            BigDecimal zero = new BigDecimal(0);

            if (BigDecimal.ZERO.compareTo(yesterdayData.getTotalPv()) == 0) {
                ratio = zero;
            } else {
                BigDecimal todayPv = zero;
                if (todayData != null) {
                    todayPv = todayData.getTotalPv();
                }

                ratio = (todayPv.subtract(yesterdayData.getTotalPv()))
                        .divide(yesterdayData.getTotalPv(), 2, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal(100));
            }

            orderData.setDayRatio(ratio.toString());
        }

        // 周环比访问数据
        String weekDay = DateUtil.offsetDay(new Date(), -7).toString(DATE_FORMAT_YEAR_MONTH_DAY);
        UserPv weekData = getPvByDate(weekDay, weekDay);

        String preWeekDateStart = DateUtil.offsetDay(new Date(), -14).toString(DATE_FORMAT_YEAR_MONTH_DAY);
        String preWeekDateEnd = DateUtil.offsetDay(new Date(), -8).toString(DATE_FORMAT_YEAR_MONTH_DAY);
        UserPv preWeekData = getPvByDate(preWeekDateStart, preWeekDateEnd);

        if (preWeekData == null) {
            orderData.setWeekRatio("--");
        } else {

            BigDecimal ratio2;
            BigDecimal zero = new BigDecimal(0);

            if (BigDecimal.ZERO.compareTo(preWeekData.getTotalPv()) == 0) {
                ratio2 = zero;
            } else {
                BigDecimal weekPv = zero;
                if (weekData != null) {
                    weekPv = weekData.getTotalPv();
                }

                ratio2 = (weekPv.subtract(preWeekData.getTotalPv()))
                        .divide(preWeekData.getTotalPv(), 2, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal(100));
            }

            orderData.setWeekRatio(ratio2.toString());
        }

        // 本月访问数据
        Date date = DateUtil.parse(DateUtil.today());
        UserPv monthData = userPvMapper.selectOne(new QueryWrapper<UserPv>()
                .select("count(*) as totalPv")
                .ge("create_time", LocalDateTimeUtil.parse(DateUtil.format(date, "yyyy-MM-01") + "T00:00:00"))
        );
        if (monthData == null) {
            orderData.setMonthData(new BigDecimal(0));
        } else {
            orderData.setMonthData(monthData.getTotalPv());
        }

        return orderData;
    }

    /**
     * 订单数量数据
     * @return OrderData
     */
    private OrderData orderData() {

        OrderData orderData = new OrderData();

        // 今日订单量
        String today = DateUtil.today();
        Order todayData = getOrderByDate(today, today);
        if (todayData == null) {
            orderData.setTodayData(new BigDecimal(0));
        } else {
            orderData.setTodayData(todayData.getTotalDataNum());
        }

        // 昨日订单量
        String yesterday = DateUtil.yesterday().toString(DATE_FORMAT_YEAR_MONTH_DAY);
        Order yesterdayData = getOrderByDate(yesterday, yesterday);
        if (yesterdayData == null) {
            orderData.setDayRatio("--");
        } else {
            BigDecimal ratio;
            BigDecimal zero = new BigDecimal(0);

            if (BigDecimal.ZERO.compareTo(yesterdayData.getTotalDataNum()) == 0) {
                ratio = zero;
            } else {
                BigDecimal todayOrderNum = zero;
                if (todayData != null) {
                    todayOrderNum = todayData.getTotalDataNum();
                }

                ratio = (todayOrderNum.subtract(yesterdayData.getTotalDataNum()))
                        .divide(yesterdayData.getTotalDataNum(), 2, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal(100));
            }

            orderData.setDayRatio(ratio.toString());
        }

        // 周环比订单量
        String weekDay = DateUtil.offsetDay(new Date(), -7).toString(DATE_FORMAT_YEAR_MONTH_DAY);
        Order weekData = getOrderByDate(weekDay, weekDay);

        String preWeekDateStart = DateUtil.offsetDay(new Date(), -14).toString(DATE_FORMAT_YEAR_MONTH_DAY);
        String preWeekDateEnd = DateUtil.offsetDay(new Date(), -8).toString(DATE_FORMAT_YEAR_MONTH_DAY);
        Order preWeekData = getOrderByDate(preWeekDateStart, preWeekDateEnd);

        if (preWeekData == null) {
            orderData.setWeekRatio("--");
        } else {

            BigDecimal ratio2;
            BigDecimal zero = new BigDecimal(0);

            if (BigDecimal.ZERO.compareTo(preWeekData.getTotalDataNum()) == 0) {
                ratio2 = zero;
            } else {
                BigDecimal weekOrderNum = zero;
                if (weekData != null) {
                    weekOrderNum = weekData.getTotalDataNum();
                }

                ratio2 = (weekOrderNum.subtract(preWeekData.getTotalDataNum()))
                        .divide(preWeekData.getTotalDataNum(), 2, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal(100));
            }

            orderData.setWeekRatio(ratio2.toString());
        }

        // 本月订单量
        Date date = DateUtil.parse(DateUtil.today());
        Order monthData = orderMapper.selectOne(new QueryWrapper<Order>()
                .select("count(*) as totalDataNum")
                .eq("pay_status", 2)
                .ge("create_time", LocalDateTimeUtil.parse(DateUtil.format(date, "yyyy-MM-01") + "T00:00:00"))
        );
        if (monthData == null) {
            orderData.setMonthData(new BigDecimal(0));
        } else {
            orderData.setMonthData(monthData.getTotalDataNum());
        }

        return orderData;
    }

    /**
     * 用户注册数量
     * @return OrderData
     */
    private OrderData userData() {

        OrderData orderData = new OrderData();

        // 今日注册用户数
        String today = DateUtil.today();
        User todayData = getUserByDate(today, today);
        if (todayData == null) {
            orderData.setTodayData(new BigDecimal(0));
        } else {
            orderData.setTodayData(todayData.getTotalRegNum());
        }

        // 昨日注册用户数
        String yesterday = DateUtil.yesterday().toString(DATE_FORMAT_YEAR_MONTH_DAY);
        User yesterdayData = getUserByDate(yesterday, yesterday);
        if (yesterdayData == null) {
            orderData.setDayRatio("--");
        } else {
            BigDecimal ratio;
            BigDecimal zero = new BigDecimal(0);

            if (BigDecimal.ZERO.compareTo(yesterdayData.getTotalRegNum()) == 0) {
                ratio = zero;
            } else {
                BigDecimal todayRegNum = zero;
                if (todayData != null) {
                    todayRegNum = todayData.getTotalRegNum();
                }

                ratio = (todayRegNum.subtract(yesterdayData.getTotalRegNum()))
                        .divide(yesterdayData.getTotalRegNum(), 2, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal(100));
            }

            orderData.setDayRatio(ratio.toString());
        }

        // 周环比注册用户数
        String weekDay = DateUtil.offsetDay(new Date(), -7).toString(DATE_FORMAT_YEAR_MONTH_DAY);
        User weekData = getUserByDate(weekDay, weekDay);

        String preWeekDateStart = DateUtil.offsetDay(new Date(), -14).toString(DATE_FORMAT_YEAR_MONTH_DAY);
        String preWeekDateEnd = DateUtil.offsetDay(new Date(), -8).toString(DATE_FORMAT_YEAR_MONTH_DAY);
        User preWeekData = getUserByDate(preWeekDateStart, preWeekDateEnd);

        if (preWeekData == null) {
            orderData.setWeekRatio("--");
        } else {

            BigDecimal ratio2;
            BigDecimal zero = new BigDecimal(0);

            if (BigDecimal.ZERO.compareTo(preWeekData.getTotalRegNum()) == 0) {
                ratio2 = zero;
            } else {
                BigDecimal weekRegNum = zero;
                if (weekData != null) {
                    weekRegNum = weekData.getTotalRegNum();
                }

                ratio2 = (weekRegNum.subtract(preWeekData.getTotalRegNum()))
                        .divide(preWeekData.getTotalRegNum(), 2, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal(100));
            }

            orderData.setWeekRatio(ratio2.toString());
        }

        // 本月注册用户数
        Date date = DateUtil.parse(DateUtil.today());
        User monthData = userMapper.selectOne(new QueryWrapper<User>()
                .select("count(*) as totalDataNum")
                .ge("register_time", LocalDateTimeUtil.parse(DateUtil.format(date, "yyyy-MM-01") + "T00:00:00"))
        );
        if (monthData == null) {
            orderData.setMonthData(new BigDecimal(0));
        } else {
            orderData.setMonthData(monthData.getTotalRegNum());
        }

        return orderData;
    }

    /**
     * 最近15天数据
     * @return OrderChartsData
     */
    private OrderChartsData fifteenDayOrderData() {

        OrderChartsData orderChartsData = new OrderChartsData();

        String weekDay = DateUtil.offsetDay(new Date(), -15).toString(DATE_FORMAT_YEAR_MONTH_DAY);
        String today = DateUtil.today();
        HashMap<String, BigDecimal> orderNumData = new HashMap<>();
        HashMap<String, BigDecimal> orderAmountData = new HashMap<>();
        List<String> timeLine = new LinkedList<>();

        for (int i = 15; i > 0; i--) {

            String day = DateUtil.offsetDay(new Date(), -i).toString(DATE_FORMAT_YEAR_MONTH_DAY);
            orderNumData.put(day, new BigDecimal(0));
            orderAmountData.put(day, new BigDecimal(0));

            timeLine.add(day);
        }

        List<Order> orderList = orderMapper.selectList(new QueryWrapper<Order>()
                .select("DATE_FORMAT(create_time, '%Y-%m-%d') as `day`,count(*) as totalDataNum,sum(pay_price) as sumPayAmount")
                .eq("pay_status", 2)
                .ge("create_time", LocalDateTimeUtil.parse(weekDay + "T00:00:00"))
                .le("create_time", LocalDateTimeUtil.parse(today + "T23:59:59"))
                .groupBy("DATE_FORMAT(create_time, '%Y-%m-%d')")
        );

        if (!CollectionUtil.isEmpty(orderList)) {
            for (Order order : orderList) {
                orderNumData.put(order.getDay(), order.getTotalDataNum());
                orderAmountData.put(order.getDay(), order.getSumPayAmount());
            }
        }

        List<BigDecimal> numData = new LinkedList<>();
        orderNumData.forEach((key, val) -> {
            numData.add(val);
        });

        List<BigDecimal> amountData = new LinkedList<>();
        orderAmountData.forEach((key, val) -> {
            amountData.add(val);
        });

        orderChartsData.setNumData(numData);
        orderChartsData.setAmountData(amountData);
        orderChartsData.setTimeLine(timeLine);

        return orderChartsData;
    }

    /**
     * 注册统计图
     * @return RegData
     */
    private RegData registerData() {

        RegData regData = new RegData();

        String weekDay = DateUtil.offsetDay(new Date(), -15).toString(DATE_FORMAT_YEAR_MONTH_DAY);
        String today = DateUtil.today();
        HashMap<String, BigDecimal> regNumData = new HashMap<>();
        List<String> timeLine = new LinkedList<>();

        for (int i = 15; i > 0; i--) {

            String day = DateUtil.offsetDay(new Date(), -i).toString(DATE_FORMAT_YEAR_MONTH_DAY);
            regNumData.put(day, new BigDecimal(0));

            timeLine.add(day);
        }

        List<User> userList = userMapper.selectList(new QueryWrapper<User>()
                .select("DATE_FORMAT(register_time, '%Y-%m-%d') as `day`,count(*) as totalRegNum")
                .ge("register_time", LocalDateTimeUtil.parse(weekDay + "T00:00:00"))
                .le("register_time", LocalDateTimeUtil.parse(today + "T23:59:59"))
                .groupBy("DATE_FORMAT(register_time, '%Y-%m-%d')")
        );

        if (!CollectionUtil.isEmpty(userList)) {
            for (User user : userList) {
                regNumData.put(user.getDay(), user.getTotalRegNum());
            }
        }

        List<BigDecimal> regNum = new LinkedList<>();
        regNumData.forEach((key, val) -> {
            regNum.add(val);
        });

        regData.setNumData(regNum);
        regData.setTimeLine(timeLine);

        return regData;
    }

    /**
     * 订单金额数据
     * @param dateStart string
     * @param dateEnd string
     * @return Order
     */
    private Order getDataByDate(String dateStart, String dateEnd) {
        return orderMapper.selectOne(new QueryWrapper<Order>()
                .select("sum(pay_price) as sumPayAmount")
                .eq("pay_status", 2)
                .between("create_time",
                        LocalDateTimeUtil.parse(dateStart + "T00:00:00"),
                        LocalDateTimeUtil.parse(dateEnd + "T23:59:59"))
        );
    }

    /**
     * 用户pv数据查询
     * @param dateStart string
     * @param dateEnd string
     * @return UserPv
     */
    private UserPv getPvByDate(String dateStart, String dateEnd) {
        return userPvMapper.selectOne(new QueryWrapper<UserPv>()
                .select("count(*) as totalPv")
                .between("create_time",
                        LocalDateTimeUtil.parse(dateStart + "T00:00:00"),
                        LocalDateTimeUtil.parse(dateEnd + "T23:59:59"))
        );
    }

    /**
     * 订单数量数据
     * @param dateStart string
     * @param dateEnd string
     * @return Order
     */
    private Order getOrderByDate(String dateStart, String dateEnd) {
        return orderMapper.selectOne(new QueryWrapper<Order>()
                .select("count(*) as totalDataNum")
                .eq("pay_status", 2)
                .between("create_time",
                        LocalDateTimeUtil.parse(dateStart + "T00:00:00"),
                        LocalDateTimeUtil.parse(dateEnd + "T23:59:59"))
        );
    }

    /**
     * 用户注册数据
     * @param dateStart string
     * @param dateEnd string
     * @return Order
     */
    private User getUserByDate(String dateStart, String dateEnd) {
        return userMapper.selectOne(new QueryWrapper<User>()
                .select("count(*) as totalRegNum")
                .between("register_time",
                        LocalDateTimeUtil.parse(dateStart + "T00:00:00"),
                        LocalDateTimeUtil.parse(dateEnd + "T23:59:59"))
        );
    }
}
