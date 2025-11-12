package org.gzgs.assetmanagement.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 用于打印提示语句的工具类
 */
@Slf4j
@Component
public class InstructionalPrintUtil {

    @Value("${server.port}")
    private String serverPort;

    // 打印当前已启用的API文档依赖的前端地址
    public void printApiDocUrl() {
        // Knife4j API文档地址
        log.info("已启用 Knife4j API文档，   地址：http://localhost:{}/doc.html", serverPort);
        // Swagger UI API文档地址
        log.info("已启用 Swagger UI API文档，地址：http://localhost:{}/swagger-ui/index.html", serverPort);
    }
}