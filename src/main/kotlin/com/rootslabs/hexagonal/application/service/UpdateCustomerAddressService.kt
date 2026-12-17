package com.rootslabs.hexagonal.application.service

import com.rootslabs.hexagonal.application.exception.CustomerNotFoundException
import com.rootslabs.hexagonal.application.port.`in`.UpdateCustomerAddressCommand
import com.rootslabs.hexagonal.application.port.`in`.UpdateCustomerAddressUseCase
import com.rootslabs.hexagonal.application.port.out.FindAddressByZipCode
import com.rootslabs.hexagonal.application.port.out.FindCustomerById
import com.rootslabs.hexagonal.application.port.out.UpdateCustomer
import com.rootslabs.hexagonal.domain.Customer

class UpdateCustomerAddressService(
	private val findCustomerById: FindCustomerById,
	private val findAddressByZipCode: FindAddressByZipCode,
	private val updateCustomer: UpdateCustomer,
) : UpdateCustomerAddressUseCase {

	override fun update(id: String, command: UpdateCustomerAddressCommand): Customer {
		require(id.isNotBlank()) { "id must not be blank" }
		require(command.number.isNotBlank()) { "number must not be blank" }

		val existing = findCustomerById.find(id) ?: throw CustomerNotFoundException(id)
		val address = requireNotNull(
			findAddressByZipCode.find(command.zipCode, command.number.trim(), command.complement?.trim()),
		) { "address not found for zip code ${command.zipCode}" }

		return updateCustomer.update(existing.copy(address = address))
	}
}
