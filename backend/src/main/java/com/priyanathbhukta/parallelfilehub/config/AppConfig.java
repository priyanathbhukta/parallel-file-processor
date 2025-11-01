package com.priyanathbhukta.parallelfilehub.config;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Application configuration class for the Concurrent File Processor.
 * Configures thread pool, CORS settings, and application-wide beans.
 */
@Configuration
public class AppConfig {

    @Value("${app.thread-pool-size:4}")
    private int threadPoolSize;

    @Value("${app.shutdown-timeout:60}")
    private int shutdownTimeout;

    /**
     * Creates a fixed thread pool ExecutorService bean for concurrent file processing.
     * The pool size is configurable via application.properties.
     *
     * @return ExecutorService with fixed thread pool
     */
    @Bean(destroyMethod = "shutdown")
    public ExecutorService executorService() {
        ExecutorService executor = Executors.newFixedThreadPool(threadPoolSize);

        // Register shutdown hook for graceful shutdown
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down executor service...");
            executor.shutdown();
            try {
                if (!executor.awaitTermination(shutdownTimeout, TimeUnit.SECONDS)) {
                    System.err.println("Executor did not terminate in time. Forcing shutdown...");
                    executor.shutdownNow();

                    if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                        System.err.println("Executor did not terminate after forced shutdown");
                    }
                }
                System.out.println("Executor service shut down successfully");
            } catch (InterruptedException e) {
                System.err.println("Shutdown interrupted. Forcing shutdown...");
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }));

        System.out.println("ExecutorService initialized with thread pool size: " + threadPoolSize);
        return executor;
    }

    /**
     * Configures CORS (Cross-Origin Resource Sharing) for the application.
     * Allows React frontend running on localhost:3000 to access the backend API.
     *
     * @return WebMvcConfigurer with CORS mappings
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOrigins(
                                "http://localhost:3000",
                                "http://localhost:3001",
                                "http://127.0.0.1:3000"
                        )
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true)
                        .maxAge(3600);

                System.out.println("CORS configured for React frontend");
            }
        };
    }

    /**
     * Returns the configured thread pool size.
     * Useful for logging and monitoring purposes.
     *
     * @return thread pool size
     */
    public int getThreadPoolSize() {
        return threadPoolSize;
    }

    /**
     * Returns the configured shutdown timeout in seconds.
     *
     * @return shutdown timeout in seconds
     */
    public int getShutdownTimeout() {
        return shutdownTimeout;
    }
}