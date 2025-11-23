package com.isetr.menufragapp.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.isetr.menufragapp.EtudiantApplication
import com.isetr.menufragapp.R
import com.isetr.menufragapp.data.Etudiant
import com.isetr.menufragapp.databinding.FragmentDetailEtudiantBinding
import com.isetr.menufragapp.viewModel.EtudiantViewModel
import com.isetr.menufragapp.viewModel.EtudiantViewModelFactory

/**
 * Fragment affichant les détails d'un étudiant sélectionné.
 * Permet également de supprimer l'étudiant.
 * (Exercice 1 + Exercice 2)
 */
class DetailEtudiantFragment : Fragment() {

    private var _binding: FragmentDetailEtudiantBinding? = null
    private val binding get() = _binding!!

    private val etudiantViewModel: EtudiantViewModel by activityViewModels {
        val application = requireActivity().application as EtudiantApplication
        EtudiantViewModelFactory(application.repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailEtudiantBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Observer l'étudiant sélectionné
        etudiantViewModel.etudiantSelectionne.observe(viewLifecycleOwner) { etudiant ->
            etudiant?.let {
                afficherDetails(it)
            }
        }

        // Bouton de suppression
        binding.buttonDelete.setOnClickListener {
            etudiantViewModel.etudiantSelectionne.value?.let { etudiant ->
                confirmerSuppression(etudiant)
            }
        }
    }

    /**
     * Affiche les informations de l'étudiant dans l'UI
     */
    private fun afficherDetails(etudiant: Etudiant) {
        binding.apply {
            textDetailMail.text = etudiant.mail
            textDetailClasse.text = etudiant.classe
            textDetailId.text = "ID: ${etudiant.id}"
        }
    }

    /**
     * Confirme la suppression avec un dialogue
     * (Exercice 2)
     */
    private fun confirmerSuppression(etudiant: Etudiant) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Supprimer l'étudiant")
            .setMessage("Voulez-vous vraiment supprimer ${etudiant.mail}?")
            .setPositiveButton("Supprimer") { _, _ ->
                etudiantViewModel.delete(etudiant)
                findNavController().navigateUp() // Retour à la liste
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
