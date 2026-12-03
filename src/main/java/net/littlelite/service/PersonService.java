/*
 * The SmartQuark Project Java Edition
 * Copyright (c) Alessio Saltarin, 2026
 * This software is licensed under ISC License
 * See LICENSE
 */

package net.littlelite.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import net.littlelite.dao.PersonDAO;
import net.littlelite.dao.PhoneDAO;
import net.littlelite.dto.PersonDTO;
import net.littlelite.mapper.SimpleMapper;
import net.littlelite.model.Person;
import net.littlelite.model.Phone;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@ApplicationScoped
public class PersonService
{
    private final SimpleMapper simpleMapper;
    private final PersonDAO personDAO;
    private final PhoneDAO phoneDAO;

    @Inject
    public PersonService(SimpleMapper simpleMapper,
                         PersonDAO personDAO,
                         PhoneDAO phoneDAO)
    {
        this.simpleMapper = simpleMapper;
        this.personDAO = personDAO;
        this.phoneDAO = phoneDAO;
    }

    public List<PersonDTO> findAll()
    {
        return personDAO.findAllWithPhones()
                .stream()
                .map(simpleMapper::personToPersonDTO)
                .toList();
    }

    public PersonDTO findById(long id)
    {
        Person person = getRequiredPerson(id);
        return simpleMapper.personToPersonDTO(person);
    }

    public PersonDTO findById(PersonDTO personDTO)
    {
        Long id = getRequiredId(personDTO);
        Person person = getRequiredPerson(id);
        return simpleMapper.personToPersonDTO(person);
    }

    @Transactional
    public PersonDTO create(PersonDTO personDTO)
    {
        Person person = simpleMapper.personDTOToPerson(personDTO);
        Set<Phone> phones = person.getPhoneNumbers();
        person.setPhoneNumbers(null);
        Person saved = personDAO.insert(person);
        if (phones != null && !phones.isEmpty())
        {
            Set<Phone> savedPhones = new HashSet<>();
            for (Phone phone : phones)
            {
                phone.setPerson(saved);
                savedPhones.add(phoneDAO.insert(phone));
            }
            saved.setPhoneNumbers(savedPhones);
        }
        return simpleMapper.personToPersonDTO(saved);
    }

    @Transactional
    public PersonDTO update(PersonDTO personDTO)
    {
        Long id = getRequiredId(personDTO);
        Person existing = getRequiredPerson(id);
        Person updated = simpleMapper.personDTOToPerson(personDTO);

        existing.setName(updated.getName());
        existing.setSurname(updated.getSurname());
        existing.setAge(updated.getAge());

        if (existing.getPhoneNumbers() != null)
        {
            existing.getPhoneNumbers().forEach(phoneDAO::delete);
        }

        Set<Phone> newPhones = updated.getPhoneNumbers();
        existing.setPhoneNumbers(null);
        Person saved = personDAO.update(existing);

        if (newPhones != null && !newPhones.isEmpty())
        {
            Set<Phone> savedPhones = new HashSet<>();
            for (Phone phone : newPhones)
            {
                phone.setId(null);
                phone.setPerson(saved);
                savedPhones.add(phoneDAO.insert(phone));
            }
            saved.setPhoneNumbers(savedPhones);
        }

        return simpleMapper.personToPersonDTO(saved);
    }

    @Transactional
    public PersonDTO delete(PersonDTO personDTO)
    {
        Long id = getRequiredId(personDTO);
        Person existing = getRequiredPerson(id);
        PersonDTO deleted = simpleMapper.personToPersonDTO(existing);
        deletePersonWithPhones(existing);
        return deleted;
    }

    @Transactional
    public PersonDTO delete(long id)
    {
        Person existing = getRequiredPerson(id);
        PersonDTO deleted = simpleMapper.personToPersonDTO(existing);
        deletePersonWithPhones(existing);
        return deleted;
    }

    private void deletePersonWithPhones(Person existing)
    {
        if (existing.getPhoneNumbers() != null && !existing.getPhoneNumbers().isEmpty())
        {
            existing.getPhoneNumbers().forEach(phoneDAO::delete);
        }
        personDAO.delete(existing);
    }

    private Long getRequiredId(PersonDTO personDTO)
    {
        if (personDTO == null || personDTO.getId() == null)
        {
            throw new IllegalArgumentException("PersonDTO id is required");
        }

        return personDTO.getId();
    }

    private Person getRequiredPerson(Long id)
    {
        return personDAO.findByIdWithPhones(id)
                .orElseThrow(() -> new NotFoundException("Person not found: " + id));
    }
}
