package com.undef.manoslocales.ui.dataclasses

// Única lista de categorías de la app. Estos son los valores que se guardan en Firestore.
val CATEGORIES = listOf("Tecnología", "Herramientas", "Alimentos", "Textiles", "Artesanías", "Cosmética natural")

// Traduce valores viejos ya guardados (sin tilde o en inglés)
fun normalizeCategory(category: String) = when (category) {
    "Tecnologia", "Technology" -> "Tecnología"
    "Tools" -> "Herramientas"
    "Food" -> "Alimentos"
    "Crafts" -> "Artesanías"
    "Natural cosmetics" -> "Cosmética natural"
    else -> category
}
