//package com.priyanathbhukta.parallelfilehub;
//
//import org.springframework.boot.SpringApplication;
//import org.springframework.boot.autoconfigure.SpringBootApplication;
//
//@SpringBootApplication
//public class FileProcessorApplication{
//
//    public static void main(String[] args) {
//        SpringApplication.run(FileProcessorApplication.class, args);
//        System.out.println("Concurrent File Processor Application Started!");
//        System.out.println("Access UI at: http://localhost:3000");
//        System.out.println("Access API at: http://localhost:8080");
//        System.out.println("Access H2 Console at: http://localhost:8080/h2-console");
//    }
//}

package com.priyanathbhukta.parallelfilehub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class FileProcessorApplication {
    public static void main(String[] args) {
        SpringApplication.run(FileProcessorApplication.class, args);
    }
}

