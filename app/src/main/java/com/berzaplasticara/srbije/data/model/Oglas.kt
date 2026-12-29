package com.berzaplasticara.srbije.data.model

data class Oglas(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userPhone: String = "",
    val showPhone: Boolean = true,
    val requireLoginForPhone: Boolean = false,
    val isPromoted: Boolean = false, // VIP / Istaknut oglas
    val title: String = "",
    val description: String = "",
    val category: String = "", // Materijali, Reciklaža, Mašine
    val materialType: String = "", // PP, PE, PET, PVC, PS, Ostalo
    val price: String = "", // np. "1000 EUR" ili "Po dogovoru"
    val quantity: String = "", // np. "5 tona", "200 kg"
    val district: String = "", // np. "Južnobački okrug", "Beogradski okrug"
    val location: String = "", // np. "Novi Sad", "Inđija", "Čačak"
    val imageUrls: List<String> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
)
