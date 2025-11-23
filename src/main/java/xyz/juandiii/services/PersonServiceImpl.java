package xyz.juandiii.services;

import org.springframework.stereotype.Service;
import xyz.juandiii.entity.Person;
import xyz.juandiii.exceptions.http.NotFoundException;
import xyz.juandiii.repositories.persons.PersonRepository;

@Service
public class PersonServiceImpl implements PersonService {

    private final PersonRepository personRepository;

    public PersonServiceImpl(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    @Override
    public Person getById(Long id) {
        return personRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Person " + id + " not found"));
    }
}
