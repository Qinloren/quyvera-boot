package com.zeeyeh.quyvera.handler;

import com.zeeyeh.quyvera.service.PluginService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * @author Qinloren
 * @date 2026/12/30 21:19
 */
@Slf4j
@Component
public class PluginSynchronizeRunnerHandler implements ApplicationRunner {

    private final PluginService pluginService;

    public PluginSynchronizeRunnerHandler(PluginService pluginService) {
        this.pluginService = pluginService;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.info("开始同步插件运行状态");
        pluginService.synchronize();
        log.info("插件运行状态同步完成");
    }
}
