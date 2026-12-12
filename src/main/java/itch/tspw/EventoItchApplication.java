package itch.tspw;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {
    "itch.tspw.config",
    "itch.tspw.controller",
    "itch.tspw.service",
    "itch.tspw.repository",
    "itch.tspw.model"
})
@EnableJpaRepositories(basePackages = "itch.tspw.repository")
@EntityScan(basePackages = "itch.tspw.model")
public class EventoItchApplication {

    public static void main(String[] args) {
        SpringApplication.run(EventoItchApplication.class, args);
    }

}