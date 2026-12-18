package com.rootslabs.hexagonal.domain

import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

data class Customer(
	val id: String = UUID.randomUUID().toString(),
	val name: String,
	val email: String,
	val document: String,
	val address: Address?,
	val createdAt: Instant = Instant.now().truncatedTo(ChronoUnit.MILLIS),
)
