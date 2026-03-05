package com.example.demo.util;

import com.example.demo.entity.ClientInfo;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * 客户端信息获取工具类
 */
@Component
public class ClientInfoUtil {

    /**
     * 获取当前请求的IP地址、设备信息和地理位置
     */


//    private ClientInfo clientInfo;

    public ClientInfo getClientInfo() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String ipAddress = getClientIP(request);
            String userAgent = request.getHeader("User-Agent");
            // 地理位置可以通过IP查询API获取，这里暂时设为unknown
            String location = "unknown";
            return new ClientInfo(ipAddress, userAgent, location);
        }
        return new ClientInfo("unknown", "unknown", "unknown");
    }

    /**
     * 获取客户端真实IP地址
     */
    private String getClientIP(HttpServletRequest request) {
        String[] headers = {
                "X-Forwarded-For",
                "X-Real-IP",
                "Proxy-Client-IP",
                "WL-Proxy-Client-IP",
                "HTTP_CLIENT_IP",
                "HTTP_X_FORWARDED_FOR"
        };

        for (String header : headers) {
            String ip = request.getHeader(header);
            if (isValidIP(ip)) {
                // 对于通过多个代理的情况，第一个IP为客户端真实IP
                if (ip.contains(",")) {
                    ip = ip.split(",")[0].trim();
                }
                return ip;
            }
        }

        return request.getRemoteAddr();
    }

    /**
     * 验证IP地址是否有效
     */
    private boolean isValidIP(String ip) {
        return ip != null && ip.length() > 0 && !"unknown".equalsIgnoreCase(ip)
                && !"0:0:0:0:0:0:0:1".equals(ip);
    }


}