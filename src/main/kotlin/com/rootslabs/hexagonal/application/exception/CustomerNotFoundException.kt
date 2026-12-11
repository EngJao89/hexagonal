package com.rootslabs.hexagonal.application.exception

class CustomerNotFoundException(id: String) : RuntimeException("customer not found: $id")
