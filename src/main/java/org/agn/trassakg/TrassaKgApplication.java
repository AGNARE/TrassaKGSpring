package org.agn.trassakg;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class TrassaKgApplication {

    public static void main(String[] args) {
        SpringApplication.run(TrassaKgApplication.class, args);
    }

}
