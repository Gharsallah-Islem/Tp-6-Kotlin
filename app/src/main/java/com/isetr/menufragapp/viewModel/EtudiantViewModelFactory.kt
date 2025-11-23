package com.isetr.menufragapp.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.isetr.menufragapp.data.EtudiantRepository

/**
 * Factory personnalisée pour créer des instances de EtudiantViewModel.
 * 
 * POURQUOI UNE FACTORY ?
 * Par défaut, Android ne peut créer que des ViewModels avec un constructeur vide.
 * Notre EtudiantViewModel nécessite un Repository en paramètre.
 * La Factory permet d'injecter les dépendances dans le constructeur du ViewModel.
 * 
 * PATTERN FACTORY:
 * Cette classe implémente le pattern Factory pour encapsuler la logique
 * de création d'objets complexes (ici: ViewModel avec dépendances).
 * 
 * @param repository Instance du Repository à injecter dans le ViewModel
 */
class EtudiantViewModelFactory(
    private val repository: EtudiantRepository
) : ViewModelProvider.Factory {

    /**
     * Méthode appelée par Android pour créer le ViewModel.
     * 
     * @param modelClass La classe du ViewModel à créer
     * @return Une instance du ViewModel demandé
     * @throws IllegalArgumentException Si le ViewModel demandé n'est pas EtudiantViewModel
     */
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Vérification du type: on s'assure que c'est bien EtudiantViewModel
        if (modelClass.isAssignableFrom(EtudiantViewModel::class.java)) {
            // Création du ViewModel avec injection du Repository
            // Le cast "as T" est nécessaire pour respecter le contrat générique
            return EtudiantViewModel(repository) as T
        }
        
        // Si une classe inconnue est demandée, lever une exception
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
