package com.kotlinconf.workshop.plugins

import com.kotlinconf.workshop.ChatMessage
import io.ktor.server.application.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

fun Application.configureChatRouting(chat: Chat = Chat()) {
    routing {
        webSocket("/chat") {
            handleSocket(this, chat)
        }
    }
}

// Task: Implement chat server using SharedFlow
suspend fun handleSocket(
    socket: WebSocketServerSession,
    chat: Chat,
) {
    coroutineScope {
        launch {
            while (true) {
                val chatMessage = socket.receiveDeserialized<ChatMessage>()
                chat.broadcastMessage(chatMessage)
            }
        }
        launch {
            chat.messageFlow.collect {
                socket.sendSerialized(it)
            }
        }
    }
}

class Chat {
    val messageFlow: SharedFlow<ChatMessage>
        field = MutableSharedFlow(replay = 10)

    suspend fun broadcastMessage(message: ChatMessage) {
        messageFlow.emit(message)
    }
}
