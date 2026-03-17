package com.example.aplicacionsms.ui.home

import android.app.Application
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.Telephony
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.aplicacionsms.data.model.MessageType
import com.example.aplicacionsms.data.model.SMSMessage
import androidx.lifecycle.*

//encargado de preparar los datos de los SMS  para mostrarlos en la interfaz (UI), sin que la UI se preocupe de cómo se procesan
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    //lista privada y mutable que contiene todos los SMS cargados
    private val _smsMessages = MutableLiveData<List<SMSMessage>>()
    //versión pública solo de lectura para que la UI observe sin modificar
    val smsMessages: LiveData<List<SMSMessage>> = _smsMessages

    // Agrupar mensajes por número (address) y muestra el ultimo que llego
    val groupedMessages = MediatorLiveData<List<SMSMessage>>().apply {
        addSource(_smsMessages) { list ->
            val grouped = list.groupBy { it.address }
                .mapNotNull { (_, messages) -> messages.maxByOrNull { it.date } }
                .sortedByDescending { it.date }
            value = grouped
        }
    }


    //Carga todos los mensajes del sistema anteriores
    fun loadInboxMessagesIfPermitted() {
        val context = getApplication<Application>()
        val messages = mutableListOf<SMSMessage>()
        val uri: Uri = Telephony.Sms.CONTENT_URI
        val cursor: Cursor? = context.contentResolver.query(
            uri, null, null, null, Telephony.Sms.DEFAULT_SORT_ORDER
        )

        cursor?.use {
            val idIndex = it.getColumnIndex(Telephony.Sms._ID)
            val addressIndex = it.getColumnIndex(Telephony.Sms.ADDRESS)
            val bodyIndex = it.getColumnIndex(Telephony.Sms.BODY)
            val dateIndex = it.getColumnIndex(Telephony.Sms.DATE)
            val typeIndex = it.getColumnIndex(Telephony.Sms.TYPE)

            while (it.moveToNext()) {
                val id = it.getString(idIndex)
                val address = it.getString(addressIndex)
                val body = it.getString(bodyIndex)
                val date = it.getLong(dateIndex)
                val typeValue = it.getInt(typeIndex)

                val type = if (typeValue == Telephony.Sms.MESSAGE_TYPE_INBOX) {
                    MessageType.INBOX
                } else {
                    MessageType.SENT
                }

                messages.add(
                    SMSMessage(
                        id = id,
                        address = address,
                        body = body,
                        date = date,
                        type = type
                    )
                )
            }
        }

        _smsMessages.value = messages
    }

    //Funcion que agrega un nuevo mensaje a la lista
    fun addIncomingMessage(sms: SMSMessage) {
        val current = _smsMessages.value?.toMutableList() ?: mutableListOf()
        current.add(0, sms)
        _smsMessages.value = current


        // Agrupar por número (address) y tomar el mensaje más reciente de cada grupo
        val grouped = current
            .groupBy { it.address }
            .mapNotNull { (_, messages) -> messages.maxByOrNull { it.date } }
            .sortedByDescending { it.date }

        groupedMessages.value = grouped
    }
}
