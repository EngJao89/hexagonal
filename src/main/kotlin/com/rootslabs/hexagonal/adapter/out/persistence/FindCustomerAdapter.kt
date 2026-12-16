package com.rootslabs.hexagonal.adapter.out.persistence

import com.rootslabs.hexagonal.adapter.out.persistence.mapper.toDomain
import com.rootslabs.hexagonal.adapter.out.persistence.repository.CustomerMongoRepository
import com.rootslabs.hexagonal.application.port.out.FindCustomerByDocument
import com.rootslabs.hexagonal.application.port.out.FindCustomerById
import com.rootslabs.hexagonal.domain.Customer
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Component

@Component
class FindCustomerAdapter(
	private val customerMongoRepository: CustomerMongoRepository,
) : FindCustomerById, FindCustomerByDocument {

	override fun find(id: String): Customer? =
		customerMongoRepository.findByIdOrNull(id)?.toDomain()

	override fun findByDocument(document: String): Customer? =
		customerMongoRepository.findByDocument(document)?.toDomain()
}
