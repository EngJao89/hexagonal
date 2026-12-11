package com.rootslabs.hexagonal.application.port.out

import com.rootslabs.hexagonal.domain.Address

fun interface FindAddressByZipCode {
	fun find(zipCode: String, number: String, complement: String?): Address?
}
