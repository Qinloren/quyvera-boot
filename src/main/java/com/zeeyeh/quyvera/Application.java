package com.zeeyeh.quyvera;

import com.zeeyeh.quyvera.plugin.runtime.PluginRuntime;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.nio.file.Path;

/**
 * 启动器
 * @author Qinloren
 */
@EnableScheduling
@SpringBootApplication
@MapperScan(basePackages = "com.zeeyeh.quyvera.mapper")
public class Application {
    public static void main(String[] args) {
        Path pluginsDirectory = Path.of(
                System.getProperty("quyvera.plugin.directory", "plugins")
        );
        PluginRuntime pluginRuntime = new PluginRuntime(pluginsDirectory, Application.class, "1.0.0");
        try {
            pluginRuntime.initialize();
            pluginRuntime.loadAll();
            pluginRuntime.startEnabled();
            SpringApplication springApplication = new SpringApplication(Application.class);
            springApplication.addInitializers(context -> context.getBeanFactory().registerSingleton("pluginRuntime", pluginRuntime));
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
}
