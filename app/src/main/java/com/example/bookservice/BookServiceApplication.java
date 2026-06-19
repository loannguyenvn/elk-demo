package com.example.bookservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// @SpringBootApplication is shorthand for:
//   @Configuration + @EnableAutoConfiguration + @ComponentScan
// Spring auto-detects all @Service, @RestController, @Component beans in this package.
@SpringBootApplication
public class BookServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookServiceApplication.class, args);
    }
}
