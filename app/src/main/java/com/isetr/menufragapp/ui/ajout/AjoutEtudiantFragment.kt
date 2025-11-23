package com.isetr.menufragapp.ui.ajout

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.isetr.menufragapp.EtudiantApplication
import com.isetr.menufragapp.data.Etudiant
import com.isetr.menufragapp.databinding.FragmentAjoutEtudiantBinding
import com.isetr.menufragapp.viewModel.EtudiantViewModel
import com.isetr.menufragapp.viewModel.EtudiantViewModelFactory

/**
 * Fragment pour ajouter un nouvel étudiant à la base de données.
 * Utilise ViewBinding pour accéder aux vues et ViewModel pour gérer les données.
 */
class AjoutEtudiantFragment : Fragment() {

    private var _binding: FragmentAjoutEtudiantBinding? = null
    private val binding get() = _binding!!
    
    /**
     * ViewModel partagé utilisant ViewModelFactory pour injection du Repository.
     * Même pattern que ListeEtudiantsFragment pour garantir le partage de l'instance.
     */
    private val etudiantViewModel: EtudiantViewModel by activityViewModels {
        val application = requireActivity().application as EtudiantApplication
        val repository = application.repository
        EtudiantViewModelFactory(repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAjoutEtudiantBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Configuration du bouton d'ajout
        binding.boutonAjouter.setOnClickListener {
            ajouterEtudiant()
        }
    }

    /**
     * Ajoute un étudiant à la base de données Room.
     * Validation des champs + insertion via ViewModel.
     */
    private fun ajouterEtudiant() {
        // Récupération des valeurs saisies
        val mail = binding.editTextMail.text.toString().trim()
        val classe = binding.editTextClasse.text.toString().trim()

        // Validation: vérifier que les champs obligatoires sont remplis
        if (mail.isNotBlank() && classe.isNotBlank()) {
            // Création de l'objet Etudiant
            // L'ID est auto-généré par Room (valeur par défaut = 0)
            val nouvelEtudiant = Etudiant(
                id = 0,  // Room générera automatiquement un ID unique
                mail = mail,
                classe = classe
            )

            // Insertion asynchrone via ViewModel (coroutine)
            etudiantViewModel.insertEtudiant(nouvelEtudiant)
            
            // Feedback utilisateur
            Toast.makeText(
                requireContext(),
                "✅ Étudiant ajouté: $mail",
                Toast.LENGTH_SHORT
            ).show()
            
            // Réinitialisation du formulaire
            binding.editTextMail.text?.clear()
            binding.editTextClasse.text?.clear()
            binding.inputLayoutId.error = null
            
            // Mettre le focus sur le premier champ
            binding.editTextMail.requestFocus()
            
        } else {
            // Affichage d'une erreur si les champs sont vides
            Toast.makeText(
                requireContext(),
                "⚠️ Veuillez remplir tous les champs",
                Toast.LENGTH_SHORT
            ).show()
            
            // Indication visuelle de l'erreur
            if (mail.isBlank()) {
                binding.inputLayoutId.error = "Email requis"
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}