package com.rootslabs.hexagonal.adapter.`in`.web

import com.rootslabs.hexagonal.adapter.`in`.web.response.AddressResponse
import com.rootslabs.hexagonal.application.port.`in`.FindAddressUseCase
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/addresses")
class AddressController(
	private val findAddress: FindAddressUseCase,
) {

	@GetMapping("/{zipCode}")
	fun findByZipCode(@PathVariable zipCode: String): AddressResponse =
		AddressResponse.from(findAddress.find(zipCode))
}
