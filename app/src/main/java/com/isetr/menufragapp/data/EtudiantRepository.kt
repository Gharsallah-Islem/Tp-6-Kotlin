package com.isetr.menufragapp.data

import androidx.lifecycle.LiveData

/**
 * Repository - Couche d'abstraction entre le ViewModel et la source de données.
 * Centralise la logique métier et fournit une API propre pour accéder aux données.
 * 
 * Le Repository utilise le DAO pour accéder à Room Database.
 * Dans une application plus complexe, il pourrait également gérer:
 * - Cache en mémoire
 * - Appels réseau (API REST)
 * - Stratégies de synchronisation
 * 
 * @param etudiantDao Instance du DAO injectée par la classe Application
 */
class EtudiantRepository(private val etudiantDao: EtudiantDao) {

    /**
     * LiveData exposée publiquement pour observer la liste complète des étudiants.
     * Le ViewModel observera cette LiveData pour mettre à jour l'UI automatiquement.
     * 
     * Room gère automatiquement les mises à jour:
     * INSERT/UPDATE/DELETE → Room notifie LiveData → ViewModel notifie Fragment → UI se rafraîchit
     */
    val allEtudiants: LiveData<List<Etudiant>> = etudiantDao.getAllEtudiants()

    /**
     * Insère un nouvel étudiant dans la base de données.
     * Fonction suspend: doit être appelée depuis une coroutine (viewModelScope).
     * Room exécute automatiquement cette opération sur un thread d'arrière-plan.
     * 
     * @param etudiant L'étudiant à insérer
     */
    suspend fun insert(etudiant: Etudiant) {
        etudiantDao.insert(etudiant)
    }

    /**
     * Supprime un étudiant de la base de données.
     * @param etudiant L'étudiant à supprimer
     */
    suspend fun delete(etudiant: Etudiant) {
        etudiantDao.delete(etudiant)
    }

    /**
     * Met à jour un étudiant existant.
     * @param etudiant L'étudiant avec les nouvelles valeurs
     */
    suspend fun update(etudiant: Etudiant) {
        etudiantDao.update(etudiant)
    }

    /**
     * Supprime tous les étudiants (utile pour les tests).
     */
    suspend fun deleteAll() {
        etudiantDao.deleteAll()
    }

    /**
     * Recherche des étudiants par classe.
     * Retourne une List (pas LiveData) car c'est une recherche ponctuelle.
     * 
     * @param searchQuery La requête de recherche (ex: "%M1%")
     * @return Liste des étudiants correspondants
     */
    suspend fun searchEtudiants(searchQuery: String): List<Etudiant> {
        return etudiantDao.searchByClasse(searchQuery)
    }
}
