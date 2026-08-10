package com.driverpro.app.ocr

import android.content.Context
import android.graphics.Rect
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.Text.TextBlock
import com.google.mlkit.vision.text.latin.TextRecognizerOptions


data class OCRLine(
    val text: String,
    val top: Int,
    val left: Int,
    val right: Int,
    val bottom: Int
)


class OCRManager(
    private val context: Context
) {


    private val recognizer =
        TextRecognition.getClient(
            TextRecognizerOptions.DEFAULT_OPTIONS
        )



    fun readImage(

        uri: Uri,

        onResult: (List<OCRLine>) -> Unit,

        onError: (Exception) -> Unit

    ) {


        try {


            val image =
                InputImage.fromFilePath(
                    context,
                    uri
                )



            recognizer.process(image)

                .addOnSuccessListener { result ->



                    val lines =
                        mutableListOf<OCRLine>()



                    result.textBlocks.forEach { block ->


                        block.lines.forEach { line ->



                            val box: Rect =
                                line.boundingBox
                                    ?: return@forEach



                            lines.add(

                                OCRLine(

                                    text = line.text,

                                    top = box.top,

                                    left = box.left,

                                    right = box.right,

                                    bottom = box.bottom

                                )

                            )

                        }


                    }



                    // ordena pela posição real da tela

                    lines.sortWith(

                        compareBy<OCRLine> {

                            it.top

                        }.thenBy {

                            it.left

                        }

                    )



                    onResult(lines)


                }


                .addOnFailureListener {

                    onError(it)

                }



        } catch (e: Exception) {


            onError(e)


        }


    }


}