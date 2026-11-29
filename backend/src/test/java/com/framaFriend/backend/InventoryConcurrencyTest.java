package com.framaFriend.backend;


import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import com.framaFriend.backend.service.InventoryService;
@SpringBootTest
public class InventoryConcurrencyTest {

    @Autowired 
    private InventoryService inventoryService;

    void stockStaysConsistentUnderParallelRequests()throws Exception{
        Long productId=1L;
        int threads=20;

        int before=inventoryService.getByProductId(productId).quantityKg();

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch startSignal=new CountDownLatch(1);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger conflicts = new AtomicInteger();
        List<Future<?>> futures = new ArrayList<>();


        for (int i = 0; i < threads; i++) {
            futures.add(pool.submit(() -> {
                startSignal.await(); // all threads start at the same moment
                try {
                    inventoryService.reduceStock(productId, 1);
                    success.incrementAndGet();
                } catch (ObjectOptimisticLockingFailureException e) {
                    conflicts.incrementAndGet();
                }
                return null;
            }));
        }

        startSignal.countDown();
        for (Future<?> f : futures) {
            f.get();
        }
        pool.shutdown();


        int after = inventoryService.getByProductId(productId).quantityKg();
        System.out.println("success=" + success + ", conflicts=" + conflicts
                + ", before=" + before + ", after=" + after);

        // Stock must drop exactly by the number of successful requests
        assertEquals(before - success.get(), after);

    }

    
}
