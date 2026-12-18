package com.rootslabs.hexagonal.application.exception

class CustomerAddressNotFoundException(customerId: String) :
	RuntimeException("address not found for customer: $customerId")
