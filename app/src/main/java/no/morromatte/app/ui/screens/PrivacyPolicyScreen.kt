package no.morromatte.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.morromatte.app.ui.theme.SkyBlue

@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF3E5F5), Color(0xFFFFF9E6))))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(16.dp))

            // Topplinje
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onBack,
                    shape  = RoundedCornerShape(12.dp)
                ) { Text("← Tilbake") }
                Spacer(Modifier.width(12.dp))
                Text(
                    "Personvern",
                    style      = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color      = SkyBlue
                )
            }

            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PolicySection(
                    emoji = "🔒",
                    title = "MatteMorro samler ingen personopplysninger",
                    body  = "MatteMorro er en lokal matteapp for barn. All data " +
                            "— brukernavn, poeng, fremgang og spillhistorikk — lagres " +
                            "utelukkende på din egen enhet. Ingen informasjon sendes til " +
                            "noen server, og ingen data deles med tredjeparter."
                )

                PolicySection(
                    emoji = "📵",
                    title = "Ingen internettilkobling",
                    body  = "Appen bruker ikke internett. Det finnes ingen " +
                            "analytikk-SDK-er (f.eks. Firebase, Google Analytics), ingen " +
                            "annonsenettverkstilkoblinger og ingen sporingsverktøy av noe " +
                            "slag. Dette er bevisst valgt for å ivareta barns personvern."
                )

                PolicySection(
                    emoji = "👶",
                    title = "Særlig beskyttelse for barn",
                    body  = "Appen er utviklet for barn på 1.–7. trinn. Vi har lagt " +
                            "ekstra vekt på Datatilsynets retningslinjer for tjenester " +
                            "rettet mot barn, og følger prinsippet om at ingen " +
                            "tredjepartssporingsverktøy skal brukes i slike tjenester " +
                            "(jf. Datatilsynet, «Bruk av sporingsverktøy i apper»)."
                )

                PolicySection(
                    emoji = "💾",
                    title = "Hva lagres lokalt?",
                    body  = "Følgende lagres på enheten via Android DataStore:\n\n" +
                            "• Brukerprofil (navn, emoji-avatar, klassetrinn)\n" +
                            "• Spillresultater og poengsummer\n" +
                            "• Pensumfremgang per kapittel\n" +
                            "• Vanskelighetsgrad\n" +
                            "• Feil man har gjort (for «Feiltrening»-modus)\n\n" +
                            "Disse dataene slettes automatisk om du avinstallerer appen, " +
                            "eller manuelt ved å slette brukerprofilen inne i appen."
                )

                PolicySection(
                    emoji = "🔔",
                    title = "Varsler (push-notifikasjoner)",
                    body  = "Appen kan sende daglige påminnelser om å løse " +
                            "matteoppgaven for dagen. Dette er en lokal planlagt " +
                            "varsling — ingen data sendes til eksterne servere. " +
                            "Du kan når som helst slå av varsler i telefonens innstillinger."
                )

                PolicySection(
                    emoji = "⚖️",
                    title = "Rettslig grunnlag (GDPR)",
                    body  = "Siden appen ikke behandler personopplysninger slik GDPR " +
                            "definerer det (ingen data sendes ut av enheten, ingen " +
                            "identifikasjon av enkeltpersoner på tvers av tjenester), " +
                            "kreves det ikke samtykke etter GDPR artikkel 6 eller " +
                            "artikkel 8 (barn). Appen er utformet med " +
                            "«privacy by design» som grunnprinsipp."
                )

                PolicySection(
                    emoji = "📬",
                    title = "Kontakt",
                    body  = "Spørsmål om personvern kan rettes til appens utvikler. " +
                            "Kontaktinformasjon finnes i appbutikken (Google Play / App Store)."
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape    = RoundedCornerShape(16.dp),
                    colors   = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
                ) {
                    Text(
                        "Sist oppdatert: mars 2026\n" +
                        "Versjon: 1.0",
                        modifier = Modifier.padding(16.dp),
                        style    = MaterialTheme.typography.bodyMedium,
                        color    = Color(0xFF555555)
                    )
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun PolicySection(emoji: String, title: String, body: String) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(emoji, fontSize = 22.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    title,
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color      = Color(0xFF1A1A1A)
                )
            }
            Text(
                body,
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF444444)
            )
        }
    }
}
