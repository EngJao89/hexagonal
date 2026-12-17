package com.rootslabs.hexagonal.adapter.out.persistence

import com.rootslabs.hexagonal.adapter.out.persistence.mapper.toDomain
import com.rootslabs.hexagonal.adapter.out.persistence.mapper.toEntity
import com.rootslabs.hexagonal.adapter.out.persistence.repository.CustomerMongoRepository
import com.rootslabs.hexagonal.application.port.out.UpdateCustomer
import com.rootslabs.hexagonal.domain.Customer

class UpdateCustomerAdapter(
	private val customerMongoRepository: CustomerMongoRepository,
) : UpdateCustomer {

	override fun update(customer: Customer): Customer =
		customerMongoRepository.save(customer.toEntity()).toDomain()
}
