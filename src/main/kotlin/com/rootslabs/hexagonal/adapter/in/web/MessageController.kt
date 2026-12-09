package com.rootslabs.hexagonal.adapter.`in`.web

import com.rootslabs.hexagonal.application.port.`in`.PublishMessageUseCase
import com.rootslabs.hexagonal.domain.Message
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/messages")
class MessageController(
	private val publishMessage: PublishMessageUseCase,
) {

	@PostMapping
	@ResponseStatus(HttpStatus.ACCEPTED)
	fun publish(@Valid @RequestBody request: PublishMessageRequest): Message =
		publishMessage.publish(request.payload)
}

data class PublishMessageRequest(
	@field:NotBlank
	val payload: String,
)
