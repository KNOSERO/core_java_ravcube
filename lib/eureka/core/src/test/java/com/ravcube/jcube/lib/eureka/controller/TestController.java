package com.ravcube.jcube.lib.eureka.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test/eureka")
public class TestController {

    @GetMapping("/ping")
    public String ping() {
        return "pong";
    }
}
