package com.rootslabs.hexagonal.infrastructure.config

import com.rootslabs.hexagonal.adapter.out.client.FindAddressAdapter
import com.rootslabs.hexagonal.adapter.out.client.ViaCepClient
import com.rootslabs.hexagonal.application.port.`in`.FindAddressUseCase
import com.rootslabs.hexagonal.application.port.out.FindAddressByZipCode
import com.rootslabs.hexagonal.application.service.FindAddressService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class AddressConfig {

	@Bean
	fun findAddressByZipCode(viaCepClient: ViaCepClient): FindAddressByZipCode =
		FindAddressAdapter(viaCepClient)

	@Bean
	fun findAddressUseCase(findAddressByZipCode: FindAddressByZipCode): FindAddressUseCase =
		FindAddressService(findAddressByZipCode)
}
