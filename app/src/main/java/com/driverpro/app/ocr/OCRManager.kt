package com.driverpro.app.ocr

import android.content.Context
import android.graphics.Rect
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions


data class OCRLine(
    val text: String,
    val top: Int,
    val left: Int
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



                    for (block in result.textBlocks) {



                        for (line in block.lines) {



                            val box: Rect =
                                line.boundingBox
                                    ?: continue



                            lines.add(

                                OCRLine(

                                    text =
                                        line.text,

                                    top =
                                        box.top,

                                    left =
                                        box.left

                                )

                            )



                        }


                    }



                    lines.sortBy {
                        it.top
                    }



                    onResult(lines)



                }


                .addOnFailureListener { error ->


                    onError(error)


                }



        } catch (e: Exception) {


            onError(e)


        }


    }


}