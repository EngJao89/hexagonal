package com.rootslabs.hexagonal.application.port.`in`

import com.rootslabs.hexagonal.domain.Address

fun interface FindAddressUseCase {
	fun find(zipCode: String): Address
}
