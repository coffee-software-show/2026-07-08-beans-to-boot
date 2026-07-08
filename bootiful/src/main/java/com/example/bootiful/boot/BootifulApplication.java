package com.example.bootiful.boot;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Collection;

// dependency injection
// portable service abstractions
// aspect-oriented programming
// autoconfiguration


@SpringBootApplication
public class BootifulApplication {

    public static void main(String[] args) {
        SpringApplication.run(BootifulApplication.class, args);
    }

    @Bean
    ApplicationRunner runner(DogRepository repository) {
        return _ -> repository.findByName("Penny").forEach(IO::println);
    }
}

interface DogRepository extends ListCrudRepository<Dog, Integer> {
    Collection<Dog> findByName(String name);
}

record Dog(int id, String name) {
}

@Controller
@ResponseBody
class DogsController {

    private final DogRepository repository;

    DogsController(DogRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/dogs")
    Collection<Dog> dogs() {
        return repository.findAll();
    }
}