package com.rootslabs.hexagonal.adapter.out.persistence

import com.rootslabs.hexagonal.adapter.out.persistence.mapper.toDomain
import com.rootslabs.hexagonal.adapter.out.persistence.mapper.toEntity
import com.rootslabs.hexagonal.adapter.out.persistence.repository.CustomerMongoRepository
import com.rootslabs.hexagonal.application.port.out.CustomerRepository
import com.rootslabs.hexagonal.domain.Customer

class InsertCustomerAdapter(
	private val customerMongoRepository: CustomerMongoRepository,
) : CustomerRepository {

	override fun save(customer: Customer): Customer =
		customerMongoRepository.save(customer.toEntity()).toDomain()
}
