package com.xue.demo.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 工具示例：日期时间。
 */
@Component
public class DateTimeTools {

    @Tool(description = "获取指定时区的当前日期和时间")
    public String now(
            @ToolParam(description = "IANA 时区名称，例如 Asia/Shanghai、UTC；留空则使用系统默认时区") String zoneId) {
        ZoneId zone;
        try {
            zone = zoneId == null || zoneId.isBlank()
                    ? ZoneId.systemDefault()
                    : ZoneId.of(zoneId.trim());
        } catch (Exception e) {
            zone = ZoneId.systemDefault();
        }
        String now = ZonedDateTime.now(zone).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss zzz"));
        return "当前时间：" + now;
    }
}