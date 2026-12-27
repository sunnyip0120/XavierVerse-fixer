package com.xavierverse.fixer.core;

import com.xavierverse.fixer.XavierVerseFixer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class XVFLog {
    private static final Logger LOGGER = LoggerFactory.getLogger(XavierVerseFixer.MOD_ID);
    private static final String PREFIX = "[XVF] ";

    private XVFLog() {
    }

    public static void info(String message, Object... args) {
        LOGGER.info(PREFIX + message, args);
    }

    public static void warn(String message, Object... args) {
        LOGGER.warn(PREFIX + message, args);
    }

    public static void error(String message, Object... args) {
        LOGGER.error(PREFIX + message, args);
    }
}
