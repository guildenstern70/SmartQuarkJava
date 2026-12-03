/*
 * The SmartQuark Project Java Edition
 * Copyright (c) Alessio Saltarin, 2026
 * This software is licensed under ISC License
 * See LICENSE
 */

package net.littlelite.dao;

import jakarta.data.repository.CrudRepository;
import jakarta.data.repository.Repository;
import net.littlelite.model.Phone;

@Repository
public interface PhoneDAO extends CrudRepository<Phone, Long>
{
}
