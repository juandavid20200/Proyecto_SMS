package com.example.aplicacionsms.data.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.telephony.SmsMessage
import android.util.Log
import android.widget.Toast

// Define un BroadcastReceiver cuando el sistema recibe un mensaje SMS
class SmsReceiver : BroadcastReceiver() {
    //se ejecuta automáticamente cuando se recibe el evento configurado (SMS_RECEIVED en este caso)
    override fun onReceive(context: Context, intent: Intent) {
        //Se asegura de que el evento sea efectivamente un SMS recibido
        if (intent.action == "android.provider.Telephony.SMS_RECEIVED") {
            //Extrae los datos adjuntos al intent (peticion)
            val bundle: Bundle? = intent.extras
            if (bundle != null) {
                val pdus = bundle.get("pdus") as Array<*> //Datos crudo del mensaje
                val format = bundle.getString("format") //Codificacion

                //Decodificacion
                for (pdu in pdus) {
                    val sms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        SmsMessage.createFromPdu(pdu as ByteArray, format)
                    } else {
                        SmsMessage.createFromPdu(pdu as ByteArray)
                    }
                    //Numero del remitente
                    val sender = sms.displayOriginatingAddress
                    //Contenido del mensaje
                    val body = sms.displayMessageBody
                    //Fecha y hora de recepcion
                    val timestamp = sms.timestampMillis

                    //Muestra un mensaje en consola (Logcat).
                    Log.d("SmsReceiver", "📩 Recibido SMS de: $sender con mensaje: $body")
                    Toast.makeText(context, "📩 SMS: $body", Toast.LENGTH_SHORT).show()

                    // 🔄 ENVÍA el Broadcast interno a HomeFragment
                    val internalIntent = Intent("com.example.aplicacionsms.NEW_SMS_RECEIVED").apply {
                        putExtra("id", "$timestamp-$sender")
                        putExtra("address", sender)
                        putExtra("body", body)
                        putExtra("date", timestamp)
                        putExtra("type", "INBOX")
                    }

                    context.sendBroadcast(internalIntent)
                }
            }
        }
    }
}
