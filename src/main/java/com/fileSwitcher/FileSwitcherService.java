package com.fileSwitcher;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.fileEditor.ex.FileEditorManagerEx;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;

import javax.swing.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

@Service(Service.Level.PROJECT)
public final class FileSwitcherService {
    
    private final Project project;
    private ScheduledExecutorService executorService;
    private ScheduledFuture<?> scheduledTask;
    private boolean isRunning = false;
    private int currentTabIndex = 0;
    
    public FileSwitcherService(Project project) {
        this.project = project;
        this.executorService = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "FileSwitcher-" + project.getName());
            thread.setDaemon(true);
            return thread;
        });
    }
    
    public static FileSwitcherService getInstance(Project project) {
        return project.getService(FileSwitcherService.class);
    }
    
    public void start() {
        if (!isRunning) {
            isRunning = true;
            currentTabIndex = getCurrentTabIndex();
            scheduleSwitch();
        }
    }
    
    public void stop() {
        if (isRunning) {
            isRunning = false;
            if (scheduledTask != null) {
                scheduledTask.cancel(false);
                scheduledTask = null;
            }
            currentTabIndex = 0;
        }
    }
    
    public boolean isRunning() {
        return isRunning;
    }
    
    public void updateInterval() {
        if (isRunning) {
            // Cancel current task and reschedule with new interval
            if (scheduledTask != null) {
                scheduledTask.cancel(false);
            }
            scheduleSwitch();
        }
    }
    
    private int getCurrentTabIndex() {
        FileEditorManager fileEditorManager = FileEditorManager.getInstance(project);
        VirtualFile[] openFiles = fileEditorManager.getOpenFiles();
        VirtualFile[] selectedFiles = fileEditorManager.getSelectedFiles();
        
        if (selectedFiles.length > 0 && openFiles.length > 0) {
            VirtualFile currentFile = selectedFiles[0];
            for (int i = 0; i < openFiles.length; i++) {
                if (openFiles[i].equals(currentFile)) {
                    return i;
                }
            }
        }
        return 0;
    }
    
    private void scheduleSwitch() {
        if (!isRunning) {
            return;
        }
        
        FileSwitcherSettings settings = FileSwitcherSettings.getInstance(project);
        long intervalMillis = settings.getIntervalInMillis();
        
        scheduledTask = executorService.schedule(() -> {
            if (isRunning) {
                switchToNextTab();
                scheduleSwitch();
            }
        }, intervalMillis, TimeUnit.MILLISECONDS);
    }
    
    private void switchToNextTab() {
        if (project.isDisposed()) {
            stop();
            return;
        }
        
        ApplicationManager.getApplication().invokeLater(() -> {
            FileEditorManager fileEditorManager = FileEditorManager.getInstance(project);
            VirtualFile[] openFiles = fileEditorManager.getOpenFiles();
            
            if (openFiles.length == 0) {
                return;
            }
            
            // Move to next tab index
            currentTabIndex = (currentTabIndex + 1) % openFiles.length;
            VirtualFile nextFile = openFiles[currentTabIndex];
            
            // Switch to the next tab within a write action
            ApplicationManager.getApplication().runWriteAction(() -> {
                fileEditorManager.openFile(nextFile, true);
                
                // If it's a FileEditorManagerEx, we can also explicitly select the tab
                if (fileEditorManager instanceof FileEditorManagerEx) {
                    FileEditorManagerEx fileEditorManagerEx = (FileEditorManagerEx) fileEditorManager;
                    fileEditorManagerEx.setSelectedEditor(nextFile, "");
                }
            });
        });
    }
    
    public void dispose() {
        stop();
        if (executorService != null) {
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                }
            } catch (InterruptedException e) {
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
}