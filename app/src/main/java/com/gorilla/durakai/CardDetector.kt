package com.gorilla.durakai

import android.content.Context
import android.graphics.Bitmap
import org.opencv.android.Utils
import org.opencv.core.*
import org.opencv.imgproc.Imgproc

class CardDetector(private val context: Context) {
    init { 
        try { System.loadLibrary("opencv_java4") } catch (e: UnsatisfiedLinkError) {}
    }

    fun findCards(screenBitmap: Bitmap, cardTemplates: Map<String, Bitmap>): List<DetectedCard> {
        val screenMat = Mat()
        Utils.bitmapToMat(screenBitmap, screenMat)
        
        val results = mutableListOf<DetectedCard>()
        for ((cardName, templateBitmap) in cardTemplates) {
            val templateMat = Mat()
            Utils.bitmapToMat(templateBitmap, templateMat)
            
            val result = Mat()
            Imgproc.matchTemplate(screenMat, templateMat, result, Imgproc.TM_CCOEFF_NORMED)
            
            val mmr = Core.minMaxLoc(result)
            if (mmr.maxVal >= 0.85) {
                results.add(DetectedCard(cardName, mmr.maxLoc.x.toInt(), mmr.maxLoc.y.toInt()))
            }
        }
        return results
    }
}
data class DetectedCard(val name: String, val x: Int, val y: Int)
