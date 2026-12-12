package com.mozaplayer.app

import android.Manifest
import android.content.ContentUris
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class MainActivity : AppCompatActivity() {

    private val backgroundColor = Color.rgb(17, 17, 17)
    private val cardColor = Color.rgb(29, 29, 29)
    private val blueColor = Color.rgb(57, 123, 255)
    private val whiteColor = Color.WHITE
    private val grayColor = Color.rgb(189, 189, 189)

    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private lateinit var playerView: PlayerView
    private lateinit var player: ExoPlayer

    private var mediaList = mutableListOf<MediaFile>()
    private var currentTab = "audio"

    data class MediaFile(
        val title: String,
        val artist: String,
        val uri: Uri,
        val duration: Long,
        val isVideo: Boolean
    )

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) {
            if (hasMediaPermission()) {
                loadMedia()
            } else {
                Toast.makeText(
                    this,
                    "Autorisation nécessaire pour afficher vos médias.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        player = ExoPlayer.Builder(this).build()

        createInterface()

        if (hasMediaPermission()) {
            loadMedia()
        } else {
            requestMediaPermission()
        }
    }

    private fun createInterface() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(backgroundColor)
            setPadding(dp(16), dp(12), dp(16), dp(8))
        }

        val banner = ImageView(this).apply {
            setImageResource(R.drawable.zamo)
            scaleType = ImageView.ScaleType.CENTER_CROP
            adjustViewBounds = false
            contentDescription = "Image de présentation MoZa Player"
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(150)
            ).apply {
                bottomMargin = dp(12)
            }
        }

        val header = TextView(this).apply {
            text = "MoZa Player"
            textSize = 28f
            setTextColor(blueColor)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(4), 0, dp(4))
            typeface = Typeface.DEFAULT_BOLD
        }

        val subtitle = TextView(this).apply {
            text = "Votre musique. Vos vidéos. Votre liberté."
            textSize = 13f
            setTextColor(grayColor)
            setPadding(0, 0, 0, dp(14))
        }

        playerView = PlayerView(this).apply {
            player = this@MainActivity.player
            useController = true
            setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
            setBackgroundColor(Color.BLACK)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(210)
            )
        }

        val tabs = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(12))
        }

        val audioButton = createButton("MUSIQUES") {
            currentTab = "audio"
            displayMedia()
        }

        val videoButton = createButton("VIDÉOS") {
            currentTab = "video"
            displayMedia()
        }

        tabs.addView(
            audioButton,
            LinearLayout.LayoutParams(0, dp(45), 1f)
        )

        tabs.addView(
            videoButton,
            LinearLayout.LayoutParams(0, dp(45), 1f)
        )

        val scrollView = ScrollView(this).apply {
            isFillViewport = true
        }

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        scrollView.addView(content)

        root.addView(banner)
        root.addView(header)
        root.addView(subtitle)
        root.addView(playerView)
        root.addView(tabs)

        root.addView(
            scrollView,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)
    }

    private fun createButton(
        label: String,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            text = label
            textSize = 12f
            setTextColor(whiteColor)
            setBackgroundColor(blueColor)
            isAllCaps = false
            setOnClickListener { action() }
        }
    }

    private fun hasMediaPermission(): Boolean {
        return requiredPermissions().all {
            ContextCompat.checkSelfPermission(
                this,
                it
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requiredPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= 33) {
            arrayOf(
                Manifest.permission.READ_MEDIA_AUDIO,
                Manifest.permission.READ_MEDIA_VIDEO
            )
        } else {
            arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE
            )
        }
    }

    private fun requestMediaPermission() {
        permissionLauncher.launch(requiredPermissions())
    }

    private fun loadMedia() {
        mediaList.clear()
        loadAudio()
        loadVideos()
        displayMedia()
    }

    private fun loadAudio() {
        val collection =
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION
        )

        val selection =
            "${MediaStore.Audio.Media.IS_MUSIC} != 0"

        readMedia(collection, projection, selection, false)
    }

    private fun loadVideos() {
        val collection =
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.TITLE,
            MediaStore.Video.Media.DURATION
        )

        readMedia(collection, projection, null, true)
    }

    private fun readMedia(
        collection: Uri,
        projection: Array<String>,
        selection: String?,
        isVideo: Boolean
    ) {
        val sortOrder = if (isVideo) {
            "${MediaStore.Video.Media.DATE_ADDED} DESC"
        } else {
            "${MediaStore.Audio.Media.TITLE} ASC"
        }

        try {
            val cursor: Cursor? = contentResolver.query(
                collection,
                projection,
                selection,
                null,
                sortOrder
            )

            cursor?.use {
                val idColumn = it.getColumnIndexOrThrow(
                    MediaStore.MediaColumns._ID
                )

                val titleColumn = it.getColumnIndexOrThrow(
                    MediaStore.MediaColumns.TITLE
                )

                val durationColumn = it.getColumnIndexOrThrow(
                    MediaStore.MediaColumns.DURATION
                )

                val artistColumn = if (!isVideo) {
                    it.getColumnIndex(MediaStore.Audio.Media.ARTIST)
                } else {
                    -1
                }

                while (it.moveToNext()) {
                    val id = it.getLong(idColumn)
                    val title = it.getString(titleColumn) ?: "Sans titre"
                    val duration = it.getLong(durationColumn)

                    val artist = if (artistColumn >= 0) {
                        it.getString(artistColumn) ?: "Artiste inconnu"
                    } else {
                        "Vidéo"
                    }

                    val uri = ContentUris.withAppendedId(
                        collection,
                        id
                    )

                    mediaList.add(
                        MediaFile(
                            title,
                            artist,
                            uri,
                            duration,
                            isVideo
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Erreur lors du chargement des médias.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun displayMedia() {
        content.removeAllViews()

        val filtered = mediaList.filter {
            if (currentTab == "audio") !it.isVideo else it.isVideo
        }

        val title = TextView(this).apply {
            text = if (currentTab == "audio") {
                "Toutes les musiques"
            } else {
                "Toutes les vidéos"
            }
            textSize = 20f
            setTextColor(whiteColor)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(12), 0, dp(12))
        }

        content.addView(title)

        if (filtered.isEmpty()) {
            val empty = TextView(this).apply {
                text = if (hasMediaPermission()) {
                    "Aucun fichier média trouvé sur votre téléphone."
                } else {
                    "Autorisez l'accès à vos médias pour commencer."
                }
                textSize = 14f
                setTextColor(grayColor)
                setPadding(dp(8), dp(20), dp(8), dp(20))
            }

            content.addView(empty)
            return
        }

        filtered.forEach { media ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundColor(cardColor)
                setPadding(dp(12), dp(12), dp(12), dp(12))

                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = dp(8)
                }
            }

            val information = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            val name = TextView(this).apply {
                text = media.title
                textSize = 15f
                setTextColor(whiteColor)
                maxLines = 1
            }

            val details = TextView(this).apply {
                text = if (media.isVideo) {
                    "VIDÉO • ${formatDuration(media.duration)}"
                } else {
                    "${media.artist} • ${formatDuration(media.duration)}"
                }
                textSize = 12f
                setTextColor(grayColor)
                setPadding(0, dp(5), 0, 0)
            }

            val play = TextView(this).apply {
                text = "▶"
                textSize = 23f
                setTextColor(blueColor)
                gravity = Gravity.CENTER
                setPadding(dp(12), 0, dp(4), 0)
            }

            information.addView(name)
            information.addView(details)

            item.addView(information)
            item.addView(play)

            item.setOnClickListener {
                playMedia(media)
            }

            content.addView(item)
        }
    }

    private fun playMedia(media: MediaFile) {
        try {
            val mediaItem = MediaItem.fromUri(media.uri)

            player.setMediaItem(mediaItem)
            player.prepare()
            player.play()

            playerView.visibility = View.VISIBLE

            Toast.makeText(
                this,
                "Lecture : ${media.title}",
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Impossible de lire ce fichier.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun formatDuration(duration: Long): String {
        val totalSeconds = duration / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60

        return String.format("%02d:%02d", minutes, seconds)
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onDestroy() {
        player.release()
        super.onDestroy()
    }
}
