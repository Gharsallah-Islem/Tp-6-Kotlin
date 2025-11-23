package com.isetr.menufragapp.ui.liste

import android.os.Bundle
import android.view.*
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.isetr.menufragapp.EtudiantApplication
import com.isetr.menufragapp.R
import com.isetr.menufragapp.data.Etudiant
import com.isetr.menufragapp.databinding.FragmentListeEtudiantsBinding
import com.isetr.menufragapp.viewModel.EtudiantViewModel
import com.isetr.menufragapp.viewModel.EtudiantViewModelFactory

/**
 * Fragment affichant la liste complète des étudiants.
 * Architecture MVVM: observe le ViewModel pour mettre à jour l'UI automatiquement.
 * Exercice 4: Implémente la recherche par classe avec SearchView.
 */
class ListeEtudiantsFragment : Fragment() {
    
    private var _binding: FragmentListeEtudiantsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var etudiantAdapter: EtudiantAdapter
    private var isSearching = false  // Track si on affiche les résultats de recherche
    
    private val etudiantViewModel: EtudiantViewModel by activityViewModels {
        val application = requireActivity().application as EtudiantApplication
        val repository = application.repository
        EtudiantViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Menu is now handled in onViewCreated with MenuProvider
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListeEtudiantsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        fillRecyclerView()
        
        // Observation de la liste complète
        etudiantViewModel.allEtudiants.observe(viewLifecycleOwner) { nouvelleListe ->
            if (!isSearching) {
                etudiantAdapter.updateList(nouvelleListe)
            }
        }
        
        // Exercice 4: Observation des résultats de recherche
        etudiantViewModel.etudiantsSearchResults.observe(viewLifecycleOwner) { resultats ->
            if (isSearching) {
                etudiantAdapter.updateList(resultats)
                
                // Feedback utilisateur
                if (resultats.isEmpty()) {
                    Toast.makeText(
                        requireContext(),
                        "Aucun étudiant trouvé",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        // Activer le menu pour SearchView (Exercice 4)
        requireActivity().addMenuProvider(object : MenuProvider {
            /**
             * Exercice 4: Configure le menu avec SearchView
             */
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.main, menu)

                // Récupérer l'item search
                val searchItem = menu.findItem(R.id.action_search)
                val searchView = searchItem?.actionView as? SearchView

                searchView?.apply {
                    queryHint = "Rechercher par classe (ex: M1)"

                    // Listener pour les changements de texte
                    setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                        override fun onQueryTextSubmit(query: String?): Boolean {
                            // Optionnel: recherche lors de la validation
                            return false
                        }

                        override fun onQueryTextChange(newText: String?): Boolean {
                            // Recherche en temps réel
                            if (newText.isNullOrBlank()) {
                                // Texte vide: afficher la liste complète
                                isSearching = false
                                etudiantViewModel.allEtudiants.value?.let {
                                    etudiantAdapter.updateList(it)
                                }
                            } else {
                                // Lancer la recherche
                                isSearching = true
                                etudiantViewModel.setSearchQuery(newText)
                            }
                            return true
                        }
                    })

                    // Listener pour la fermeture du SearchView
                    setOnCloseListener {
                        isSearching = false
                        etudiantViewModel.allEtudiants.value?.let {
                            etudiantAdapter.updateList(it)
                        }
                        false
                    }
                }
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return false
            }
        }, viewLifecycleOwner)
    }

    private fun fillRecyclerView() {
        val recyclerView: RecyclerView = binding.recyclerViewEtudiants
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.setHasFixedSize(true)
        
        etudiantAdapter = EtudiantAdapter(
            etudiants = mutableListOf(),
            onItemClicked = { etudiant ->
                Toast.makeText(
                    requireContext(),
                    "Étudiant sélectionné: ${etudiant.mail}",
                    Toast.LENGTH_SHORT
                ).show()
                
                etudiantViewModel.selectionnerEtudiant(etudiant)
                
                // Exercice 1: Navigation vers détails
                findNavController().navigate(R.id.action_nav_liste_to_nav_detail)
            },
            onItemLongClicked = { etudiant ->
                // Exercice 2: Suppression par clic long
                confirmerSuppression(etudiant)
            },
            onItemUpdate = { etudiant ->
                // Exercice 3: Mise à jour via dialog
                afficherDialogUpdate(etudiant)
            }
        )
        
        recyclerView.adapter = etudiantAdapter
    }

    /**
     * Exercice 2: Confirme la suppression d'un étudiant
     */
    private fun confirmerSuppression(etudiant: Etudiant) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Supprimer l'étudiant")
            .setMessage("Voulez-vous vraiment supprimer ${etudiant.mail}?")
            .setPositiveButton("Supprimer") { _, _ ->
                etudiantViewModel.delete(etudiant)
                Toast.makeText(
                    requireContext(),
                    "✓ Étudiant supprimé",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("Annuler", null)
            .setIcon(android.R.drawable.ic_menu_delete)
            .show()
    }

    /**
     * Exercice 3: Affiche un dialog pour modifier l'étudiant
     */
    private fun afficherDialogUpdate(etudiant: Etudiant) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_edit_details, null)
        
        val editMail = dialogView.findViewById<EditText>(R.id.edit_dialog_mail)
        val editClasse = dialogView.findViewById<EditText>(R.id.edit_dialog_classe)
        
        editMail.setText(etudiant.mail)
        editClasse.setText(etudiant.classe)
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Modifier l'étudiant")
            .setView(dialogView)
            .setPositiveButton("Sauvegarder") { _, _ ->
                val nouveauMail = editMail.text.toString().trim()
                val nouvelleClasse = editClasse.text.toString().trim()
                
                if (nouveauMail.isNotBlank() && nouvelleClasse.isNotBlank()) {
                    val etudiantModifie = etudiant.copy(
                        mail = nouveauMail,
                        classe = nouvelleClasse
                    )
                    etudiantViewModel.update(etudiantModifie)
                    Toast.makeText(
                        requireContext(),
                        "✓ Étudiant mis à jour",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Annuler", null)
            .setIcon(android.R.drawable.ic_menu_edit)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
