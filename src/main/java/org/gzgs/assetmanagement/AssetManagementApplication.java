package org.gzgs.assetmanagement;

import org.gzgs.assetmanagement.util.InstructionalPrintUtil;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AssetManagementApplication implements CommandLineRunner {

    private final InstructionalPrintUtil instructionalPrintUtil;

    /**
     * 构造函数，通过Spring注入InstructionalPrintUtil实例
     *
     * @param instructionalPrintUtil 用于打印提示语句的工具类实例
     */
    public AssetManagementApplication(InstructionalPrintUtil instructionalPrintUtil) {
        this.instructionalPrintUtil = instructionalPrintUtil;
    }

    public static void main(String[] args) {
        SpringApplication.run(AssetManagementApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        instructionalPrintUtil.printApiDocUrl();
    }
}