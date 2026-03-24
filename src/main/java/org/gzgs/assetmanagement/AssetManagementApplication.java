package org.gzgs.assetmanagement;

import org.gzgs.assetmanagement.util.ApiDocPrinterUtil;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableAsync
public class AssetManagementApplication implements CommandLineRunner {

    private final ApiDocPrinterUtil apiDocPrinterUtil;

    /**
     * 构造函数，通过Spring注入InstructionalPrintUtil实例
     *
     * @param apiDocPrinterUtil 用于打印提示语句的工具类实例
     */
    public AssetManagementApplication(ApiDocPrinterUtil apiDocPrinterUtil) {
        this.apiDocPrinterUtil = apiDocPrinterUtil;
    }

    public static void main(String[] args) {
        SpringApplication.run(AssetManagementApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        apiDocPrinterUtil.printApiDocUrl();
    }
}