package com.rootslabs.hexagonal.application.exception

class AddressNotFoundException(zipCode: String) : RuntimeException("address not found for zip code $zipCode")
