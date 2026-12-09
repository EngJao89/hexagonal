package com.rootslabs.hexagonal.domain

import java.time.Instant
import java.util.UUID

data class Message(
	val id: String = UUID.randomUUID().toString(),
	val payload: String,
	val createdAt: Instant = Instant.now(),
)
