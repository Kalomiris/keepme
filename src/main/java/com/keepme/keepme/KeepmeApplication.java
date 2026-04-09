package com.keepme.keepme;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class KeepmeApplication {

	public static void main(String[] args) {
		SpringApplication.run(KeepmeApplication.class, args);
	}

    public String hello() {
        return "Hello, World!";
    }

}
