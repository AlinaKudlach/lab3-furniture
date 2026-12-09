package com.lab3.gui;

import javax.swing.*;

public class TaskWorker extends SwingWorker<Void, Void> {

    private final Runnable task;
    private final JLabel statusLabel;
    private final String successMessage;

    public TaskWorker(Runnable task, JLabel statusLabel, String successMessage) {
        this.task = task;
        this.statusLabel = statusLabel;
        this.successMessage = successMessage;
    }

    @Override
    protected Void doInBackground() {
        try {
            task.run();
        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> statusLabel.setText("Ошибка: " + e.getMessage()));
        }
        return null;
    }

    @Override
    protected void done() {
        statusLabel.setText(successMessage);
    }
}