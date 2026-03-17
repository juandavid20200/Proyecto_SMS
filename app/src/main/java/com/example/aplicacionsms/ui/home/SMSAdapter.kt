package com.example.aplicacionsms.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicacionsms.data.model.SMSMessage
import com.example.aplicacionsms.databinding.SmsItemBinding
import java.text.SimpleDateFormat
import java.util.*

//Conecta los datos (List<SMSMessage>) con la interfaz gráfica
class SMSAdapter(

    //Lista de mensajes a mostrar
    private var smsList: List<SMSMessage>,
    //Funcion cuando el usuario toca un mensaje
    private val onItemClick: (SMSMessage) -> Unit
) : RecyclerView.Adapter<SMSAdapter.SMSViewHolder>() {

    //Clase que representa la lista de un solo mensaje
    inner class SMSViewHolder(private val binding: SmsItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

            //Llena los elementos visuales
        fun bind(message: SMSMessage) {
            binding.textAddress.text = message.address
            binding.textBody.text = message.body

            val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            binding.textDate.text = formatter.format(Date(message.date))

            // Detectar clic en el ítem
            binding.root.setOnClickListener {
                onItemClick(message)
            }
        }
    }

    //Crea cada lista
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SMSViewHolder {
        val binding = SmsItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SMSViewHolder(binding)
    }

    //Lena la lista con los datos
    override fun onBindViewHolder(holder: SMSViewHolder, position: Int) {
        holder.bind(smsList[position])
    }

    //Devuelve el número total de mensajes que se deben mostrar
    override fun getItemCount(): Int = smsList.size

    //Esta función se llama cuando hay nuevos mensajes o se refresca la lista
    fun updateList(newList: List<SMSMessage>) {
        if (smsList != newList) {
            smsList = newList.toList() // asegúrate de que sea una copia nueva
            notifyDataSetChanged()
        }
    }

}
