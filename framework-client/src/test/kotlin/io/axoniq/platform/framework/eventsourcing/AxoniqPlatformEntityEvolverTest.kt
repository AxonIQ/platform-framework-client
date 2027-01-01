/*
 * Copyright (c) 2022-2026. Axoniq B.V.
 *
 * Licensed under the Axoniq Terms of Service (the "Terms"). You may not
 * use this file except in compliance with the Terms, available at
 * https://www.axoniq.io/legal/terms-of-service
 */

package io.axoniq.platform.framework.eventsourcing

import io.mockk.every
import io.mockk.mockk
import org.axonframework.messaging.core.Context
import org.axonframework.messaging.core.unitofwork.ProcessingContext
import org.axonframework.modelling.EntityEvolver
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class AxoniqPlatformEntityEvolverTest {

    private val context = mockk<ProcessingContext> {
        every { getResource(any<Context.ResourceKey<Any>>()) } returns null
    }

    @Test
    fun `lets the delegate create an absent entity`() {
        val evolver = AxoniqPlatformEntityEvolver(EntityEvolver<String> { entity, _, _ -> "created from $entity" })

        assertEquals("created from null", evolver.evolve(null, mockk(), context))
    }
}
