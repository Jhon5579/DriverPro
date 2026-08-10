package com.driverpro.app.ocr


object OCRValidation {


    fun isValidRide(
        text: String
    ): Boolean {


        val value =
            text.lowercase()



        val hasMoney =
            value.contains("r$")



        val hasMoto =
            value.contains("moto")



        val hasKm =
            value.contains("km")



        val hasMin =
            value.contains("min")



        return (
            hasMoney &&
            hasMoto &&
            hasKm &&
            hasMin
        )


    }


}