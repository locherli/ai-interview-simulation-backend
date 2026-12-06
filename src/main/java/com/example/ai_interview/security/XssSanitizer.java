package com.example.ai_interview.security;

import java.util.regex.Pattern;

/**
 * XSS 防护清理工具。
 * 清除 script/iframe/object/embed/style/svg 等危险标签、内联事件处理器（on*=）
 * 以及 javascript:/vbscript:/data:text/html 等危险协议，同时保留普通编程文本内容。
 */
public final class XssSanitizer {

    private static final Pattern NULL_BYTES = Pattern.compile("\0");

    // 成对危险标签及其内容
    private static final Pattern SCRIPT_TAG = Pattern.compile(
            "<\\s*script[^>]*>.*?<\\s*/\\s*script\\s*>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern IFRAME_TAG = Pattern.compile(
            "<\\s*iframe[^>]*>.*?<\\s*/\\s*iframe\\s*>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern OBJECT_TAG = Pattern.compile(
            "<\\s*object[^>]*>.*?<\\s*/\\s*object\\s*>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern STYLE_TAG = Pattern.compile(
            "<\\s*style[^>]*>.*?<\\s*/\\s*style\\s*>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern SVG_TAG = Pattern.compile(
            "<\\s*svg[^>]*>.*?<\\s*/\\s*svg\\s*>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    // 单独/未闭合危险标签（含 img/embed/link/meta/base/form/input/body/video/audio 等）
    private static final Pattern DANGEROUS_SINGLE_TAG = Pattern.compile(
            "<\\s*/?\\s*(script|iframe|object|embed|applet|style|link|meta|base|svg|math|form|input|button|textarea|select|img|video|audio|source|body|html|head|frame|frameset|marquee|details|a)\\b[^>]*>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    // 任意带 on* 事件属性的 HTML 标签
    private static final Pattern EVENT_HANDLER_TAG = Pattern.compile(
            "<[^>]+\\bon[a-z]+\\s*=[^>]*>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    // 残留的内联事件处理器
    private static final Pattern INLINE_EVENT = Pattern.compile(
            "\\bon[a-z]+\\s*=\\s*(['\"]?[^'\"\\s>]+['\"]?)",
            Pattern.CASE_INSENSITIVE);

    // 危险协议（javascript:, vbscript:, data:text/html）
    private static final Pattern DANGEROUS_PROTOCOL = Pattern.compile(
            "(javascript|vbscript|livescript)\\s*:",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern DATA_HTML_PROTOCOL = Pattern.compile(
            "data\\s*:\\s*text/html",
            Pattern.CASE_INSENSITIVE);

    // CSS expression()
    private static final Pattern CSS_EXPRESSION = Pattern.compile(
            "expression\\s*\\([^)]*\\)",
            Pattern.CASE_INSENSITIVE);

    private XssSanitizer() {
    }

    /** 清理潜在的 XSS 攻击载荷，null 原样返回 */
    public static String sanitize(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        String value = NULL_BYTES.matcher(input).replaceAll("");
        // 循环清理防止嵌套绕过（如 <scr<script></script>ipt>）
        String previous;
        int rounds = 0;
        do {
            previous = value;
            // 先循环移除成对危险标签（含标签体），避免单标签规则提前拆散嵌套 script
            String pairedPrev;
            int pairedRounds = 0;
            do {
                pairedPrev = value;
                value = SCRIPT_TAG.matcher(value).replaceAll("");
                value = IFRAME_TAG.matcher(value).replaceAll("");
                value = OBJECT_TAG.matcher(value).replaceAll("");
                value = STYLE_TAG.matcher(value).replaceAll("");
                value = SVG_TAG.matcher(value).replaceAll("");
                pairedRounds++;
            } while (!value.equals(pairedPrev) && pairedRounds < 5);

            value = EVENT_HANDLER_TAG.matcher(value).replaceAll("");
            value = DANGEROUS_SINGLE_TAG.matcher(value).replaceAll("");
            value = INLINE_EVENT.matcher(value).replaceAll("");
            value = DANGEROUS_PROTOCOL.matcher(value).replaceAll("");
            value = DATA_HTML_PROTOCOL.matcher(value).replaceAll("");
            value = CSS_EXPRESSION.matcher(value).replaceAll("");
            rounds++;
        } while (!value.equals(previous) && rounds < 5);

        return value;
    }
}
