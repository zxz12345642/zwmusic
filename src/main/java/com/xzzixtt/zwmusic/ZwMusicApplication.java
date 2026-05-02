package com.xzzixtt.zwmusic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ZwMusicApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZwMusicApplication.class, args);
    }

}
