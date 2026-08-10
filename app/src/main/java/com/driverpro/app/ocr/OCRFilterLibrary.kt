package com.driverpro.app.ocr


object OCRFilterLibrary {


    private val ignoredWords = listOf(

        "missão",
        "missao",

        "cancelado",
        "cancelada",

        "corrida cancelada",

        "cancelado pelo usuário",
        "cancelado pelo usuario",

        "usuário cancelou",
        "usuario cancelou"

    )



    fun shouldIgnore(text: String): Boolean {


        val cleanText =
            text.lowercase()



        return ignoredWords.any { word ->

            cleanText.contains(word)

        }


    }


}