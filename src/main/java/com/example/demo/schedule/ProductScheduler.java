package com.example.demo.schedule;

import com.example.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ProductScheduler {

    @Autowired
    private ProductRepository productRepo;

    @Scheduled(fixedRate = 30000)
    public void logProductCount() {
        long count = productRepo.count();
        System.out.println("🕒 [" + java.time.LocalTime.now() + "] Hiện có " + count + " sản phẩm trong hệ thống.");
    }
}

