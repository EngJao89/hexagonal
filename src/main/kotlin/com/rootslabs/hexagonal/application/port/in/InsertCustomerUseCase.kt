package com.rootslabs.hexagonal.application.port.`in`

import com.rootslabs.hexagonal.domain.Address
import com.rootslabs.hexagonal.domain.Customer

fun interface InsertCustomerUseCase {
	fun insert(command: InsertCustomerCommand): Customer
}

data class InsertCustomerCommand(
	val name: String,
	val email: String,
	val document: String,
	val address: Address,
)
