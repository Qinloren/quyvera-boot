package com.zeeyeh.quyvera.plugin.runtime.logging;

import com.zeeyeh.quyvera.plugin.sdk.logging.PluginLogger;

/**
 * 使用JDK System.Logger的插件日志实现.
 * @author Qinloren
 * @date 2026/12/30 13:13
 */
public final class DefaultPluginLogger implements PluginLogger {
    private final System.Logger logger;
    public DefaultPluginLogger(String id) {
        logger = System.getLogger("quyvera.plugin." + id);
    }

    @Override
    public void debug(String m) {
        logger.log(System.Logger.Level.DEBUG, m);
    }

    @Override
    public void info(String m) {
        logger.log(System.Logger.Level.INFO, m);
    }

    @Override
    public void warn(String m) {
        logger.log(System.Logger.Level.WARNING, m);
    }

    @Override
    public void error(String m) {
        logger.log(System.Logger.Level.ERROR, m);
    }

    @Override
    public void error(String m, Throwable t) {
        logger.log(System.Logger.Level.ERROR, m, t);
    }
}
