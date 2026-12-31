package com.zeeyeh.quyvera;

import com.zeeyeh.quyvera.plugin.logging.BufferedPluginLogSink;
import com.zeeyeh.quyvera.plugin.runtime.PluginRuntime;
import com.zeeyeh.quyvera.plugin.sdk.logging.PluginLogSink;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.nio.file.Path;
import java.util.Arrays;

/**
 * 启动器
 * @author Qinloren
 */
@EnableScheduling
@SpringBootApplication
@MapperScan(basePackages = "com.zeeyeh.quyvera.mapper")
public class Application {

    private static final String PLUGIN_DIRECTORY_PROPERTY = "quyvera.plugin.directory";
    private static final String KEYSTORE_PASSWORD_ENV = "APP_PLUGIN_KEYSTORE_PASSWORD";
    private static final String PLUGIN_API_VERSION = "1.0.0";

    @SuppressWarnings("resource")
    public static void main(String[] args) {
        Path pluginsDirectory = Path.of(System.getProperty(PLUGIN_DIRECTORY_PROPERTY, "plugins"));
        BufferedPluginLogSink logSink = new BufferedPluginLogSink();
        PluginRuntime pluginRuntime = createPluginRuntime(pluginsDirectory, logSink);
        try {
            pluginRuntime.initialize();
            pluginRuntime.loadAll();
            pluginRuntime.startEnabled();
            SpringApplication springApplication = new SpringApplication(Application.class);
            springApplication.addInitializers(context -> {
                context.getBeanFactory().registerSingleton("pluginRuntime", pluginRuntime);
                context.getBeanFactory().registerSingleton("bufferedPluginLogSink", logSink);
            });
            Runtime.getRuntime().addShutdownHook(new Thread(pluginRuntime::shutdown, "quyvera-plugin-shutdown"));
            springApplication.run(args);
        } catch (RuntimeException | Error e) {
            try {
                pluginRuntime.shutdown();
            } catch (RuntimeException | Error cleanupFailure) {
                e.addSuppressed(cleanupFailure);
            }
            throw e;
        }
    }

    /**
     * 创建插件运行时。
     * @param pluginsDirectory 插件存储目录
     * @return 插件运行时
     */
    private static PluginRuntime createPluginRuntime(Path pluginsDirectory, PluginLogSink logSink) {
        String password = System.getenv(KEYSTORE_PASSWORD_ENV);
        if (password == null || password.isBlank()) {
            throw new IllegalStateException("缺少插件密钥库密码环境变量: " + KEYSTORE_PASSWORD_ENV);
        }
        char[] keystorePassword = password.toCharArray();
        try {
            return new PluginRuntime(pluginsDirectory, Application.class, PLUGIN_API_VERSION, keystorePassword, logSink);
        } finally {
            Arrays.fill(keystorePassword, '\0');
        }
    }
}
