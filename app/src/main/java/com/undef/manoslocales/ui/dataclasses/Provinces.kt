package com.undef.manoslocales.ui.dataclasses

import java.text.Normalizer

// La API GeoRef usa nombres oficiales más largos que los que guarda la app
fun normalizeProvince(name: String) = when {
    name.startsWith("Ciudad Autónoma") -> "CABA"
    name.startsWith("Tierra del Fuego") -> "Tierra del Fuego"
    else -> name
}

// Para comparar provincias sin importar tildes ni mayúsculas
fun String.toSearchKey() = Normalizer.normalize(this, Normalizer.Form.NFD)
    .replace(Regex("\\p{Mn}+"), "")
    .lowercase()
