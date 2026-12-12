package com.marriott.components.media

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.os.Parcelable
import android.util.AttributeSet
import android.widget.ImageView
import androidx.annotation.CallSuper
import androidx.core.view.doOnLayout
import androidx.databinding.BindingAdapter
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.C.TRACK_TYPE_AUDIO
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.FileDataSource
import androidx.media3.datasource.cache.Cache
import androidx.media3.datasource.cache.CacheDataSink
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.ui.PlayerView
import androidx.media3.ui.PlayerView.ControllerVisibilityListener
import com.marriott.components.R
import com.marriott.components.view_extensions.getCaptionPreferences
import com.marriott.components.view_extensions.isAudioDescriptionsEnabled
import com.marriott.components.view_extensions.reduceMotionEnabled
import kotlinx.parcelize.Parcelize
import java.io.File
import java.util.Locale
import kotlin.math.abs

/**
 * Implementation of ExoPlayerView but one that is lifecycle aware so that it will
 * pause and restart content based on the lifecycle of the view itself.
 *
 * Bonvoy specific documentation can be found here: https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/450300036/Android+Video+Player
 */
@SuppressLint(
    "UnsafeOptInUsageError"
) //required for restoration of user overrides. Worst case scenario those overrides are not preserved on UI destroy.
class MRTMediaPlayer @JvmOverloads constructor(
        context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PlayerView(context, attrs, defStyleAttr), LifecycleEventObserver, Player.Listener {

    private val MAX_VIDEO_CACHE_SIZE_IN_BYTES = 25L * 1024L * 1024L // 25MB
    private var currentLifecycle: Lifecycle.State = Lifecycle.State.INITIALIZED
    private var stateSaver: MediaStateSaver? = null
    private var mediaItemIndex = 0
    private var playbackPosition = 0L
    private var userOverrides: Collection<TrackSelectionOverride>? = null
    private var mediaType = MimeTypes.APPLICATION_MPD
    private var customCacheKey: String? = null
    private var volume: Float = 1F

    /**
     * The media content to be played. Provided via a list of URIs to local or remote content.
     */
    var mediaContent: List<String> = emptyList()
        private set

    /**
     * A listener to that can be set to report back when the video is ready, playing, buffering, etc.
     */
    var playBackListener: ((playbackState: Int) -> Unit)? = null

    /**
     * Sets a callback that will receive updates on audio state: No_Audio, Audio_Playing, Audio_Muted
     */
    var audioCallback: ((AudioState) -> Unit)? = null

    /**
     * Sets a callback that will receive simple updates on if the player is Initial_Load, Ready_To_Play, Playing
     */
    var mediaPlayerCallback: ((PlaybackState) -> Unit)? = null

    /**
     * Used to indicate that the video should auto play as soon as it is ready
     *
     * Defaults to true.
     **/
    var playWhenReady = true
        set(value) {
            player?.playWhenReady = value
            player?.playbackState
            field = value
        }

    /**
     * Used to indicate whether the video player should be destroyed during the onPause.
     * Set to true when using in a RecyclerView
     *
     * Defaults to true.
     **/
    var destroyOnPause = true

    /**
     * Used to indicate whether the video should loop on repeat or stop after first play. Defaults to
     * true to indicate to loop the video.
     */
    var loopVideo = true

    /**
     * Used to indicate whether we would like to display quick mute and unmute options.
     */
    var showMute = true

    init {
        setupAttributes(attrs)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        awaitLifecycleOwner()
    }

    private fun setupAttributes(attrs: AttributeSet?) {
        attrs?.let {
            val typedArray = context.theme.obtainStyledAttributes(
                    attrs,
                R.styleable.MRTMediaPlayer,
                0,
                0
            )

            playWhenReady = typedArray.getBoolean(R.styleable.MRTMediaPlayer_auto_play, true) && !context.reduceMotionEnabled()
            destroyOnPause = typedArray.getBoolean(R.styleable.MRTMediaPlayer_destroy_on_pause, true)
            loopVideo = typedArray.getBoolean(R.styleable.MRTMediaPlayer_loop_video, true)
            showMute = typedArray.getBoolean(R.styleable.MRTMediaPlayer_show_mute_button, true)
            val autoPlayAudio = typedArray.getBoolean(R.styleable.MRTMediaPlayer_auto_play_audio, true)
            if (autoPlayAudio) {
                volume = 1F
            } else {
                volume = 0F
            }
        }
    }

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        currentLifecycle = event.targetState
        when (event) {
            Lifecycle.Event.ON_RESUME -> initializePlayer()
            Lifecycle.Event.ON_PAUSE -> {
                if (destroyOnPause) {
                    tearDownPlayer()
                }
            }

            Lifecycle.Event.ON_STOP,
            Lifecycle.Event.ON_DESTROY -> tearDownPlayer()

            else -> {
                //unused
            }
        }
    }

    override fun onPlaybackStateChanged(playbackState: Int) {
        super.onPlaybackStateChanged(playbackState)
        playBackListener?.invoke(playbackState)
        if (playbackState == Player.STATE_READY) {
            setupVolumeButton()
        }
    }

    override fun onRenderedFirstFrame() {
        super.onRenderedFirstFrame()
        mediaPlayerCallback?.invoke(PlaybackState.Ready_To_Play)
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        super.onIsPlayingChanged(isPlaying)
        findViewById<ImageView>(androidx.media3.ui.R.id.exo_shuffle)?.let { muteView ->
            updateVolumeView(muteView, volume == 0F)
        }
        if (isPlaying) {
            mediaPlayerCallback?.invoke(PlaybackState.Playing)
        } else {
            mediaPlayerCallback?.invoke(PlaybackState.Ready_To_Play)
        }
    }

    override fun onPlayerError(error: PlaybackException) {
        super.onPlayerError(error)
        mediaPlayerCallback?.invoke(PlaybackState.Playback_Error)
    }

    override fun onVolumeChanged(volume: Float) {
        super.onVolumeChanged(volume)
        val newState = if (volume > 0) {
            AudioState.AUDIO_PLAYING
        } else {
            AudioState.AUDIO_MUTED
        }

        audioCallback?.invoke(newState)
    }

    private fun awaitLifecycleOwner() {
        findViewTreeLifecycleOwner()?.lifecycle?.addObserver(this) ?: kotlin.run {
            doOnLayout {
                // ensure view is laid out first so view tree will be populated
                findViewTreeLifecycleOwner()?.lifecycle?.addObserver(this)
            }
        }
    }

    private var cacheObject: Cache? = null

    private fun getCache(): Cache? {
        if (cacheObject != null) {
            return cacheObject
        }

        val downloadContentDirectory =
                File(context.getExternalFilesDir(null), "media_cache_downloads")
        cacheObject = if (SimpleCache.isCacheFolderLocked(downloadContentDirectory)) {
            //Shouldn't happen, but if for some reason the cache isn't released we just want to ignore it.
            null
        } else {
            SimpleCache(downloadContentDirectory, LeastRecentlyUsedCacheEvictor(MAX_VIDEO_CACHE_SIZE_IN_BYTES), StandaloneDatabaseProvider(context))
        }

        return cacheObject
    }

    private fun initializePlayer() {
        if (mediaContent.isEmpty()) {
            return //don't proceed unless we have content to play
        }

        mediaPlayerCallback?.invoke(PlaybackState.Initial_Load)

        val mediaSourceFactory: MediaSource.Factory? = getCache()?.let { cache ->
            val cacheSink = CacheDataSink.Factory().setCache(cache)
            val upstreamFactory = DefaultDataSource.Factory(context, DefaultHttpDataSource.Factory())
            val downStreamFactory = FileDataSource.Factory()
            val cacheDataSourceFactory = CacheDataSource.Factory()
                    .setCache(cache)
                    .setCacheWriteDataSinkFactory(cacheSink)
                    .setCacheReadDataSourceFactory(downStreamFactory)
                    .setUpstreamDataSourceFactory(upstreamFactory)

            DefaultMediaSourceFactory(context).setDataSourceFactory(cacheDataSourceFactory)
        }

        player = ExoPlayer.Builder(context)
                .apply {
                    mediaSourceFactory?.let {
                        setMediaSourceFactory(mediaSourceFactory)
                    }
                }
                .build()
                .also { exoPlayer ->
                    this.player = exoPlayer
                    //restore state if there is any
                    stateSaver?.restoreState()?.let { restoredState ->
                        playbackPosition = restoredState.playbackPosition
                        mediaItemIndex = restoredState.mediaItemIndex
                        playWhenReady = restoredState.playWhenReady
                        volume = restoredState.volume
                        userOverrides = restoredState.userOverrides?.let {
                            it.map { TrackSelectionOverride.fromBundle(it) }
                        }
                    }

                    // Update the track selection parameters to only pick standard definition tracks
                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                            .buildUpon().apply {
                                val (isCaptionEnabled, captionLocale) = context.getCaptionPreferences()
                                if (isCaptionEnabled) {
                                    setPreferredTextRoleFlags(C.ROLE_FLAG_CAPTION or C.ROLE_FLAG_SUBTITLE or C.ROLE_FLAG_DESCRIBES_MUSIC_AND_SOUND)
                                    /*preference is caption locale, this is set in caption settings..
                                      But if user doesn't set this but have captions on lets use device locale.
                                      We are only passing US as a back up in case the preferred locales are not supported.
                                     */
                                    val defaultCaptionLocales =
                                        listOfNotNull(captionLocale, Locale.getDefault().toLanguageTag(), Locale.US.toLanguageTag())
                                    setPreferredTextLanguages(*defaultCaptionLocales.toTypedArray())
                                }

                                if (context.isAudioDescriptionsEnabled()) {
                                    setPreferredAudioRoleFlags(C.ROLE_FLAG_DESCRIBES_VIDEO or C.ROLE_FLAG_DESCRIBES_MUSIC_AND_SOUND)
                                }
                                setMinVideoSize(width, height)
                                userOverrides?.forEach {
                                    //this restores any user overrides such as CC, video speed, etc.
                                    this.addOverride(it)
                                }
                            }
                            .build()

                    val mediaItems = mediaContent.map {
                        MediaItem.Builder()
                                .setUri(it)
                                .setMimeType(mediaType)
                                .setCustomCacheKey(customCacheKey ?: it)
                                .build()
                    }
                    exoPlayer.setMediaItems(mediaItems, mediaItemIndex, playbackPosition)
                    exoPlayer.playWhenReady = playWhenReady
                    exoPlayer.repeatMode = if (loopVideo) {
                        Player.REPEAT_MODE_ONE
                    } else {
                        Player.REPEAT_MODE_OFF
                    }
                    exoPlayer.addListener(this)
                    exoPlayer.prepare()
                }
    }

    private fun setupVolumeButton() {
        if (!showMute) {
            return
        }

        findViewById<ImageView>(androidx.media3.ui.R.id.exo_shuffle)?.let { muteView ->
            player?.let { player ->
                // check if content has audio before proceeding.
                val containsAudio = player.currentTracks.containsType(TRACK_TYPE_AUDIO)
                if (!containsAudio) {
                    audioCallback?.invoke(AudioState.NO_AUDIO)
                    return
                }

                setShowShuffleButton(true)
                //restore player volume to previously set volume.
                player.volume = volume
                setControllerVisibilityListener(
                        ControllerVisibilityListener {
                            updateVolumeView(muteView, volume == 0F)
                        }
                )

                muteView.setOnClickListener {
                    toggleVolume(muteView, volume > 0F)
                }
            }
        }
    }

    private fun toggleVolume(view: ImageView, mute: Boolean) {
        volume = if (mute) {
            0F
        } else {
            1F
        }
        player?.volume = volume
        updateVolumeView(view, mute)
    }

    private fun updateVolumeView(view: ImageView, isMuted: Boolean) {
        var imageResource = R.drawable.ic_volume
        var contentDescription = R.string.GENERAL_MUTE_CD
        if (isMuted) {
            imageResource = R.drawable.ic_mute
            contentDescription = R.string.GENERAL_UN_MUTE_CD
        }

        view.setImageResource(imageResource)
        view.contentDescription = resources.getString(contentDescription)
    }

    private fun tearDownPlayer() {
        cacheObject?.release()
        cacheObject = null
        player?.let { player ->
            playbackPosition = player.currentPosition
            mediaItemIndex = player.currentMediaItemIndex
            playWhenReady = player.playWhenReady
            userOverrides = player.trackSelectionParameters.overrides.values
            player.removeListener(this)
            player.release()
            stateSaver?.saveState(
                    MRTMediaPlayerState(
                            playbackPosition = playbackPosition,
                            mediaItemIndex = mediaItemIndex,
                            playWhenReady = playWhenReady,
                            volume = volume,
                            userOverrides = userOverrides?.map { it.toBundle() }
                    )
            )
        }
        //release the stateSaver and player for recycling.
        stateSaver = null
        player = null
    }

    /**
     * function that will toggle the play/pause state so that the video will play or pause
     * assuming content is ready to be played.
     *
     * @param shouldPlay variable will indicate whether it should play instantly assuming content is ready.
     */
    fun setPlayPause(shouldPlay: Boolean) {
        player?.playWhenReady = shouldPlay
    }

    /**
     * function that will toggle the volume state so that the video sound will play or not.
     *
     * @param mute variable will indicate whether it should play audio  assuming content is ready.
     */
    fun muteUnMute(mute: Boolean) {
        volume = if (mute) {
            0F
        } else {
            1F
        }
        player?.volume = volume
    }

    /**
     * Inverse the audio of its current setting.
     */
    fun toggleAudio() {
        player?.let {
            volume = abs(it.volume - 1F)
            it.volume = volume
        }
    }

    /**
     * Inverse the play/pause state of its current setting
     */
    fun togglePlayPause() {
        player?.let {
            it.playWhenReady = !it.playWhenReady
        }
    }

    /**
     * Set the Media Content to be shown to the user. View must be in at least Resumed state for this
     * to begin playing this content.
     *
     * Note, that if you are calling this function and passing the same media content that the
     * Player already has, this function will do nothing.
     *
     * @param mediaUri - A vararg of the Media URLs you wish to play. This will typically be a single string but player supports a play list of urls
     * @param mediaType - a String representation of the Mimetype that corresponds to the URL provided. Defaults to DASH.
     * @param cacheKey - a custom key to be used for caching video content. By default the URL is used, but if the URL is dynamic while the video content is constant, a custom key is useful.
     */
    fun setMediaContent(
        vararg mediaUri: String,
        mediaType: String = MimeTypes.APPLICATION_MPD,
        cacheKey: String? = null
    ) {
        val updatedContent = mediaUri.toList()
        if (mediaContent != updatedContent) {
            this.mediaType = mediaType
            this.mediaContent = updatedContent
            this.customCacheKey = cacheKey
            if (currentLifecycle.isAtLeast(Lifecycle.State.RESUMED)) {
                initializePlayer()
            }
        }
    }

    /**
     * Set the StateSaver for this media item. This ensures that no matter if this view is
     * used in a RecyclerView, Fragment, or Activity there is a mechanism to restore the video
     * to the user's previous watch state.
     *
     * In order for state to properly be restored, this should be called before the
     * initialization of the exoplayer.
     */
    fun setStateSaver(stateSaver: MediaStateSaver) {
        this.stateSaver = stateSaver
    }

    /**
     * Abstract away some state saving. This is helpful when you want to be sure that if your
     * view is destroyed that the state of your video playing restores to the correct spot.
     */
    open class MediaStateSaver {
        private var savedState: MRTMediaPlayerState? = null

        /**
         * Called when the MRTMediaPlayer is being destroyed. Receives the current MediaPlayerState
         * which will ensure the video can be restored to the same position once the view
         * is rebuilt.
         */
        @CallSuper
        open fun saveState(state: MRTMediaPlayerState) {
            this.savedState = state
        }

        /**
         * The MediaPlayer calls this as the player is being attachd to the view. It is provided
         * with a previous state, if one exists, or null if none is present.
         */
        @CallSuper
        open fun restoreState(): MRTMediaPlayerState? {
            return savedState
        }
    }

    @Parcelize
    data class MRTMediaPlayerState(
            val playWhenReady: Boolean,
            val mediaItemIndex: Int,
            val playbackPosition: Long,
            val volume: Float,
            val userOverrides: List<Bundle>?
    ) : Parcelable

    enum class AudioState {
        /**
         * Whatever is playing has no Audio
         */
        NO_AUDIO,

        /**
         * Content has Audio and the Volume is set to play (Doesn't take into account device volume).
         */
        AUDIO_PLAYING,

        /**
         * Content has Audio but the player has the audio muted. This is NOT the device volume.
         */
        AUDIO_MUTED
    }

    enum class PlaybackState {
        /**
         * Called when the Player is being set up before anything is shown to the user
         */
        Initial_Load,

        /**
         * Called when the first real frame is ready. Can be called again if the user skips ahead in the player bar.
         * Also called when the user pauses the video player but it is ready to play as soon as the play button is hit.
         */
        Ready_To_Play,

        /**
         * Actively playing.
         */
        Playing,

        /**
         * Indicates that something went wrong in the playback. Most likely an invalid URL.
         */
        Playback_Error
    }
}

