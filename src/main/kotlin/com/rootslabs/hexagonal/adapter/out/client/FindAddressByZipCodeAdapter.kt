package com.rootslabs.hexagonal.adapter.out.client

import com.rootslabs.hexagonal.application.port.out.FindAddressByZipCode
import com.rootslabs.hexagonal.domain.Address
import feign.FeignException
import org.springframework.stereotype.Component

@Component
class FindAddressByZipCodeAdapter(
	private val viaCepClient: ViaCepClient,
) : FindAddressByZipCode {

	override fun find(zipCode: String, number: String, complement: String?): Address? {
		val digits = zipCode.filter(Char::isDigit)
		if (digits.length != 8) return null

		val response = try {
			viaCepClient.findByZipCode(digits)
		} catch (_: FeignException.BadRequest) {
			return null
		}
		if (response.error != null) return null

		return Address(
			street = response.street.orEmpty(),
			number = number,
			complement = complement,
			neighborhood = response.neighborhood.orEmpty(),
			city = response.city.orEmpty(),
			state = response.state.orEmpty(),
			zipCode = digits,
		)
	}
}
