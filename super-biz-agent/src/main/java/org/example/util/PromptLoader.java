package org.example.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Prompt 加载器 — 从 classpath 加载外部 .md 文件，支持 {变量} 替换和热更新。
 *
 * 热更新:
 *   - IDE/exploded 模式: 改 .md 文件后下次请求自动生效（重新读文件）
 *   - JAR 部署: 调 POST /rag-test/reload-prompts 手动清除缓存
 *
 * 使用:
 *   promptLoader.load("chat/post_sales.md", Map.of("productName", "..."))
 */
@Component
public class PromptLoader {

    private static final Logger logger = LoggerFactory.getLogger(PromptLoader.class);
    private static final String BASE_PATH = "prompts/";

    /** 缓存: path → (content, lastModified) */
    private final Map<String, CachedPrompt> cache = new ConcurrentHashMap<>();

    /**
     * 加载 prompt 模板并替换变量
     */
    public String load(String path, Map<String, String> vars) {
        String template = getTemplate(path);
        if (template.isEmpty()) return "";

        for (Map.Entry<String, String> e : vars.entrySet()) {
            String placeholder = "{" + e.getKey() + "}";
            String value = e.getValue() != null ? e.getValue() : "";
            template = template.replace(placeholder, value);
        }
        return template;
    }

    public String load(String path) {
        return load(path, Map.of());
    }

    /** 清除所有缓存（热重载入口） */
    public void clearCache() {
        int size = cache.size();
        cache.clear();
        logger.info("Prompt 缓存已清除: {} 个文件", size);
    }

    private String getTemplate(String path) {
        try {
            ClassPathResource resource = new ClassPathResource(BASE_PATH + path);
            long fileModified = resource.lastModified();

            CachedPrompt cached = cache.get(path);
            if (cached != null && cached.lastModified >= fileModified && fileModified > 0) {
                return cached.content;
            }

            String content = resource.getContentAsString(StandardCharsets.UTF_8);
            cache.put(path, new CachedPrompt(content, fileModified));
            return content;
        } catch (Exception e) {
            logger.error("加载 prompt 失败: {}", path, e);
            return "";
        }
    }

    private static class CachedPrompt {
        final String content;
        final long lastModified;
        CachedPrompt(String c, long t) { content = c; lastModified = t; }
    }
}
