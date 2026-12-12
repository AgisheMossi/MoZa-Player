package com.mozaplayer.app

import android.Manifest
import android.content.ComponentName
import android.content.ContentUris
import android.content.pm.PackageManager
import android.database.Cursor
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.media3.ui.PlayerView
import com.google.common.util.concurrent.ListenableFuture

class MainActivity : AppCompatActivity() {

    private val backgroundColor = Color.rgb(17, 17, 17)
    private val cardColor = Color.rgb(29, 29, 29)
    private val blueColor = Color.rgb(57, 123, 255)
    private val whiteColor = Color.WHITE
    private val grayColor = Color.rgb(189, 189, 189)

    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private lateinit var playerView: PlayerView
    private lateinit var searchInput: EditText
    private lateinit var sectionTitle: TextView
    private lateinit var countText: TextView

    private lateinit var miniPlayer: LinearLayout
    private lateinit var miniArtwork: ImageView
    private lateinit var miniTitle: TextView
    private lateinit var miniSubtitle: TextView
    private lateinit var miniPlayButton: TextView

    private var mediaController: MediaController? = null
    private var controllerFuture: ListenableFuture<MediaController>? = null

    private val mediaList = mutableListOf<MediaFile>()

    private var currentTab = "audio"
    private var searchQuery = ""

    data class MediaFile(
        val title: String,
        val artist: String,
        val uri: Uri,
        val duration: Long,
        val isVideo: Boolean,
        val isMusicVideo: Boolean = false,
        val path: String = ""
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
                    "Autorisation nécessaire pour accéder à vos médias.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createInterface()
        connectPlaybackService()

        if (hasMediaPermission()) {
            loadMedia()
        } else {
            requestMediaPermission()
        }
    }

    private fun connectPlaybackService() {
        val sessionToken = SessionToken(
            this,
            ComponentName(this, PlaybackService::class.java)
        )

        val future = MediaController.Builder(
            this,
            sessionToken
        ).buildAsync()

        controllerFuture = future

        future.addListener(
            {
                if (isFinishing || isDestroyed) {
                    return@addListener
                }

                try {
                    mediaController = future.get()
                    playerView.player = mediaController
                    updateMiniPlayer()
                } catch (e: Exception) {
                    Toast.makeText(
                        this,
                        "Impossible de connecter le lecteur multimédia.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            },
            ContextCompat.getMainExecutor(this)
        )
    }

    private fun createInterface() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(backgroundColor)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(14), dp(18), dp(12))
        }

        val logo = ImageView(this).apply {
            setImageResource(R.drawable.player)
            scaleType = ImageView.ScaleType.CENTER_CROP
            layoutParams = LinearLayout.LayoutParams(
                dp(46),
                dp(46)
            )
        }

        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
        }

        val appName = TextView(this).apply {
            text = "MoZa Player"
            textSize = 22f
            setTextColor(whiteColor)
            typeface = Typeface.DEFAULT_BOLD
        }

        val slogan = TextView(this).apply {
            text = "Votre univers multimédia"
            textSize = 11f
            setTextColor(grayColor)
        }

        brand.addView(appName)
        brand.addView(slogan)
        header.addView(logo)
        header.addView(brand)

