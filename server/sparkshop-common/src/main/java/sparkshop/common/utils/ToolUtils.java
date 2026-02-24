// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.common.utils;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateRange;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.crypto.SecureUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;
import sparkshop.common.constant.DateConstant;
import sparkshop.common.exception.BusinessException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;

@Slf4j
public class ToolUtils {

    /**
     * 生成密码
     * @param password String
     * @param salt String
     * @return String
     */
    public static String makePassword(String password, String salt) {
        return SecureUtil.md5(SecureUtil.md5(password + salt) + salt);
    }

    /**
     * 验证密码
     * @param dbPassword String
     * @param password String
     * @param salt String
     * @return String
     */
    public static boolean verifyPassword(String dbPassword, String password, String salt) {
        return Objects.equals(dbPassword, makePassword(password, salt));
    }

    /**
     * 获取当前时间
     * @return LocalDateTime
     */
    public static LocalDateTime nowDateTime() {
        DateTimeFormatter df = DateTimeFormatter.ofPattern(DateConstant.DATE_FORMAT_FULL);
        return LocalDateTime.parse((new DateTime()).toString(), df);
    }

    /**
     * 给定的时间转格式
     * @param time String
     * @ LocalDateTime
     */
    public static LocalDateTime time2LocalDateTime(String time) {
        DateTimeFormatter df = DateTimeFormatter.ofPattern(DateConstant.DATE_FORMAT_FULL);
        return LocalDateTime.parse(time, df);
    }

    /**
     * 清理文本杂质
     * @param input String
     * @return String
     */
    public static String cleanText(String input) {
        String result = input;
        for (int i = 0; i < PATTERNS.length; i++) {
            result = PATTERNS[i].matcher(result).replaceAll(REPLACEMENTS[i]);
        }
        return result;
    }

    private static final Pattern[] PATTERNS = {
            Pattern.compile("\\n+"),  // 合并多个换行
            Pattern.compile(" +"),    // 合并多个空格
            Pattern.compile("#+"),    // 移除所有井号
            Pattern.compile("\\t+")   // 移除所有制表符
    };

    private static final String[] REPLACEMENTS = {
            "\n", " ", "", ""
    };

    /**
     * 获取时间范围
     * @param startDate String
     * @param endDate String
     * @return List<String>
     */
    public static List<String> getDateRange(String startDate, String endDate) {

        DateTime start = DateUtil.parse(startDate);
        DateTime end = DateUtil.parse(endDate);

        DateRange range = DateUtil.range(start, end, DateField.DAY_OF_MONTH);
        List<String> dayRange = new LinkedList<>();
        range.forEach(item -> {
            dayRange.add(DateUtil.format(item, DateConstant.DATE_FORMAT_YEAR_MONTH_DAY));
        });

        return dayRange;
    }

    /**
     * 生成token
     * @return String
     */
    public static String makeToken() {
        long id = IdUtil.getSnowflake(1, 1).nextId();
        return Long.toHexString(id).substring(0, 16).toUpperCase();
    }

    /**
     * 获取文章摘要
     * @param file File
     * @return String
     */
    public static String getFileSHA1(MultipartFile file) {
        try (InputStream fis = file.getInputStream()) {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] buffer = new byte[8192]; // 分块读取，避免大文件内存溢出
            int length;

            while ((length = fis.read(buffer)) != -1) {
                md.update(buffer, 0, length); // 更新摘要
            }

            // 将字节数组转换为十六进制字符串
            byte[] sha1Bytes = md.digest();
            StringBuilder hexString = new StringBuilder();
            for (byte b : sha1Bytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();

        } catch (Exception e) {
            throw new RuntimeException("计算SHA1失败", e);
        }
    }

    /**
     * 删除指定路径的文件
     *
     * @param filePath 文件的绝对路径
     */
    public static void deleteFile(String filePath) {
        Path path = Paths.get(filePath);

        // 检查文件是否存在
        if (!Files.exists(path)) {
            return;
        }

        // 检查是否是文件（不是目录）
        if (!Files.isRegularFile(path)) {
            return;
        }

        try {
            // 执行删除操作
            Files.delete(path);
        } catch (IOException e) {
            log.error("删除文件失败, {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /**
     * 生成订单号
     * @param businessType 业务类型标识 (1-9, A-Z)
     * @return String 订单号格式: 业务标识 + 时间戳(yyyyMMddHHmmss) + 4位随机数
     */
    public static String generateOrderNo(String businessType) {

        // 获取当前时间戳
        DateTime now = DateUtil.date();
        String timestamp = DateUtil.format(now, "yyyyMMddHHmmss");
        
        // 生成4位随机数
        Random random = new Random();
        int randomNum = random.nextInt(10000);
        String randomStr = String.format("%04d", randomNum);
        
        return businessType + timestamp + randomStr;
    }
}
