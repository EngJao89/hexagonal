package com.rootslabs.hexagonal.application.service

import com.rootslabs.hexagonal.application.exception.CustomerAddressNotFoundException
import com.rootslabs.hexagonal.application.exception.CustomerNotFoundException
import com.rootslabs.hexagonal.application.port.`in`.DeleteCustomerAddressUseCase
import com.rootslabs.hexagonal.application.port.out.FindCustomerById
import com.rootslabs.hexagonal.application.port.out.UpdateCustomer

class DeleteCustomerAddressService(
	private val findCustomerById: FindCustomerById,
	private val updateCustomer: UpdateCustomer,
) : DeleteCustomerAddressUseCase {

	override fun delete(id: String) {
		require(id.isNotBlank()) { "id must not be blank" }

		val existing = findCustomerById.find(id) ?: throw CustomerNotFoundException(id)
		if (existing.address == null) throw CustomerAddressNotFoundException(id)

		updateCustomer.update(existing.copy(address = null))
	}
}
