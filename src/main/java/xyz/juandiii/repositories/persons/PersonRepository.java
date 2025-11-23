package xyz.juandiii.repositories.persons;

import org.springframework.data.jpa.repository.JpaRepository;
import xyz.juandiii.entity.Person;

public interface PersonRepository extends JpaRepository<Person, Long> {
}
