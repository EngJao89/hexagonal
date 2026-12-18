package com.rootslabs.hexagonal.application.service

import com.rootslabs.hexagonal.application.exception.CustomerNotFoundException
import com.rootslabs.hexagonal.application.port.`in`.DeleteCustomerUseCase
import com.rootslabs.hexagonal.application.port.out.DeleteCustomer
import com.rootslabs.hexagonal.application.port.out.FindCustomerById

class DeleteCustomerService(
	private val findCustomerById: FindCustomerById,
	private val deleteCustomer: DeleteCustomer,
) : DeleteCustomerUseCase {

	override fun delete(id: String) {
		require(id.isNotBlank()) { "id must not be blank" }

		val existing = findCustomerById.find(id) ?: throw CustomerNotFoundException(id)

		deleteCustomer.delete(existing.id)
	}
}
