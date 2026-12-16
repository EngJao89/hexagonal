package com.rootslabs.hexagonal.infrastructure.config

import com.rootslabs.hexagonal.application.port.`in`.PublishMessageUseCase
import com.rootslabs.hexagonal.application.port.out.MessagePublisher
import com.rootslabs.hexagonal.application.service.PublishMessageService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class UseCaseConfig {

	@Bean
	fun publishMessageUseCase(messagePublisher: MessagePublisher): PublishMessageUseCase =
		PublishMessageService(messagePublisher)
}
