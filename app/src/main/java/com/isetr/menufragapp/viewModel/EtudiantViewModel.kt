package com.isetr.menufragapp.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isetr.menufragapp.data.Etudiant
import com.isetr.menufragapp.data.EtudiantRepository
import kotlinx.coroutines.launch

/**
 * ViewModel pour gérer l'état et la logique métier des étudiants.
 * 
 * ARCHITECTURE MVVM:
 * - Le ViewModel fait le pont entre l'UI (Fragments) et le Repository
 * - Il expose des LiveData que les Fragments observent
 * - Il lance des coroutines pour les opérations asynchrones
 * - Il survit aux changements de configuration (rotation d'écran)
 * 
 * @param repository Instance du Repository injectée via ViewModelFactory
 */
class EtudiantViewModel(private val repository: EtudiantRepository) : ViewModel() {

    /**
     * LiveData exposée pour observer la liste complète des étudiants.
     * Source: Repository → DAO → Room Database.
     * Les Fragments observent cette LiveData pour afficher la liste.
     */
    val allEtudiants: LiveData<List<Etudiant>> = repository.allEtudiants

    /**
     * LiveData pour stocker les résultats de recherche par classe.
     * MutableLiveData car nous mettons à jour manuellement les résultats.
     */
    private val _etudiantsSearchResults = MutableLiveData<List<Etudiant>>()
    val etudiantsSearchResults: LiveData<List<Etudiant>> = _etudiantsSearchResults

    /**
     * LiveData pour partager l'étudiant sélectionné entre fragments.
     * Utilisé pour la navigation vers le fragment de détails.
     */
    val etudiantSelectionne = MutableLiveData<Etudiant?>()

    /**
     * Insère un nouvel étudiant dans la base de données.
     * viewModelScope: scope de coroutine attaché au cycle de vie du ViewModel.
     * Si le ViewModel est détruit, la coroutine est automatiquement annulée.
     * 
     * @param etudiant L'étudiant à ajouter
     */
    fun insertEtudiant(etudiant: Etudiant) = viewModelScope.launch {
        repository.insert(etudiant)
    }

    /**
     * Supprime un étudiant de la base de données.
     * @param etudiant L'étudiant à supprimer
     */
    fun delete(etudiant: Etudiant) = viewModelScope.launch {
        repository.delete(etudiant)
    }

    /**
     * Met à jour un étudiant existant.
     * @param etudiant L'étudiant avec les nouvelles valeurs
     */
    fun update(etudiant: Etudiant) = viewModelScope.launch {
        repository.update(etudiant)
    }

    /**
     * Supprime tous les étudiants (utile pour les tests).
     */
    fun deleteAll() = viewModelScope.launch {
        repository.deleteAll()
    }

    /**
     * Recherche des étudiants par classe de manière asynchrone.
     * Lance une coroutine pour exécuter la recherche en arrière-plan.
     * Utilise postValue() car nous sommes dans un thread d'arrière-plan.
     * 
     * @param query La requête de recherche (ex: "M1")
     */
    fun setSearchQuery(query: String) {
        viewModelScope.launch {
            // Format LIKE pour SQLite (recherche partielle)
            val searchQuery = "%$query%"
            
            // Appel suspend exécuté dans la coroutine
            val results = repository.searchEtudiants(searchQuery)
            
            // postValue() est thread-safe, setValue() ne l'est pas
            _etudiantsSearchResults.postValue(results)
        }
    }

    /**
     * Sélectionne un étudiant pour affichage dans le fragment de détails.
     * @param etudiant L'étudiant sélectionné
     */
    fun selectionnerEtudiant(etudiant: Etudiant) {
        etudiantSelectionne.value = etudiant
    }
}