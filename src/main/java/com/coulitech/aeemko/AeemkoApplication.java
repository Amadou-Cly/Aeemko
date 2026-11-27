/*package com.coulitech.aeemko;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AeemkoApplication {

	public static void main(String[] args) {
		SpringApplication.run(AeemkoApplication.class, args);
	}

}*/


package com.coulitech.aeemko;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {
    "com.coulitech.aeemko",
    "controller",
    "service",
    "serviceImpl",
    "config",
    "configuration",
    "security",
    "exceptions",
    "mapper"
})
@EntityScan(basePackages = "model")
@EnableJpaRepositories(basePackages = "repository")
public class AeemkoApplication {

    public static void main(String[] args) {
        SpringApplication.run(AeemkoApplication.class, args);
    }
}
