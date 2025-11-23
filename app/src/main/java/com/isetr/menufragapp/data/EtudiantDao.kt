package com.isetr.menufragapp.data

import androidx.lifecycle.LiveData
import androidx.room.*

/**
 * DAO (Data Access Object) - Interface définissant toutes les opérations de base de données.
 * Room génère automatiquement l'implémentation de ces méthodes.
 * Le DAO est le pont entre votre code Kotlin et SQLite.
 */
@Dao
interface EtudiantDao {

    /**
     * Insère un nouvel étudiant dans la base de données.
     * En cas de conflit (même ID), remplace l'entrée existante.
     * @param etudiant L'étudiant à insérer
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(etudiant: Etudiant)

    /**
     * Supprime un étudiant spécifique de la base de données.
     * @param etudiant L'étudiant à supprimer
     */
    @Delete
    suspend fun delete(etudiant: Etudiant)

    /**
     * Met à jour un étudiant existant dans la base de données.
     * @param etudiant L'étudiant avec les nouvelles valeurs
     */
    @Update
    suspend fun update(etudiant: Etudiant)

    /**
     * Récupère TOUS les étudiants, triés par mail (identifiant) en ordre croissant.
     * LiveData permet d'observer les changements en temps réel.
     * Chaque modification de la table déclenche automatiquement une notification.
     * @return LiveData contenant la liste complète des étudiants
     */
    @Query("SELECT * FROM etudiant_table ORDER BY mail ASC")
    fun getAllEtudiants(): LiveData<List<Etudiant>>

    /**
     * Supprime TOUS les étudiants de la base de données.
     * Utile pour les tests ou pour réinitialiser l'application.
     */
    @Query("DELETE FROM etudiant_table")
    suspend fun deleteAll()

    /**
     * Recherche des étudiants par classe.
     * Utilise l'opérateur LIKE pour recherche partielle (insensible à la casse).
     * @param searchQuery La requête de recherche (format: "%text%")
     * @return Liste des étudiants correspondants
     */
    @Query("SELECT * FROM etudiant_table WHERE classe LIKE :searchQuery ORDER BY mail ASC")
    suspend fun searchByClasse(searchQuery: String): List<Etudiant>
}
