package com.marriott.components.canvas

import android.content.Context
import android.graphics.Canvas
import android.view.View
import android.widget.FrameLayout

/**
 * The CanvasView creates a mechanism to allow the creator to draw something
 * directly on the canvas. This is helpful for when you need to draw something
 * fully custom and need access to the canvas directly. Previously,
 * This could only be done through a SurfaceView, which is a bit overkill for many
 * use cases.
 */
class CanvasView(context: Context) : FrameLayout(context) {

    private var drawFunction: (Canvas.(view: View) -> Unit)? = null

    constructor(context: Context, drawCanvas: Canvas.(view: View) -> Unit) : this(context) {
        this.drawFunction = drawCanvas
        setLayerType(View.LAYER_TYPE_SOFTWARE, null)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        drawFunction?.let { canvas.it(this) }
    }
}
