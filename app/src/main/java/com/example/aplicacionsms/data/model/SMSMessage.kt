package com.example.aplicacionsms.data.model

//  define el modelo de datos para representar los mensajes SMS dentro de la aplicación
data class SMSMessage(
    val id: String,
    val address: String,      // Número del remitente o destinatario
    val body: String,         // Contenido del mensaje
    val date: Long,           // Fecha en milisegundos (epoch)
    val type: MessageType     // Enviado o recibido
)

enum class MessageType {
    INBOX,    // Recibido
    SENT      // Enviado
}