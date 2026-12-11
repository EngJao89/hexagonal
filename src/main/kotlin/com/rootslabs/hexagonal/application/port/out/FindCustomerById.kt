package com.rootslabs.hexagonal.application.port.out

import com.rootslabs.hexagonal.domain.Customer

fun interface FindCustomerById {
	fun find(id: String): Customer?
}
