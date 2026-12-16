package com.rootslabs.hexagonal.application.service

import com.rootslabs.hexagonal.application.exception.AddressNotFoundException
import com.rootslabs.hexagonal.application.port.`in`.FindAddressUseCase
import com.rootslabs.hexagonal.application.port.out.FindAddressByZipCode
import com.rootslabs.hexagonal.domain.Address

class FindAddressService(
	private val findAddressByZipCode: FindAddressByZipCode,
) : FindAddressUseCase {

	override fun find(zipCode: String): Address {
		val normalized = zipCode.trim()
		require(normalized.matches(ZIP_CODE)) { "must be a valid zip code" }
		return findAddressByZipCode.find(normalized, "", null)
			?: throw AddressNotFoundException(normalized)
	}

	private companion object {
		val ZIP_CODE = Regex("\\d{5}-?\\d{3}")
	}
}
