package com.example.aplicacionsms.data.repository


import android.content.Context
import android.net.Uri
import android.provider.Telephony
import com.example.aplicacionsms.data.model.MessageType
import com.example.aplicacionsms.data.model.SMSMessage

//accede a la base de datos de SMS del sistema Android, usando el ContentResolver (MVVM)
class SMSRepository(private val context: Context) {

    //devuelve una lista de mensajes de texto (SMS) de la bandeja de entrada INBOX)
    fun getInboxMessages(): List<SMSMessage> {

        //Se crea una lista mutable donde se irán almacenando los resultados
        val smsList = mutableListOf<SMSMessage>()

        // URI para acceder a la bandeja de entrada
        val uri: Uri = Telephony.Sms.Inbox.CONTENT_URI

        // Columnas que vamos a extraer
        val projection = arrayOf(
            Telephony.Sms._ID,
            Telephony.Sms.ADDRESS,
            Telephony.Sms.BODY,
            Telephony.Sms.DATE
        )

        // Consulta con ContentResolver
        val cursor = context.contentResolver.query(
            uri,
            projection,
            null,
            null,
            Telephony.Sms.DEFAULT_SORT_ORDER // ordenados por fecha
        )

        //Se recorre el Cursor resultado de la consulta
        cursor?.use {
            val idIndex = it.getColumnIndexOrThrow(Telephony.Sms._ID)
            val addressIndex = it.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
            val bodyIndex = it.getColumnIndexOrThrow(Telephony.Sms.BODY)
            val dateIndex = it.getColumnIndexOrThrow(Telephony.Sms.DATE)

            while (it.moveToNext()) {
                val message = SMSMessage(
                    id = it.getString(idIndex),
                    address = it.getString(addressIndex) ?: "Desconocido",
                    body = it.getString(bodyIndex) ?: "",
                    date = it.getLong(dateIndex),
                    type = MessageType.INBOX
                )
                smsList.add(message)
            }
        }
        //devulve una lista de los mensajes obtenidos en el sistema
        return smsList
    }
}