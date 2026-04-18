package no.morromatte.app.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.sin

/**
 * Enkel lydgenerator basert på AudioTrack.
 * Ingen lydfiler nødvendig – genererer sinusbølger programmatisk.
 */
object SoundManager {

    private val audioAttrs = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    /** Korrekt svar – stigende dur-arpeggio C5→E5→G5 */
    fun playCorrect() = playAsync {
        note(523, 80); gap(15)
        note(659, 80); gap(15)
        note(784, 120)
    }

    /** Feil svar – kort fallende tone */
    fun playWrong() = playAsync {
        note(330, 80); gap(10)
        note(250, 180, 0.35f)
    }

    /** 3 stjerner / feiring – dur-arpeggio + oktav C5→E5→G5→C6 */
    fun playCelebration() = playAsync {
        note(523, 90); gap(20)
        note(659, 90); gap(20)
        note(784, 90); gap(20)
        note(1047, 300)
    }

    // ── Internals ──────────────────────────────────────────────────────────────

    private fun playAsync(block: () -> Unit) {
        Thread(block).apply { isDaemon = true }.start()
    }

    private fun gap(ms: Long) = Thread.sleep(ms)

    private fun note(hz: Int, durationMs: Int, vol: Float = 0.5f) {
        val sampleRate = 22050
        val n = sampleRate * durationMs / 1000
        if (n <= 0) return

        val pcm = ShortArray(n) { i ->
            // Short attack + release envelope to avoid clicks
            val env = when {
                i < 150       -> i / 150f
                i > n - 300   -> (n - i) / 300f
                else          -> 1f
            }.coerceIn(0f, 1f)
            (sin(2.0 * PI * hz * i / sampleRate) * Short.MAX_VALUE * vol * env)
                .toInt().toShort()
        }

        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(pcm.size * 2)

        val track = AudioTrack.Builder()
            .setAudioAttributes(audioAttrs)
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(pcm, 0, pcm.size)
        track.play()
        Thread.sleep(durationMs.toLong() + 40L)
        track.stop()
        track.release()
    }
}
