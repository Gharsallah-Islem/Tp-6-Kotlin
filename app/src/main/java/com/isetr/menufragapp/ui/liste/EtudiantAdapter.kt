package com.isetr.menufragapp.ui.liste
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.isetr.menufragapp.data.Etudiant
import com.isetr.menufragapp.databinding.ItemEtudiantBinding

/**
 * Adapter pour afficher la liste des étudiants dans un RecyclerView.
 * Gère les clics, les clics longs et les mises à jour.
 */
class EtudiantAdapter(
    private val etudiants: MutableList<Etudiant>,
    private val onItemClicked: (Etudiant) -> Unit,
    private val onItemLongClicked: ((Etudiant) -> Unit)? = null,  // Exercice 2: Suppression
    private val onItemUpdate: ((Etudiant) -> Unit)? = null        // Exercice 3: Mise à jour
) : RecyclerView.Adapter<EtudiantAdapter.EtudiantViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EtudiantViewHolder {
        val binding = ItemEtudiantBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EtudiantViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EtudiantViewHolder, position: Int) {
        val etudiant = etudiants[position]
        holder.bind(etudiant)
        
        // Click normal: navigation vers détails
        holder.itemView.setOnClickListener {
            onItemClicked(etudiant)
        }
        
        // Long click: suppression (Exercice 2)
        holder.itemView.setOnLongClickListener {
            onItemLongClicked?.invoke(etudiant)
            true
        }
    }

    override fun getItemCount() = etudiants.size
    
    /**
     * Met à jour la liste complète des étudiants.
     * Appelée automatiquement par LiveData Observer.
     */
    fun updateList(newList: List<Etudiant>) {
        etudiants.clear()
        etudiants.addAll(newList)
        notifyDataSetChanged()
    }

    inner class EtudiantViewHolder(private val binding: ItemEtudiantBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(etudiant: Etudiant) {
            binding.textViewMail.text = etudiant.mail
            binding.textViewClasse.text = etudiant.classe
        }
    }
}
