package com.isetr.menufragapp

import android.app.Application
import com.isetr.menufragapp.data.EtudiantDatabase
import com.isetr.menufragapp.data.EtudiantRepository

/**
 * Classe Application personnalisée - Point d'entrée de l'application.
 * 
 * RÔLE:
 * - Initialisée UNE SEULE FOIS au démarrage de l'application
 * - Vit pendant toute la durée de vie de l'application
 * - Parfaite pour stocker des instances Singleton (Database, Repository)
 * 
 * AVANTAGES:
 * - Garantit une seule instance de Database et Repository
 * - Évite les fuites mémoire (utilise applicationContext, pas Activity)
 * - Centralise l'initialisation des dépendances
 * - Les Fragments peuvent accéder au Repository facilement
 * 
 * NOTE: Cette classe doit être déclarée dans AndroidManifest.xml
 */
class EtudiantApplication : Application() {

    /**
     * Instance lazy de la base de données Room.
     * lazy: L'objet est créé seulement lors du premier accès (pas au démarrage).
     * Cela améliore les performances de démarrage de l'application.
     * 
     * 'database' est privé car seul le Repository doit y accéder directement.
     */
    private val database by lazy {
        EtudiantDatabase.getDatabase(context = this)
    }

    /**
     * Instance lazy du Repository.
     * Public: accessible par les Fragments pour injection dans ViewModelFactory.
     * 
     * Le Repository utilise le DAO de la base de données.
     */
    val repository by lazy {
        EtudiantRepository(etudiantDao = database.etudiantDao())
    }

    /**
     * Méthode appelée au démarrage de l'application.
     * Vous pouvez initialiser ici des bibliothèques tierces (Timber, Firebase, etc.)
     */
    override fun onCreate() {
        super.onCreate()
        // Initialisation supplémentaire si nécessaire
        // Par exemple: Timber.plant(Timber.DebugTree())
    }
}
