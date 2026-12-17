package com.rootslabs.hexagonal.application.port.`in`

import com.rootslabs.hexagonal.domain.Customer

fun interface UpdateCustomerAddressUseCase {
	fun update(id: String, command: UpdateCustomerAddressCommand): Customer
}

data class UpdateCustomerAddressCommand(
	val zipCode: String,
	val number: String,
	val complement: String? = null,
)
