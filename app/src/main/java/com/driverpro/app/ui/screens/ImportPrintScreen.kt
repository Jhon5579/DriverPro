package com.driverpro.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.driverpro.app.ocr.OCRManager
import com.driverpro.app.ocr.UberPrintParser


@Composable
fun ImportPrintScreen() {


    val context =
        LocalContext.current



    var textResult by remember {

        mutableStateOf("")

    }



    var loading by remember {

        mutableStateOf(false)

    }




    val ocrManager = remember {

        OCRManager(context)

    }





    val picker =

        rememberLauncherForActivityResult(

            ActivityResultContracts.PickVisualMedia()

        ) { uri: Uri? ->



            if (uri != null) {


                loading = true



                ocrManager.readImage(

                    uri = uri,


                    onResult = { lines ->



                        // MOSTRA O OCR PURO PARA TESTE

                        val rawOCR =

                            lines.joinToString(
                                "\n"
                            ) {

                                """
                                TOP:${it.top}
                                LEFT:${it.left}
                                TEXTO:${it.text}

                                """.trimIndent()

                            }




                        val rides =

                            UberPrintParser
                                .parseLines(
                                    lines
                                )





                        val resultCorridas =


                            if (rides.isEmpty()) {

                                "Nenhuma corrida encontrada"

                            } else {


                                rides.joinToString(
                                    "\n\n"
                                ) { ride ->


                                    """
                                    Corrida encontrada

                                    R$ ${
                                        String.format(
                                            "%.2f",
                                            ride.amount
                                        )
                                    }

                                    KM: ${ride.km}

                                    Tempo: ${ride.minutes} min

                                    Horário: ${ride.time}

                                    """.trimIndent()


                                }


                            }





                        textResult =

                            """
                            ===== OCR ORIGINAL =====

                            $rawOCR


                            ===== CORRIDAS =====

                            $resultCorridas

                            """.trimIndent()




                        loading = false



                    },


                    onError = { error ->


                        textResult =
                            "Erro OCR: ${error.message}"


                        loading = false


                    }


                )


            }


        }






    Column(

        modifier =
            Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(
                    rememberScrollState()
                ),


        horizontalAlignment =
            Alignment.CenterHorizontally

    ) {



        Text(

            text = "Importar ganhos da Uber",

            style =
                MaterialTheme.typography.headlineSmall

        )



        Spacer(
            Modifier.height(12.dp)
        )



        Text(

            text = """
            Para melhor leitura:

            Uber → Histórico de ganhos

            Filtro → Compacto

            Tire o print desta tela.
            """.trimIndent()

        )



        Spacer(
            Modifier.height(20.dp)
        )




        Button(

            onClick = {


                picker.launch(

                    PickVisualMediaRequest(

                        ActivityResultContracts
                            .PickVisualMedia
                            .ImageOnly

                    )

                )


            },

            modifier =
                Modifier.fillMaxWidth()

        ) {


            Text(
                "📷 Escolher Print"
            )


        }





        Spacer(
            Modifier.height(20.dp)
        )





        if (loading) {


            CircularProgressIndicator()


            Spacer(
                Modifier.height(20.dp)
            )


        }





        Text(

            text = textResult,

            style =
                MaterialTheme.typography.bodyLarge

        )


    }


}