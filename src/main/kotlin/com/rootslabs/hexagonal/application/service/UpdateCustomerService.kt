package com.rootslabs.hexagonal.application.service

import com.rootslabs.hexagonal.application.exception.CustomerNotFoundException
import com.rootslabs.hexagonal.application.port.`in`.UpdateCustomerCommand
import com.rootslabs.hexagonal.application.port.`in`.UpdateCustomerUseCase
import com.rootslabs.hexagonal.application.port.out.FindAddressByZipCode
import com.rootslabs.hexagonal.application.port.out.FindCustomerById
import com.rootslabs.hexagonal.application.port.out.UpdateCustomer
import com.rootslabs.hexagonal.domain.Customer

class UpdateCustomerService(
	private val findCustomerById: FindCustomerById,
	private val findAddressByZipCode: FindAddressByZipCode,
	private val updateCustomer: UpdateCustomer,
) : UpdateCustomerUseCase {

	override fun update(id: String, command: UpdateCustomerCommand): Customer {
		require(id.isNotBlank()) { "id must not be blank" }
		require(command.name.isNotBlank()) { "name must not be blank" }
		require(command.email.isNotBlank()) { "email must not be blank" }
		require(command.document.isNotBlank()) { "document must not be blank" }
		require(command.number.isNotBlank()) { "number must not be blank" }

		val existing = findCustomerById.find(id) ?: throw CustomerNotFoundException(id)
		val address = requireNotNull(
			findAddressByZipCode.find(command.zipCode, command.number.trim(), command.complement?.trim()),
		) { "address not found for zip code ${command.zipCode}" }

		val updated = existing.copy(
			name = command.name.trim(),
			email = command.email.trim().lowercase(),
			document = command.document.trim(),
			address = address,
		)

		return updateCustomer.update(updated)
	}
}
