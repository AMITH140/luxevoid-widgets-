package com.example.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.example.R

object TextToBitmapUtil {
    private var cachedTypeface: Typeface? = null

    fun getTextBitmap(
        context: Context,
        text: String,
        textSizeSp: Float,
        textColor: Int,
        letterSpacing: Float = 0f,
        isBold: Boolean = false
    ): Bitmap {
        return try {
            val appCtx = context.applicationContext ?: context
            val displayMetrics = appCtx.resources.displayMetrics
            
            // Limit density scaling to prevent massive Bitmaps (TransactionTooLargeException)
            val effectiveDensity = displayMetrics.scaledDensity.coerceAtMost(1.2f)
            val textSizePx = textSizeSp * effectiveDensity

            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textColor
                textSize = textSizePx
                this.letterSpacing = letterSpacing
                if (cachedTypeface == null) {
                    cachedTypeface = try {
                        ResourcesCompat.getFont(appCtx, R.font.orbitron)
                    } catch (t: Throwable) {
                        Typeface.DEFAULT
                    }
                }
                typeface = cachedTypeface
                
                if (isBold) {
                    isFakeBoldText = true
                }
            }

            val baseline = -paint.ascent()
            var width = (paint.measureText(text) + 0.5f).toInt().coerceAtLeast(1)
            var height = (baseline + paint.descent() + 0.5f).toInt().coerceAtLeast(1)

            // Safety cap for extremely large texts
            if (width > 600) width = 600
            if (height > 300) height = 300

            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.drawText(text, 0f, baseline, paint)

            bitmap
        } catch (t: Throwable) {
            // Fail safely to prevent app crash
            Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
        }
    }
}
