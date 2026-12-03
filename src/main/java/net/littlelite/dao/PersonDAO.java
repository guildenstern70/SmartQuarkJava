/*
 * The SmartQuark Project Java Edition
 * Copyright (c) Alessio Saltarin, 2026
 * This software is licensed under ISC License
 * See LICENSE
 */

package net.littlelite.dao;

import jakarta.data.repository.CrudRepository;
import jakarta.data.repository.Find;
import jakarta.data.repository.Query;
import jakarta.data.repository.Repository;
import net.littlelite.model.Person;

import java.util.List;
import java.util.Optional;

@Repository
public interface PersonDAO extends CrudRepository<Person, Long>
{
    @Query("select count(p) from Person p")
    long countPersons();

    @Query("select distinct p from Person p left join fetch p.phoneNumbers")
    List<Person> findAllWithPhones();

    @Query("select p from Person p left join fetch p.phoneNumbers where p.id = :id")
    Optional<Person> findByIdWithPhones(Long id);

    @Find
    List<Person> findByName(String name);

    @Find
    List<Person> findByNameAndSurname(String name, String surname);

    @Find
    List<Person> findBySurname(String surname);

    @Query("select p from Person p where p.age > :age")
    List<Person> findByAgeGreaterThan(int age);
}
