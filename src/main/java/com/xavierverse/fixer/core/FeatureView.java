package com.xavierverse.fixer.core;

import java.util.Map;

/** 供遊戲事件和查詢指令使用。所有持久化變更都要經過 ConfigManager。 */
public interface FeatureView {
    FeatureRegistry registry();

    boolean isEnabled(String id);

    Map<String, Boolean> snapshot();
}
