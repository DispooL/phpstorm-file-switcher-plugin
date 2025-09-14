package com.fileSwitcher;

import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.openapi.project.Project;
import com.intellij.util.xmlb.XmlSerializerUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Service(Service.Level.PROJECT)
@State(
    name = "FileSwitcherSettings",
    storages = {@Storage("fileSwitcherSettings.xml")}
)
public final class FileSwitcherSettings implements PersistentStateComponent<FileSwitcherSettings> {
    
    public int switchInterval = 5;
    public String timeUnit = "MINUTES"; // SECONDS or MINUTES
    public boolean autoStartOnProjectOpen = false;
    
    public static FileSwitcherSettings getInstance(Project project) {
        return project.getService(FileSwitcherSettings.class);
    }
    
    @Nullable
    @Override
    public FileSwitcherSettings getState() {
        return this;
    }
    
    @Override
    public void loadState(@NotNull FileSwitcherSettings state) {
        XmlSerializerUtil.copyBean(state, this);
    }
    
    public int getSwitchInterval() {
        return switchInterval;
    }
    
    public void setSwitchInterval(int interval) {
        this.switchInterval = interval;
    }
    
    public String getTimeUnit() {
        return timeUnit;
    }
    
    public void setTimeUnit(String unit) {
        this.timeUnit = unit;
    }
    
    public boolean isAutoStartOnProjectOpen() {
        return autoStartOnProjectOpen;
    }
    
    public void setAutoStartOnProjectOpen(boolean autoStart) {
        this.autoStartOnProjectOpen = autoStart;
    }
    
    public long getIntervalInMillis() {
        if ("SECONDS".equals(timeUnit)) {
            return switchInterval * 1000L;
        } else {
            return switchInterval * 60 * 1000L;
        }
    }
}