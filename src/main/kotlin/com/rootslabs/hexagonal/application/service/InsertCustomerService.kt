package com.rootslabs.hexagonal.application.service

import com.rootslabs.hexagonal.application.port.`in`.InsertCustomerCommand
import com.rootslabs.hexagonal.application.port.`in`.InsertCustomerUseCase
import com.rootslabs.hexagonal.application.port.out.CustomerRepository
import com.rootslabs.hexagonal.application.port.out.FindAddressByZipCode
import com.rootslabs.hexagonal.domain.Customer
import org.springframework.stereotype.Service

@Service
class InsertCustomerService(
	private val customerRepository: CustomerRepository,
	private val findAddressByZipCode: FindAddressByZipCode,
) : InsertCustomerUseCase {

	override fun insert(command: InsertCustomerCommand): Customer {
		require(command.name.isNotBlank()) { "name must not be blank" }
		require(command.email.isNotBlank()) { "email must not be blank" }
		require(command.document.isNotBlank()) { "document must not be blank" }
		require(command.number.isNotBlank()) { "number must not be blank" }

		val address = requireNotNull(
			findAddressByZipCode.find(command.zipCode, command.number.trim(), command.complement?.trim()),
		) { "address not found for zip code ${command.zipCode}" }

		val customer = Customer(
			name = command.name.trim(),
			email = command.email.trim().lowercase(),
			document = command.document.trim(),
			address = address,
		)

		return customerRepository.save(customer)
	}
}
