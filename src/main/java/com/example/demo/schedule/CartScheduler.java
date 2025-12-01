package com.example.demo.schedule;


import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CartScheduler {
    private String lastMessage = "";

    public void notifyAccess(String message) {
        lastMessage = message;
        System.out.println("📣 [Thông báo ngay] " + message + " - lúc " + new java.util.Date());
    }

    @Scheduled(fixedRate = 60000)
    public void autoNotify() {
        if (!lastMessage.isEmpty()) {
            System.out.println("⏰ [ScheduleTask] " + lastMessage + " (được nhắc lại lúc " + new java.util.Date() + ")");
        }
    }
}
