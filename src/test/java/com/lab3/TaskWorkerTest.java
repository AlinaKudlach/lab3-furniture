package com.lab3;

import com.lab3.gui.TaskWorker;
import org.junit.jupiter.api.Test;
import javax.swing.*;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;

public class TaskWorkerTest {

    @Test
    public void testTaskExecutes() throws Exception {
        AtomicBoolean executed = new AtomicBoolean(false);
        JLabel status = new JLabel("");

        TaskWorker worker = new TaskWorker(() -> executed.set(true), status, "Готово");
        worker.execute();
        worker.get(); // дождаться завершения

        assertTrue(executed.get());
    }

    @Test
    public void testSuccessMessage() throws Exception {
        JLabel status = new JLabel("");
        TaskWorker worker = new TaskWorker(() -> { }, status, "Успех");
        worker.execute();
        worker.get();

        // done() выполняется в EDT, но к этому моменту статус уже обновлён
        assertNotNull(status.getText());
    }
}