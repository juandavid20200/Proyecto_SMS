package com.example.aplicacionsms.ui.chat

import android.os.Bundle
import android.telephony.SmsManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aplicacionsms.data.model.MessageType
import com.example.aplicacionsms.data.model.SMSMessage
import com.example.aplicacionsms.databinding.FragmentChatBinding
import com.example.aplicacionsms.ui.home.HomeViewModel
import com.example.aplicacionsms.ui.home.SMSAdapter

import android.os.Handler
import android.os.Looper
import android.util.Log


//Pantalla de chat con un número específico
class ChatFragment : Fragment() {
    //Accede a los elementos del layout
    private var _binding: FragmentChatBinding? = null
    private val binding get() = _binding!!
    //referencia al homeViewModel que contiene los mensajes
    private lateinit var viewModel: HomeViewModel

    //Adaptador para mostrar los mensajes
    private lateinit var chatAdapter: SMSAdapter

    //Numero telefonico del chat
    private var address: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChatBinding.inflate(inflater, container, false)

        //Se recupera el número telefónico que fue pasado al fragmento como argumento
        address = arguments?.getString("address")
        viewModel = ViewModelProvider(requireActivity())[HomeViewModel::class.java]

        chatAdapter = SMSAdapter(emptyList()) { }

        binding.recyclerViewChat.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = chatAdapter
        }

        //Botón para enviar SMS y limpiar los campos
        binding.sendButton.setOnClickListener {
            val msg = binding.messageEditText.text.toString()

            if (!msg.isNullOrBlank() && address != null) {
                sendSms(address!!, msg)
                binding.messageEditText.text.clear()

            } else {
                Toast.makeText(context, "Mensaje vacío o número no encontrado", Toast.LENGTH_SHORT).show()
            }
        }


        //Actualizacion en la pantalla principal del mensaje
        viewModel.smsMessages.observe(viewLifecycleOwner) { allMessages ->
            val filtered = allMessages.filter { it.address == address }
            chatAdapter.updateList(filtered.sortedBy { it.date })
        }

        return binding.root
    }

    //funcion de enviar mensaje
    private fun sendSms(phone: String, message: String) {
        val smsManager = SmsManager.getDefault()
        smsManager.sendTextMessage(phone, null, message, null, null)

        val sms = SMSMessage(
            id = "${System.currentTimeMillis()}-$phone",
            address = phone,
            body = message,
            date = System.currentTimeMillis(),
            type = MessageType.SENT
        )
        viewModel.addIncomingMessage(sms)
    }

    //Cuando el fragmento se destruye, se elimina el binding para evitar pérdidas de memoria
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
