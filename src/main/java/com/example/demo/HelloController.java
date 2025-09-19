package com.example.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping(value = "/hello", version = "1.0.0")
    public String sayHello() {
        return "hello SpringBoot 1.0.0";
    }

    @GetMapping(value = "/hello", version = "2.0.0")
    public String sayHelloV2() {
        return "hello SpringBoot 2.0.0";
    }
}
