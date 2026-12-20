package com.example.country;

import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication
public class CountryApplication {
    public static void main(String[] args) throws IOException {
        Files.createDirectories(Path.of("db"));
        SpringApplication.run(CountryApplication.class, args);
    }
}
