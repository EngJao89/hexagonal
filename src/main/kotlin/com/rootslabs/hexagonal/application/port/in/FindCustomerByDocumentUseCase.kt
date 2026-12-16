package com.rootslabs.hexagonal.application.port.`in`

import com.rootslabs.hexagonal.domain.Customer

fun interface FindCustomerByDocumentUseCase {
	fun find(document: String): Customer
}
