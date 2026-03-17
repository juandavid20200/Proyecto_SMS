package com.example.aplicacionsms.ui.home

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aplicacionsms.data.model.MessageType
import com.example.aplicacionsms.data.model.SMSMessage
import com.example.aplicacionsms.databinding.FragmentHomeBinding
import android.util.Log
import com.example.aplicacionsms.ui.chat.ChatFragment
import com.example.aplicacionsms.R
import androidx.navigation.fragment.findNavController
import androidx.core.os.bundleOf

//HomeFragment es un fragmento que se mostrará dentro de MainActivity
//Pantalla principal de la app
class HomeFragment : Fragment() {

            private var _binding: FragmentHomeBinding? = null
            private val binding get() = _binding!!

            private lateinit var viewModel: HomeViewModel
            private lateinit var adapter: SMSAdapter

            private val SMS_PERMISSION_CODE = 101

            //Configura la vista
            override fun onCreateView(
                inflater: LayoutInflater,
                container: ViewGroup?,
                savedInstanceState: Bundle?
            ): View {
                _binding = FragmentHomeBinding.inflate(inflater, container, false)

                viewModel = ViewModelProvider(
                    this,
                    ViewModelProvider.AndroidViewModelFactory.getInstance(requireActivity().application)
                )[HomeViewModel::class.java]

                adapter = SMSAdapter(emptyList()) { smsMessage ->
                    findNavController().navigate(
                        R.id.action_homeFragment_to_chatFragment,
                        bundleOf("address" to smsMessage.address)
                    )
                }

                binding.smsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
                binding.smsRecyclerView.adapter = adapter

                // 👇 Aquí solo pedimos el permiso, el observe irá dentro del metodo correcto
                checkAndRequestPermissions()

                return binding.root
            }


    //Verifica si el permiso está concedido
    private fun checkAndRequestPermissions() {
        val permission = Manifest.permission.READ_SMS
        if (ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED) {
            // 👇 Asegúrate de llamar esta función (que incluye el observe)
            loadAndObserveMessages()
        } else {
            ActivityCompat.requestPermissions(requireActivity(), arrayOf(permission), SMS_PERMISSION_CODE)
        }
    }



    private fun observeMessages() {
        viewModel.groupedMessages.observe(viewLifecycleOwner) { groupedList ->
            adapter.updateList(groupedList)
        }
    }


    //Llama al ViewModel para cargar los mensajes si hay permiso
    private fun loadAndObserveMessages() {
        viewModel.loadInboxMessagesIfPermitted()

        // 👇 Esto garantiza que siempre observes después de cargar
        viewModel.groupedMessages.observe(viewLifecycleOwner) { groupedList ->
            adapter.updateList(groupedList)
        }
    }



    // Receptor interno para recibir nuevos mensajes desde SmsReceiver.kt
    private val smsBroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == "com.example.aplicacionsms.NEW_SMS_RECEIVED") {
                val id = intent.getStringExtra("id") ?: return
                val address = intent.getStringExtra("address") ?: return
                val body = intent.getStringExtra("body") ?: return
                val date = intent.getLongExtra("date", System.currentTimeMillis())
                val typeStr = intent.getStringExtra("type") ?: "INBOX"

                Log.d("HomeFragment", "📥 Nuevo SMS recibido del número: $address")
                Log.d("HomeFragment", "✅ Broadcast recibido con SMS enviado o recibido")
                Toast.makeText(context, "📥 Nuevo SMS: $body", Toast.LENGTH_SHORT).show()


                val sms = SMSMessage(
                    id = id,
                    address = address,
                    body = body,
                    date = date,
                    type = MessageType.valueOf(typeStr)
                )

                viewModel.addIncomingMessage(sms)
            }
        }
    }

    //Registra el receptor de mensajes
    override fun onResume() {
        super.onResume()
        val filter = IntentFilter("com.example.aplicacionsms.NEW_SMS_RECEIVED")
        ContextCompat.registerReceiver(
            requireContext(),
            smsBroadcastReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED // <-- este flag es obligatorio en Android 13+
        )

    }

    //Lo anula para no consumir recursos cuando no se está mostrando el fragmento
    override fun onPause() {
        super.onPause()
        requireContext().unregisterReceiver(smsBroadcastReceiver)
    }

    //Si el usuario acepta el permiso ➜ se cargan los mensajes
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Mismo metodo que hace la observacion
                loadAndObserveMessages()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Permiso denegado. No se pueden leer los SMS.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }



    //Evita fugas de memoria eliminando el binding cuando el fragmento se destruye
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
