package com.isetr.menufragapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Classe abstraite représentant la base de données Room de l'application.
 * @Database indique les entités (tables) et la version de la base.
 * 
 * Pattern Singleton: Garantit qu'une seule instance de la base de données
 * existe pour toute l'application, évitant les problèmes de concurrence.
 */
@Database(entities = [Etudiant::class], version = 1, exportSchema = false)
abstract class EtudiantDatabase : RoomDatabase() {

    /**
     * Méthode abstraite pour obtenir l'instance du DAO.
     * Room génère automatiquement l'implémentation.
     */
    abstract fun etudiantDao(): EtudiantDao

    companion object {
        /**
         * Instance volatile (Singleton) de la base de données.
         * @Volatile garantit que les modifications sont immédiatement visibles
         * par tous les threads, évitant les problèmes de synchronisation.
         */
        @Volatile
        private var INSTANCE: EtudiantDatabase? = null

        /**
         * Factory Method pour obtenir l'instance unique de la base de données.
         * Utilise le pattern Double-Checked Locking pour garantir thread-safety.
         * 
         * @param context Context de l'application (pas de l'Activity pour éviter les fuites mémoire)
         * @return L'instance unique de EtudiantDatabase
         */
        fun getDatabase(context: Context): EtudiantDatabase {
            // Si l'instance existe déjà, la retourner immédiatement
            return INSTANCE ?: synchronized(this) {
                // Vérification finale à l'intérieur du verrou (Double-Check)
                // pour garantir qu'un seul thread crée la base de données
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    EtudiantDatabase::class.java,
                    "etudiant_database"  // Nom du fichier de base de données SQLite
                )
                    // .fallbackToDestructiveMigration() // Décommenter pour recréer la BD en cas de changement de version
                    .build()
                
                INSTANCE = instance
                instance  // Retourne l'instance créée
            }
        }
    }
}