        val banner = ImageView(this).apply {
            setImageResource(R.drawable.zamo)
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = "Présentation de MoZa Player"
            background = roundedBackground(cardColor, 16)
            clipToOutline = true
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(105)
            ).apply {
                setMargins(dp(16), dp(4), dp(16), dp(14))
            }
        }

        searchInput = EditText(this).apply {
            hint = "Rechercher une musique ou vidéo..."
            setHintTextColor(grayColor)
            setTextColor(whiteColor)
            textSize = 14f
            setSingleLine(true)
            inputType = android.text.InputType.TYPE_CLASS_TEXT
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            background = roundedBackground(cardColor, 14)
            setPadding(dp(16), 0, dp(16), 0)

            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    searchQuery = s?.toString()?.trim() ?: ""
                    displayMedia()
                }

                override fun afterTextChanged(s: Editable?) {}
            })
        }

        val searchContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), 0, dp(16), dp(12))
        }

        val searchIcon = TextView(this).apply {
            text = "⌕"
            textSize = 27f
            setTextColor(blueColor)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                dp(38),
                dp(50)
            )
        }

        searchContainer.addView(searchIcon)
        searchContainer.addView(
            searchInput,
            LinearLayout.LayoutParams(
                0,
                dp(50),
                1f
            )
        )

        playerView = PlayerView(this).apply {
            useController = true
            setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
            setBackgroundColor(Color.BLACK)
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(210)
            ).apply {
                setMargins(dp(16), 0, dp(16), dp(12))
            }
        }

        val navigation = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(12), dp(4), dp(12), dp(12))
        }

        val musicTab = createNavigationButton(
            "♫",
            "Musiques",
            "audio"
        )

        val videoTab = createNavigationButton(
            "▣",
            "Vidéos",
            "video"
        )

        navigation.addView(
            musicTab,
            LinearLayout.LayoutParams(0, dp(58), 1f)
        )

        navigation.addView(
            videoTab,
            LinearLayout.LayoutParams(0, dp(58), 1f)
        )

        val sectionHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(12), dp(18), dp(10))
        }

        sectionTitle = TextView(this).apply {
            textSize = 19f
            setTextColor(whiteColor)
            typeface = Typeface.DEFAULT_BOLD
        }

        countText = TextView(this).apply {
            textSize = 12f
            setTextColor(grayColor)
            gravity = Gravity.CENTER_VERTICAL
        }

        sectionHeader.addView(
            sectionTitle,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        sectionHeader.addView(countText)

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), 0, dp(16), dp(16))
        }

        val scrollView = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
        }

        scrollView.addView(content)

        createMiniPlayer()

        root.addView(header)
        root.addView(banner)
        root.addView(searchContainer)
        root.addView(playerView)
        root.addView(navigation)
        root.addView(sectionHeader)

        root.addView(
            scrollView,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        root.addView(miniPlayer)

        setContentView(root)
        updateNavigation()
    }

    private fun createMiniPlayer() {
        miniPlayer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBackground(cardColor, 14)
            setPadding(dp(12), dp(9), dp(12), dp(9))
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(72)
            ).apply {
                setMargins(dp(12), dp(6), dp(12), dp(8))
            }
        }

        miniArtwork = ImageView(this).apply {
            setImageResource(R.drawable.player)
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = roundedBackground(backgroundColor, 9)
            clipToOutline = true
            layoutParams = LinearLayout.LayoutParams(
                dp(48),
                dp(48)
            )
        }

        val information = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), 0, dp(6), 0)
            layoutParams = LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.MATCH_PARENT,
                1f
            )
        }

        miniTitle = TextView(this).apply {
            text = "MoZa Player"
            textSize = 13f
            setTextColor(whiteColor)
            typeface = Typeface.DEFAULT_BOLD
            maxLines = 1
        }

        miniSubtitle = TextView(this).apply {
            text = "Prêt à écouter"
            textSize = 11f
            setTextColor(grayColor)
            maxLines = 1
        }

        information.addView(miniTitle)
        information.addView(miniSubtitle)

        miniPlayButton = TextView(this).apply {
            text = "▶"
            textSize = 23f
            setTextColor(blueColor)
            gravity = Gravity.CENTER
            setPadding(dp(10), 0, dp(5), 0)

            setOnClickListener {
                mediaController?.let { controller ->
                    if (controller.isPlaying) {
                        controller.pause()
                    } else {
                        controller.play()
                    }
                    updateMiniPlayer()
                }
            }
        }

        miniArtwork.setOnClickListener {
            playerView.visibility = View.VISIBLE
        }

        miniPlayer.addView(miniArtwork)
        miniPlayer.addView(information)
        miniPlayer.addView(miniPlayButton)
    }

    private fun updateMiniPlayer() {
        val controller = mediaController ?: return
        val currentItem = controller.currentMediaItem

        if (currentItem == null) {
            miniPlayer.visibility = View.GONE
            return
        }

        miniPlayer.visibility = View.VISIBLE

        miniTitle.text = currentItem.mediaMetadata.title
            ?: "Lecture en cours"

        miniSubtitle.text = currentItem.mediaMetadata.artist
            ?: "MoZa Player"

        miniPlayButton.text =
            if (controller.isPlaying) "Ⅱ" else "▶"
    }

    private fun createNavigationButton(
        symbol: String,
        label: String,
        tab: String
    ): LinearLayout {

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = roundedBackground(cardColor, 12)
            setPadding(dp(8), dp(6), dp(8), dp(6))

            val icon = TextView(this@MainActivity).apply {
                text = symbol
                textSize = 21f
                setTextColor(blueColor)
                gravity = Gravity.CENTER
            }

            val text = TextView(this@MainActivity).apply {
                text = label
                textSize = 12f
                setTextColor(whiteColor)
                gravity = Gravity.CENTER
            }

            addView(icon)
            addView(text)

            setOnClickListener {
                currentTab = tab
                updateNavigation()
                displayMedia()
            }
        }
    }

    private fun updateNavigation() {
        // Les deux catégories sont Musiques et Vidéos.
    }

    private fun roundedBackground(
        color: Int,
        radius: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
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
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION,
            MediaStore.MediaColumns.DATA
        )

        val selection =
            "${MediaStore.Audio.Media.IS_MUSIC} != 0"

        readMedia(collection, projection, selection, false)
    }

    private fun loadVideos() {
        val collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.TITLE,
            MediaStore.Video.Media.DURATION,
            MediaStore.MediaColumns.DATA
        )

        readMedia(collection, projection, null, true)
    }

    private fun isMusicVideo(title: String, path: String): Boolean {
        val value = "$title $path".lowercase()

        val indicators = listOf(
            "clip",
            "clips",
            "music video",
            "musicvideo",
            "official video",
            "officialvideo",
            "vevo",
            "lyric video",
            "lyricvideo",
            "visualizer",
            "performance video",
            "concert video"
        )

        return indicators.any { value.contains(it) }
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

                val pathColumn = it.getColumnIndex(
                    MediaStore.MediaColumns.DATA
                )

                while (it.moveToNext()) {
                    val id = it.getLong(idColumn)
                    val title = it.getString(titleColumn) ?: "Sans titre"
                    val duration = it.getLong(durationColumn)

                    val artist = if (artistColumn >= 0) {
                        it.getString(artistColumn) ?: "Artiste inconnu"
                    } else {
                        "Vidéo"
                    }

                    val path = if (pathColumn >= 0) {
                        it.getString(pathColumn) ?: ""
                    } else {
                        ""
                    }

                    val uri = ContentUris.withAppendedId(
                        collection,
                        id
                    )

                    val musicVideo = isVideo &&
                        isMusicVideo(title, path)

                    mediaList.add(
                        MediaFile(
                            title = title,
                            artist = artist,
                            uri = uri,
                            duration = duration,
                            isVideo = isVideo,
                            isMusicVideo = musicVideo,
                            path = path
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

    private fun getAudioArtwork(uri: Uri): android.graphics.Bitmap? {
        val retriever = MediaMetadataRetriever()

        return try {
            retriever.setDataSource(this, uri)
            val artwork = retriever.embeddedPicture
            if (artwork != null) {
                BitmapFactory.decodeByteArray(
                    artwork,
                    0,
                    artwork.size
                )
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun displayMedia() {
        content.removeAllViews()

        val filtered = mediaList.filter { media ->

            val correctType = if (currentTab == "audio") {
                !media.isVideo || media.isMusicVideo
            } else {
                media.isVideo
            }

            val matchesSearch =
                media.title.contains(searchQuery, ignoreCase = true) ||
                media.artist.contains(searchQuery, ignoreCase = true) ||
                media.path.contains(searchQuery, ignoreCase = true)

            correctType && matchesSearch
        }

        sectionTitle.text = if (currentTab == "audio") {
            "Toutes les musiques"
        } else {
            "Toutes les vidéos"
        }

        countText.text = "${filtered.size} fichier(s)"

        if (filtered.isEmpty()) {
            val empty = TextView(this).apply {
                text = when {
                    !hasMediaPermission() ->
                        "Autorisez l'accès à vos médias pour commencer."

                    searchQuery.isNotEmpty() ->
                        "Aucun résultat pour \"$searchQuery\"."

                    else ->
                        "Aucun fichier média trouvé sur votre téléphone."
                }

                textSize = 14f
                setTextColor(grayColor)
                gravity = Gravity.CENTER
                setPadding(dp(12), dp(35), dp(12), dp(35))
            }

            content.addView(empty)
            return
        }

        filtered.forEach { media ->

            val item = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = roundedBackground(cardColor, 14)
                setPadding(dp(12), dp(12), dp(12), dp(12))

                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = dp(9)
                }
            }

            val cover = ImageView(this).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                background = roundedBackground(
                    Color.rgb(38, 48, 68),
                    12
                )
                clipToOutline = true
                layoutParams = LinearLayout.LayoutParams(
                    dp(52),
                    dp(52)
                )

                if (!media.isVideo) {
                    val artwork = getAudioArtwork(media.uri)
                    if (artwork != null) {
                        setImageBitmap(artwork)
                    } else {
                        setImageResource(R.drawable.player)
                    }
                } else {
                    setImageResource(R.drawable.player)
                }
            }

            val information = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), 0, dp(8), 0)
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            val name = TextView(this).apply {
                text = media.title
                textSize = 14f
                setTextColor(whiteColor)
                typeface = Typeface.DEFAULT_BOLD
                maxLines = 1
            }

            val details = TextView(this).apply {
                text = if (media.isVideo) {
                    if (media.isMusicVideo) {
                        "CLIP MUSICAL • ${formatDuration(media.duration)}"
                    } else {
                        "VIDÉO • ${formatDuration(media.duration)}"
                    }
                } else {
                    "${media.artist} • ${formatDuration(media.duration)}"
                }

                textSize = 11f
                setTextColor(grayColor)
                setPadding(0, dp(5), 0, 0)
                maxLines = 1
            }

            val play = TextView(this).apply {
                text = "▶"
                textSize = 20f
                setTextColor(blueColor)
                gravity = Gravity.CENTER
                setPadding(dp(8), 0, dp(4), 0)
            }

            information.addView(name)
            information.addView(details)

            item.addView(cover)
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
            val controller = mediaController

            if (controller == null) {
                Toast.makeText(
                    this,
                    "Le lecteur est encore en cours de connexion.",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            val mediaItem = MediaItem.Builder()
                .setUri(media.uri)
                .setMediaMetadata(
                    androidx.media3.common.MediaMetadata.Builder()
                        .setTitle(media.title)
                        .setArtist(media.artist)
                        .build()
                )
                .build()

            controller.setMediaItem(mediaItem)
            controller.prepare()
            controller.play()

            if (media.isVideo) {
                playerView.visibility = View.VISIBLE
                miniPlayer.visibility = View.GONE
            } else {
                playerView.visibility = View.GONE
                miniPlayer.visibility = View.VISIBLE

                val artwork = getAudioArtwork(media.uri)
                if (artwork != null) {
                    miniArtwork.setImageBitmap(artwork)
                } else {
                    miniArtwork.setImageResource(R.drawable.player)
                }

                miniTitle.text = media.title
                miniSubtitle.text = media.artist
                miniPlayButton.text = "Ⅱ"
            }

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
        playerView.player = null

        controllerFuture?.let {
            MediaController.releaseFuture(it)
        }

        controllerFuture = null
        mediaController = null

        super.onDestroy()
    }
}
