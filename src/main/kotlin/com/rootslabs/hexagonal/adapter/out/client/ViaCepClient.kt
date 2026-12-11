package com.rootslabs.hexagonal.adapter.out.client

import com.rootslabs.hexagonal.adapter.out.client.response.ViaCepAddressResponse
import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable

@FeignClient(name = "viaCepClient", url = "\${app.clients.address.url}")
interface ViaCepClient {

	@GetMapping("/{zipCode}/json/")
	fun findByZipCode(@PathVariable zipCode: String): ViaCepAddressResponse
}
