package com.example.ringtone

import android.content.ContentValues
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.io.File
import java.io.FileOutputStream

class MainActivity : AppCompatActivity() {

    private var mediaPlayer: MediaPlayer? = null

    private val ringtones by lazy {
        listOf(
            Ringtone("Ringtone 1",  R.raw.ringtone1,  "ringtone1.mp3"),
            Ringtone("Ringtone 2",  R.raw.ringtone2,  "ringtone2.mp3"),
            Ringtone("Ringtone 3",  R.raw.ringtone3,  "ringtone3.mp3"),
            Ringtone("Ringtone 4",  R.raw.ringtone4,  "ringtone4.mp3"),
            Ringtone("Ringtone 5",  R.raw.ringtone5,  "ringtone5.mp3"),
            Ringtone("Ringtone 6",  R.raw.ringtone6,  "ringtone6.mp3"),
            Ringtone("Ringtone 7",  R.raw.ringtone7,  "ringtone7.mp3"),
            Ringtone("Ringtone 8",  R.raw.ringtone8,  "ringtone8.mp3"),
            Ringtone("Ringtone 9",  R.raw.ringtone9,  "ringtone9.mp3"),
            Ringtone("Ringtone 10", R.raw.ringtone10, "ringtone10.mp3")
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val rv = findViewById<RecyclerView>(R.id.rvRingtones)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = RingtoneAdapter(
            ringtones,
            onPlay = { reproducir(it) },
            onDownload = { descargar(it) }
        )
    }

    private fun reproducir(r: Ringtone) {
        mediaPlayer?.release()
        mediaPlayer = MediaPlayer.create(this, r.recursoId)
        mediaPlayer?.start()
        Toast.makeText(this, "Reproduciendo ${r.nombre}", Toast.LENGTH_SHORT).show()
    }

    private fun descargar(r: Ringtone) {
        try {
            val entrada = resources.openRawResource(r.recursoId)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val valores = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, r.nombreArchivo)
                    put(MediaStore.Downloads.MIME_TYPE, "audio/mpeg")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = contentResolver
                val uri = resolver.insert(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI, valores
                ) ?: throw Exception("No se pudo crear el archivo")

                resolver.openOutputStream(uri)?.use { salida ->
                    entrada.copyTo(salida)
                }
                valores.clear()
                valores.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, valores, null, null)
            } else {
                val carpeta = Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS
                )
                val archivo = File(carpeta, r.nombreArchivo)
                FileOutputStream(archivo).use { salida -> entrada.copyTo(salida) }
            }

            entrada.close()
            Toast.makeText(this, "${r.nombre} descargado en Downloads", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
