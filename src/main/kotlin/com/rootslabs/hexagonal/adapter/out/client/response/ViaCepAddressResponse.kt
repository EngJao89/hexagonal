package com.rootslabs.hexagonal.adapter.out.client.response

import com.fasterxml.jackson.annotation.JsonProperty

data class ViaCepAddressResponse(
	val cep: String? = null,
	@JsonProperty("logradouro") val street: String? = null,
	@JsonProperty("bairro") val neighborhood: String? = null,
	@JsonProperty("localidade") val city: String? = null,
	@JsonProperty("uf") val state: String? = null,
	@JsonProperty("erro") val error: String? = null,
)
