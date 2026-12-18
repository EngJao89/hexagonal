package com.rootslabs.hexagonal.adapter.out.persistence.mapper

import com.rootslabs.hexagonal.adapter.out.persistence.entity.AddressEntity
import com.rootslabs.hexagonal.adapter.out.persistence.entity.CustomerEntity
import com.rootslabs.hexagonal.domain.Address
import com.rootslabs.hexagonal.domain.Customer

fun Customer.toEntity() = CustomerEntity(
	id = id,
	name = name,
	email = email,
	document = document,
	address = address?.toEntity(),
	createdAt = createdAt,
)

fun CustomerEntity.toDomain() = Customer(
	id = id,
	name = name,
	email = email,
	document = document,
	address = address?.toDomain(),
	createdAt = createdAt,
)

private fun Address.toEntity() = AddressEntity(
	street = street,
	number = number,
	complement = complement,
	neighborhood = neighborhood,
	city = city,
	state = state,
	zipCode = zipCode,
	country = country,
)

private fun AddressEntity.toDomain() = Address(
	street = street,
	number = number,
	complement = complement,
	neighborhood = neighborhood,
	city = city,
	state = state,
	zipCode = zipCode,
	country = country,
)
