package com.rootslabs.hexagonal.application.port.`in`

import com.rootslabs.hexagonal.domain.Customer

fun interface UpdateCustomerUseCase {
	fun update(id: String, command: UpdateCustomerCommand): Customer
}

data class UpdateCustomerCommand(
	val name: String,
	val email: String,
	val document: String,
	val zipCode: String,
	val number: String,
	val complement: String? = null,
)
