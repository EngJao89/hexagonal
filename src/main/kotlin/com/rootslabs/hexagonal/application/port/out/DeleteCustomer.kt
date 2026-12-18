package com.rootslabs.hexagonal.application.port.out

fun interface DeleteCustomer {
	fun delete(id: String)
}
