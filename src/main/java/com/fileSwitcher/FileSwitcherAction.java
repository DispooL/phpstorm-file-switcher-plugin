package com.fileSwitcher;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;

public class FileSwitcherAction extends AnAction {
    
    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        if (project != null) {
            FileSwitcherService service = FileSwitcherService.getInstance(project);
            if (service.isRunning()) {
                service.stop();
            } else {
                service.start();
            }
        }
    }
    
    @Override
    public void update(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        boolean enabled = project != null;
        e.getPresentation().setEnabled(enabled);
        
        if (project != null) {
            FileSwitcherService service = FileSwitcherService.getInstance(project);
            e.getPresentation().setText(service.isRunning() ? "Stop File Switcher" : "Start File Switcher");
        }
    }
}