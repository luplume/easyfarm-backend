package com.easyfarm.utils;

import com.easyfarm.common.Constants;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 产品编号生成工具类
 * 格式：PROD + 年月日 + 4位序号，例如：PROD202603010001
 */
public class ProductCodeGenerator {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final AtomicInteger sequence = new AtomicInteger(1);
    private static volatile String currentDate = "";

    private ProductCodeGenerator() {
    }

    /**
     * 生成产品编号
     * @return 产品编号
     */
    public static synchronized String generate() {
        String today = LocalDate.now().format(DATE_FORMATTER);
        
        if (!today.equals(currentDate)) {
            currentDate = today;
            sequence.set(1);
        }
        
        int seq = sequence.getAndIncrement();
        return Constants.PRODUCT_CODE_PREFIX + today + String.format("%04d", seq);
    }

    /**
     * 根据数据库中已有的最大编号生成新的产品编号
     * @param maxCode 数据库中当前最大的产品编号
     * @return 新的产品编号
     */
    public static synchronized String generate(String maxCode) {
        String today = LocalDate.now().format(DATE_FORMATTER);
        String newCodePrefix = Constants.PRODUCT_CODE_PREFIX + today;
        
        if (maxCode != null && maxCode.startsWith(newCodePrefix)) {
            String seqStr = maxCode.substring(newCodePrefix.length());
            try {
                int seq = Integer.parseInt(seqStr) + 1;
                return newCodePrefix + String.format("%04d", seq);
            } catch (NumberFormatException e) {
                return generate();
            }
        }
        
        currentDate = today;
        sequence.set(1);
        return newCodePrefix + String.format("%04d", 1);
    }
}
