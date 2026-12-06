package com.example.ai_interview.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

import java.util.LinkedHashMap;
import java.util.Map;

/** 包装 HttpServletRequest，对查询参数、表单参数和普通请求头进行 XSS 清理 */
public class XssHttpServletRequestWrapper extends HttpServletRequestWrapper {

    public XssHttpServletRequestWrapper(HttpServletRequest request) {
        super(request);
    }

    @Override
    public String getParameter(String name) {
        return XssSanitizer.sanitize(super.getParameter(name));
    }

    @Override
    public String[] getParameterValues(String name) {
        String[] values = super.getParameterValues(name);
        if (values == null) {
            return null;
        }
        String[] sanitized = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            sanitized[i] = XssSanitizer.sanitize(values[i]);
        }
        return sanitized;
    }

    @Override
    public Map<String, String[]> getParameterMap() {
        Map<String, String[]> original = super.getParameterMap();
        Map<String, String[]> sanitized = new LinkedHashMap<>();
        for (Map.Entry<String, String[]> entry : original.entrySet()) {
            String[] values = entry.getValue();
            if (values == null) {
                sanitized.put(entry.getKey(), null);
            } else {
                String[] clean = new String[values.length];
                for (int i = 0; i < values.length; i++) {
                    clean[i] = XssSanitizer.sanitize(values[i]);
                }
                sanitized.put(entry.getKey(), clean);
            }
        }
        return sanitized;
    }

    @Override
    public String getHeader(String name) {
        if ("Authorization".equalsIgnoreCase(name) || "Content-Type".equalsIgnoreCase(name)) {
            return super.getHeader(name);
        }
        return XssSanitizer.sanitize(super.getHeader(name));
    }
}
