package com.rootslabs.hexagonal.adapter.out.persistence

import com.rootslabs.hexagonal.adapter.out.persistence.repository.CustomerMongoRepository
import com.rootslabs.hexagonal.application.port.out.DeleteCustomer

class DeleteCustomerAdapter(
	private val customerMongoRepository: CustomerMongoRepository,
) : DeleteCustomer {

	override fun delete(id: String) {
		customerMongoRepository.deleteById(id)
	}
}
