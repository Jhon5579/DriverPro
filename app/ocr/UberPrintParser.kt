package com.driverpro.app.ocr


object UberPrintParser {


    fun parseLines(
        lines: List<OCRLine>
    ): List<UberRideData> {


        val rides = mutableListOf<UberRideData>()


        val sorted = lines.sortedBy {
            it.top
        }


        val moneyRegex =
            Regex(
                """R\$\s*(\d+[,.]\d{2})"""
            )


        val motoRegex =
            Regex(
                """Moto\s*(\d+)\s*min.*?(\d+[,.]\d+)\s*km""",
                RegexOption.IGNORE_CASE
            )


        val timeRegex =
            Regex(
                """\d{2}:\d{2}"""
            )



        val moneyLines =
            sorted.filter {
                moneyRegex.containsMatchIn(it.text)
            }



        val motoLines =
            sorted.filter {
                motoRegex.containsMatchIn(
                    it.text
                        .replace("|","1")
                        .replace("I","1")
                        .replace("l","1")
                )
            }




        motoLines.forEach { motoLine ->



            val motoText =
                motoLine.text
                    .replace("|","1")
                    .replace("I","1")
                    .replace("l","1")



            val motoMatch =
                motoRegex.find(
                    motoText
                )
                    ?: return@forEach




            val valueLine =

                moneyLines
                    .filter {

                        it.top < motoLine.top

                    }
                    .maxByOrNull {

                        it.top

                    }



            val amount =

                valueLine
                    ?.let {

                        moneyRegex
                            .find(it.text)
                            ?.groupValues
                            ?.get(1)
                            ?.replace(",", ".")
                            ?.toDoubleOrNull()

                    }
                    ?: return@forEach





            val minutes =

                motoMatch
                    .groupValues[1]
                    .toIntOrNull()
                    ?: 0




            val km =

                motoMatch
                    .groupValues[2]
                    .replace(",", ".")
                    .toDoubleOrNull()
                    ?: 0.0





            var time = ""



            sorted
                .filter {

                    it.top > valueLine.top &&
                    it.top < motoLine.top &&
                    timeRegex.containsMatchIn(
                        it.text
                    )

                }
                .firstOrNull()
                ?.let {

                    time =
                        timeRegex
                            .find(it.text)
                            ?.value
                            ?: ""

                }





            if (
                amount > 0 &&
                minutes > 0 &&
                km > 0
            ) {


                rides.add(

                    UberRideData(

                        amount = amount,

                        km = km,

                        minutes = minutes,

                        time = time,

                        note = ""

                    )

                )

            }



        }




        return rides.distinctBy {

            "${it.amount}-${it.km}-${it.minutes}"

        }


    }


}