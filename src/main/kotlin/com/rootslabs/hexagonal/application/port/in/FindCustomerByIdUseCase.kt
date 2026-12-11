package com.rootslabs.hexagonal.application.port.`in`

import com.rootslabs.hexagonal.domain.Customer

fun interface FindCustomerByIdUseCase {
	fun find(id: String): Customer
}
