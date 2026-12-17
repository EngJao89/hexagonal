package com.rootslabs.hexagonal.application.port.out

import com.rootslabs.hexagonal.domain.Customer

fun interface UpdateCustomer {
	fun update(customer: Customer): Customer
}
