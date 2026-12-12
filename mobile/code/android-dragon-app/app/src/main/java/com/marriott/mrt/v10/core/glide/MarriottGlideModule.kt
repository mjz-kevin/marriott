package com.marriott.mrt.v10.core.glide

import android.content.Context
import android.graphics.drawable.Drawable
import com.bumptech.glide.Glide
import com.bumptech.glide.GlideBuilder
import com.bumptech.glide.Registry
import com.bumptech.glide.annotation.GlideModule
import com.bumptech.glide.integration.okhttp3.OkHttpUrlLoader
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.model.GlideUrl
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.bumptech.glide.module.AppGlideModule
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.DrawableImageViewTarget
import com.bumptech.glide.request.target.Target
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.util.ImageConstants
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.dependency_injection.CustomEntryPoint
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import okhttp3.OkHttpClient
import java.io.InputStream
import javax.inject.Inject

/**
 * This [GlideModule] is used to provide app-wide configurations for [Glide].
 * Glide uses its annotation processor to automatically use this module.
 */
@GlideModule
class MarriottGlideModule : AppGlideModule() {

    @Inject
    lateinit var okhttpClient: OkHttpClient

    @Inject
    lateinit var glideImageInterceptor: GlideImageInterceptor

    @Inject
    lateinit var debugRepository: DebugRepository

    private val isIndicatorEnabled: Boolean

    private val tag: String? by lazy {
        MarriottGlideModule::class.simpleName
    }

    /**
     * [RequestListener] that receives failure and resource ready callbacks for all Glide image
     * loads in the app. This is used to log load failures to our reporting tool if the specific
     * image has enabled logging. To use this, simply set app:enableLogging=@{true} in the binding.
     */
    private val globalRequestListener: RequestListener<Any?> = object : RequestListener<Any?> {
        override fun onLoadFailed(
                e: GlideException?,
                model: Any?,
                target: Target<Any?>,
                isFirstResource: Boolean
        ): Boolean {
            // image load failed - check if this should be logged
            val isLoggingEnabled: Boolean = (
                    (target as? DrawableImageViewTarget)
                            ?.view?.getTag(R.id.image_load_logging_enabled)
                    ) as? Boolean
                    ?: false

            if (isLoggingEnabled) {
                (model as? String)?.let { url ->
                    val propertyCode = ImageConstants.getPropertyCodeFromUrl(url).getOrDefault("N/A")
                    val fileName = ImageConstants.getFileNameFromUrl(url).getOrDefault("N/A")
                    TLogger.w(
                            tag,
                            "Reporting failed image load: $url, propertyCode: $propertyCode, fileName: $fileName"
                    )
                    CrashReporter.logWarning(
                            title = "Image failed to load",
                            properties = mapOf(
                                    "url" to url,
                                    "propertyCode" to propertyCode,
                                    "fileName" to fileName
                            )
                    )
                }
            }

            return false
        }

        override fun onResourceReady(
                resource: Any,
                model: Any,
                target: Target<Any?>,
                dataSource: DataSource,
                isFirstResource: Boolean
        ): Boolean = false

    }

    init {
        CustomEntryPoint.component().inject(this)
        isIndicatorEnabled = debugRepository.isImageSourceIndicatorEnabled()
    }

    override fun applyOptions(context: Context, builder: GlideBuilder) {
        super.applyOptions(context, builder)
        builder.addGlobalRequestListener(globalRequestListener)
        if (isIndicatorEnabled) {
            applyOptionIndicator(builder)
        }
    }

    override fun registerComponents(context: Context, glide: Glide, registry: Registry) {
        super.registerComponents(context, glide, registry)
        registerComponentOKHttp(registry)
    }

    /**
     * Set the default transition options that support adding an indicator that visually shows what
     * data source an image was populated from.
     */
    private fun applyOptionIndicator(builder: GlideBuilder) {
        builder.setDefaultTransitionOptions(
                Drawable::class.java,
                DrawableTransitionOptions.with(GlideIndicatorTransitionFactory())
        )
    }

    /**
     * Register the app's OKHttp client with Glide and apply any Glide-specific configuration
     * changes.
     */
    private fun registerComponentOKHttp(registry: Registry) {
        val newOkHttpClient = okhttpClient.newBuilder()
                .addInterceptor(glideImageInterceptor)
                .build()
        registry.replace(
                GlideUrl::class.java,
                InputStream::class.java,
                OkHttpUrlLoader.Factory(newOkHttpClient)
        )
    }
}
