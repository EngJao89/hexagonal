package com.rootslabs.hexagonal.adapter.out.persistence

import com.rootslabs.hexagonal.adapter.out.persistence.mapper.toDomain
import com.rootslabs.hexagonal.adapter.out.persistence.mapper.toEntity
import com.rootslabs.hexagonal.adapter.out.persistence.repository.CustomerMongoRepository
import com.rootslabs.hexagonal.application.port.out.CustomerRepository
import com.rootslabs.hexagonal.application.port.out.FindCustomerByDocument
import com.rootslabs.hexagonal.application.port.out.FindCustomerById
import com.rootslabs.hexagonal.domain.Customer
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Component

@Component
class CustomerPersistenceAdapter(
	private val customerMongoRepository: CustomerMongoRepository,
) : CustomerRepository, FindCustomerById, FindCustomerByDocument {

	override fun save(customer: Customer): Customer =
		customerMongoRepository.save(customer.toEntity()).toDomain()

	override fun find(id: String): Customer? =
		customerMongoRepository.findByIdOrNull(id)?.toDomain()

	override fun findByDocument(document: String): Customer? =
		customerMongoRepository.findByDocument(document)?.toDomain()
}