/**
 * Extension function that is a binding adapter to set the Media URL and Type
 *
 * @param mediaUri - A String of the Media URL you wish to play.
 * @param mediaType - a String representation of the Mimetype that corresponds to the URL provided. Defaults to DASH.
 * @param cacheKey - a custom key to be used for caching video content. By default the URL is used, but if the URL is dynamic while the video content is constant, a custom key is useful.
 *
 */
@BindingAdapter(value = ["mediaUri", "mediaType", "cacheKey"], requireAll = false)
fun MRTMediaPlayer.setMediaUrlType(mediaUri: String?, mediaType: String?, cacheKey: String? = null) {
    if (!mediaUri.isNullOrEmpty() && !mediaType.isNullOrEmpty()) {
        this.setMediaContent(mediaUri = *arrayOf(mediaUri), mediaType = mediaType, cacheKey = cacheKey)
    }
}

/**
 * Extension/Binding function to set the Audio State callback which will report when
 * Audio is playing, Muted, or not available.
 */
@BindingAdapter("onAudioStateChange")
fun MRTMediaPlayer.onAudioStateChange(callback: ((MRTMediaPlayer.AudioState) -> Unit)?) {
    this.audioCallback = callback
}

/**
 * Extension/Binding function to set the Audio State callback which will report when
 * Audio is playing, Muted, or not available.
 */
@BindingAdapter("onMediaPlayingChange")
fun MRTMediaPlayer.onMediaPlayingChange(callback: ((MRTMediaPlayer.PlaybackState) -> Unit)?) {
    this.mediaPlayerCallback = callback
}

/**
 * If the [shouldAutoplay] is true, sets player state to play instantly assuming content is ready.
 * Else, player state is paused until further state changes.
 *
 * @param shouldAutoplay determines if video should be instantly assuming content is ready
 */
@BindingAdapter("autoplay")
fun MRTMediaPlayer.setAutoplay(shouldAutoplay: Boolean) {
    playWhenReady = shouldAutoplay
}
