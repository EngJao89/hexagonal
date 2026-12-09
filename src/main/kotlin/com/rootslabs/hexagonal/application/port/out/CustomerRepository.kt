package com.rootslabs.hexagonal.application.port.out

import com.rootslabs.hexagonal.domain.Customer

fun interface CustomerRepository {
	fun save(customer: Customer): Customer
}
