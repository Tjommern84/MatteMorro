package no.morromatte.app.model

import androidx.compose.ui.graphics.Color

enum class GameMode(
    val displayName: String,
    val shortDesc: String,
    val emoji: String,
    val colorHex: Long
) {
    CLASSIC("Klassisk", "10 oppgaver, eget tempo", "📚", 0xFF66BB6A),
    TIMES_TABLE("Gangetabell", "Mestre tabellene én for én", "✖️", 0xFFAB47BC),
    LIGHTNING("Lynrunde", "20 oppgaver på 60 sekunder", "⚡", 0xFFFFD600),
    SURVIVAL("Overlevelse", "3 liv — ikke gjør feil!", "❤️", 0xFFEF5350),
    COUNTDOWN("Nedtelling", "10 sekunder per oppgave", "⏱️", 0xFFFF7043),
    MISTAKE_TRAINING("Feiltrening", "Øv på det du sliter med", "🎯", 0xFF29B6F6),
    DUEL("2-spiller duell", "Utfordre en venn på nettbrettet", "⚔️", 0xFFEC407A),
    DAILY("Dagsutfordring", "Ny utfordring hver dag", "🌟", 0xFF26C6DA),
    CURRICULUM("Pensum", "Gå gjennom mattepensum trinn for trinn", "📖", 0xFF5C6BC0);

    val color: Color get() = Color(colorHex)
}
