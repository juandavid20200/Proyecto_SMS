package com.example.aplicacionsms.ui.newmessage

import android.Manifest
import android.app.Activity
import android.app.PendingIntent
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.telephony.SmsManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.aplicacionsms.databinding.FragmentNewMessageBinding

class NewMessageFragment : Fragment() {

    private var _binding: FragmentNewMessageBinding? = null
    private val binding get() = _binding!!

    private val SEND_SMS_PERMISSION_REQUEST_CODE = 2001
    private val SMS_SENT_ACTION = "SMS_SENT"

    private var smsSentReceiver: BroadcastReceiver? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNewMessageBinding.inflate(inflater, container, false)

        binding.sendButton.setOnClickListener {
            sendSmsIfPermitted()
        }

        return binding.root
    }

    private fun sendSmsIfPermitted() {
        val phone = binding.phoneEditText.text.toString()
        val message = binding.messageEditText.text.toString()

        if (phone.isBlank() || message.isBlank()) {
            Toast.makeText(requireContext(), "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.SEND_SMS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.SEND_SMS),
                SEND_SMS_PERMISSION_REQUEST_CODE
            )
        } else {
            sendSms(phone, message)
        }
    }

    private fun sendSms(phone: String, message: String) {
        val sentIntent = PendingIntent.getBroadcast(
            requireContext(), 0,
            Intent(SMS_SENT_ACTION), PendingIntent.FLAG_IMMUTABLE
        )

        smsSentReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                when (resultCode) {
                    Activity.RESULT_OK -> {
                        Toast.makeText(context, "✅ SMS enviado correctamente", Toast.LENGTH_SHORT).show()
                        binding.phoneEditText.text.clear()
                        binding.messageEditText.text.clear()

                        // 👉 NUEVO: Enviar broadcast interno para actualizar lista
                        val timestamp = System.currentTimeMillis()
                        val internalIntent = Intent("com.example.aplicacionsms.NEW_SMS_RECEIVED").apply {
                            putExtra("id", "$timestamp-$phone")
                            putExtra("address", phone)
                            putExtra("body", message)
                            putExtra("date", timestamp)
                            putExtra("type", "SENT")
                        }
                        context?.sendBroadcast(internalIntent)
                    }

                    SmsManager.RESULT_ERROR_GENERIC_FAILURE ->
                        showError("❌ Error genérico al enviar SMS")
                    SmsManager.RESULT_ERROR_NO_SERVICE ->
                        showError("❌ No hay señal o servicio disponible")
                    SmsManager.RESULT_ERROR_NULL_PDU ->
                        showError("❌ Error de formato PDU")
                    SmsManager.RESULT_ERROR_RADIO_OFF ->
                        showError("❌ Modo avión o señal desactivada")
                    else ->
                        showError("❌ Error desconocido al enviar SMS")
                }
            }
        }

        ContextCompat.registerReceiver(
            requireContext(),
            smsSentReceiver!!,
            IntentFilter(SMS_SENT_ACTION),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        try {
            val smsManager = SmsManager.getDefault()
            smsManager.sendTextMessage(phone, null, message, sentIntent, null)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "❌ Error al enviar mensaje: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun showError(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == SEND_SMS_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                sendSmsIfPermitted()
            } else {
                Toast.makeText(requireContext(), "Permiso para enviar SMS denegado", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        smsSentReceiver?.let {
            requireContext().unregisterReceiver(it)
        }
        _binding = null
    }
}
