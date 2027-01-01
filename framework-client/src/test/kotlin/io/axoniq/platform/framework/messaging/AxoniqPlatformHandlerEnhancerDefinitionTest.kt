/*
 * Copyright (c) 2022-2026. Axoniq B.V.
 *
 * Licensed under the Axoniq Terms of Service (the "Terms"). You may not
 * use this file except in compliance with the Terms, available at
 * https://www.axoniq.io/legal/terms-of-service
 */

package io.axoniq.platform.framework.messaging

import io.axoniq.platform.framework.messaging.enhancing.AxoniqPlatformEventHandlingMember
import io.axoniq.platform.framework.messaging.enhancing.AxoniqPlatformMessageHandlingMember
import io.mockk.every
import io.mockk.mockk
import org.axonframework.messaging.commandhandling.CommandMessage
import org.axonframework.messaging.commandhandling.annotation.CommandHandler
import org.axonframework.messaging.core.ClassBasedMessageTypeResolver
import org.axonframework.messaging.core.Message
import org.axonframework.messaging.core.annotation.AnnotatedHandlerInspector
import org.axonframework.messaging.core.annotation.ClasspathHandlerDefinition
import org.axonframework.messaging.core.annotation.ClasspathParameterResolverFactory
import org.axonframework.messaging.core.annotation.HandlerAttributes
import org.axonframework.messaging.core.annotation.MessageHandlingMember
import org.axonframework.messaging.core.interception.annotation.ExceptionHandler
import org.axonframework.messaging.eventhandling.EventMessage
import org.axonframework.messaging.eventhandling.annotation.EventHandler
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.util.Optional

class AxoniqPlatformHandlerEnhancerDefinitionTest {

    class Handlers {
        @CommandHandler(commandName = "renamed.Command")
        fun handle(command: String) = Unit

        @EventHandler(eventName = "renamed.Event")
        fun on(event: String) = Unit

        @ExceptionHandler
        fun onFailure(exception: Exception) = Unit
    }

    private val inspector = AnnotatedHandlerInspector.inspectType(
            Handlers::class.java,
            ClassBasedMessageTypeResolver(),
            ClasspathParameterResolverFactory.forClass(Handlers::class.java),
            ClasspathHandlerDefinition.forClass(Handlers::class.java),
    )

    private fun handlerOf(messageType: Class<out Message>) =
            inspector.getUniqueHandlers(Handlers::class.java, messageType).first()

    @Test
    fun `passes on the attributes of a command handler`() {
        val member = handlerOf(CommandMessage::class.java)
                .unwrap(AxoniqPlatformMessageHandlingMember::class.java).orElseThrow()

        assertEquals(Optional.of("renamed.Command"), member.attribute<String>(HandlerAttributes.COMMAND_NAME))
    }

    @Test
    fun `passes on the attributes of an event handler`() {
        val member = handlerOf(EventMessage::class.java)
                .unwrap(AxoniqPlatformEventHandlingMember::class.java).orElseThrow()

        assertEquals(Optional.of("renamed.Event"), member.attribute<String>(HandlerAttributes.EVENT_NAME))
    }

    @Test
    fun `passes on the priority of an exception handler`() {
        val member = inspector.allInterceptors.getValue(Handlers::class.java).single()
                .unwrap(AxoniqPlatformEventHandlingMember::class.java).orElseThrow()

        assertEquals(Int.MAX_VALUE, member.priority())
    }

    @Test
    fun `passes on the priority of a message handler`() {
        val delegate = mockk<MessageHandlingMember<Any>> { every { priority() } returns 42 }

        assertEquals(42, AxoniqPlatformMessageHandlingMember(delegate, "Handlers").priority())
    }
}
