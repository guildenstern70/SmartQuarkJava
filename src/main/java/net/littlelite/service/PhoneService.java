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
import net.littlelite.dto.PhoneDTO;
import net.littlelite.mapper.SimpleMapper;
import net.littlelite.model.Person;
import net.littlelite.model.Phone;

import java.util.List;

@ApplicationScoped
public class PhoneService
{
    private final SimpleMapper simpleMapper;
    private final PhoneDAO phoneDAO;
    private final PersonDAO personDAO;

    @Inject
    public PhoneService(SimpleMapper simpleMapper,
                        PhoneDAO phoneDAO,
                        PersonDAO personDAO)
    {
        this.simpleMapper = simpleMapper;
        this.phoneDAO = phoneDAO;
        this.personDAO = personDAO;
    }

    public List<PhoneDTO> findAll()
    {
        return phoneDAO.findAll()
                .map(simpleMapper::phoneToPhoneDTO)
                .toList();
    }

    public PhoneDTO findById(PhoneDTO phoneDTO)
    {
        Long id = getRequiredId(phoneDTO);
        Phone phone = getRequiredPhone(id);
        return simpleMapper.phoneToPhoneDTO(phone);
    }

    public PhoneDTO findById(long id)
    {
        Phone phone = getRequiredPhone(id);
        return simpleMapper.phoneToPhoneDTO(phone);
    }

    @Transactional
    public PhoneDTO create(PhoneDTO phoneDTO)
    {
        Phone phone = simpleMapper.phoneDTOToPhone(phoneDTO);
        phone.setPerson(resolvePerson(phoneDTO));
        Phone saved = phoneDAO.insert(phone);
        return simpleMapper.phoneToPhoneDTO(saved);
    }

    @Transactional
    public PhoneDTO update(PhoneDTO phoneDTO)
    {
        Long id = getRequiredId(phoneDTO);
        Phone existing = getRequiredPhone(id);
        Phone updated = simpleMapper.phoneDTOToPhone(phoneDTO);

        existing.setPrefix(updated.getPrefix());
        existing.setNumber(updated.getNumber());
        existing.setPerson(resolvePerson(phoneDTO));

        Phone saved = phoneDAO.update(existing);
        return simpleMapper.phoneToPhoneDTO(saved);
    }

    @Transactional
    public PhoneDTO delete(PhoneDTO phoneDTO)
    {
        Long id = getRequiredId(phoneDTO);
        Phone existing = getRequiredPhone(id);
        PhoneDTO deleted = simpleMapper.phoneToPhoneDTO(existing);
        phoneDAO.delete(existing);
        return deleted;
    }

    @Transactional
    public PhoneDTO delete(long id)
    {
        Phone existing = getRequiredPhone(id);
        PhoneDTO deleted = simpleMapper.phoneToPhoneDTO(existing);
        phoneDAO.delete(existing);
        return deleted;
    }

    private Long getRequiredId(PhoneDTO phoneDTO)
    {
        if (phoneDTO == null || phoneDTO.getId() == null)
        {
            throw new IllegalArgumentException("PhoneDTO id is required");
        }

        return phoneDTO.getId();
    }

    private Phone getRequiredPhone(Long id)
    {
        return phoneDAO.findById(id)
                .orElseThrow(() -> new NotFoundException("Phone not found: " + id));
    }

    private Person resolvePerson(PhoneDTO phoneDTO)
    {
        if (phoneDTO == null || phoneDTO.getPerson() == null || phoneDTO.getPerson().getId() == null)
        {
            return null;
        }

        Long personId = phoneDTO.getPerson().getId();
        return personDAO.findById(personId)
                .orElseThrow(() -> new NotFoundException("Person not found: " + personId));
    }
}
