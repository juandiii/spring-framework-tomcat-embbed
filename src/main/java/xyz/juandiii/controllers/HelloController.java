package xyz.juandiii.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import xyz.juandiii.entity.Person;
import xyz.juandiii.services.PersonService;


@RestController
public class HelloController {

    private final PersonService personService;

    public HelloController(PersonService personService) {
        this.personService = personService;
    }

    @GetMapping(value = "/hello/{id}")
    public Person hello(@PathVariable("id") Long id) {
        return personService.getById(id);
    }
}
