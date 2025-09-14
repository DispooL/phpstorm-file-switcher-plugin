package com.fileSwitcher;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.StartupActivity;
import org.jetbrains.annotations.NotNull;

public class FileSwitcherStartupActivity implements StartupActivity {
    
    @Override
    public void runActivity(@NotNull Project project) {
        FileSwitcherSettings settings = FileSwitcherSettings.getInstance(project);
        if (settings.isAutoStartOnProjectOpen()) {
            FileSwitcherService service = FileSwitcherService.getInstance(project);
            service.start();
        }
    }
}