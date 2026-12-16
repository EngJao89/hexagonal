package com.rootslabs.hexagonal.application.port.out

import com.rootslabs.hexagonal.domain.Customer

fun interface FindCustomerByDocument {
	fun findByDocument(document: String): Customer?
}
