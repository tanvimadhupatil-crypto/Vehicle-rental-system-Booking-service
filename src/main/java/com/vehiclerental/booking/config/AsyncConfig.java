 
package com.vehiclerental.booking.config;
 
import java.util.concurrent.Executor;
 
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
 
@Configuration

/**
 * enables asynchronous execution in spring(without making the main thread to wait for them to finish)
 */
@EnableAsync
public class AsyncConfig {
 
    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
 
        ThreadPoolTaskExecutor executor =
                new ThreadPoolTaskExecutor();
 
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("Booking-Async-");
 
        executor.initialize();
 
        return executor;
    }
}
 