package com.isetr.menufragapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entité Room représentant la table 'etudiant_table' dans SQLite.
 * @Entity indique que cette classe est une table dans la base de données.
 * Chaque propriété devient une colonne de la table.
 */
@Entity(tableName = "etudiant_table")
data class Etudiant(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,           // Clé primaire auto-générée par Room
    val mail: String,          // Email de l'étudiant (anciennement 'identifiant')
    val classe: String         // Classe de l'étudiant (ex: "M1 Info")
)