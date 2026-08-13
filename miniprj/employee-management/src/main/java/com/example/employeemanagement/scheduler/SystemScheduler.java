package com.example.employeemanagement.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Module 8 - Lab 8: Tác vụ lập lịch tự động.
 * @Scheduled(fixedRate = 30000): cứ mỗi 30 giây in dòng "System running"
 * ra console, xác nhận ứng dụng vẫn đang hoạt động.
 */
@Component
public class SystemScheduler {

    private static final Logger log = LoggerFactory.getLogger(SystemScheduler.class);

    @Scheduled(fixedRate = 30000)
    public void reportSystemRunning() {
        log.info("System running");
    }
}