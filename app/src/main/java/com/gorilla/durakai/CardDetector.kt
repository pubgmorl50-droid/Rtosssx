package com.gorilla.durakai

import android.content.Context
import android.graphics.Bitmap
import org.opencv.android.Utils
import org.opencv.core.*
import org.opencv.imgproc.Imgproc

class CardDetector(private val context: Context) {
    init { System.loadLibrary("opencv_java4") }

    fun findCards(screenBitmap: Bitmap, cardTemplates: Map<String, Bitmap>): List<DetectedCard> {
        val screenMat = Mat()
        Utils.bitmapToMat(screenBitmap, screenMat)
        
        val results = mutableListOf<DetectedCard>()
        for ((cardName, templateBitmap) in cardTemplates) {
            val templateMat = Mat()
            Utils.bitmapToMat(templateBitmap, templateMat)
            
            val result = Mat()
            Imgproc.matchTemplate(screenMat, templateMat, result, Imgproc.TM_CCOEFF_NORMED)
            
            val threshold = 0.85
            val matches = Core.findNonZero(result, Mat())
            for (i in 0 until matches.rows()) {
                val p = matches.get(i, 0)
                if (p != null && result.get(p[1].toInt(), p[0].toInt())[0] > threshold) {
                    results.add(DetectedCard(cardName, p[0].toInt(), p[1].toInt()))
                }
            }
        }
        return results
    }
}
data class DetectedCard(val name: String, val x: Int, val y: Int)
