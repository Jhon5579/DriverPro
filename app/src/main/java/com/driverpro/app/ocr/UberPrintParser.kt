package com.driverpro.app.ocr

object UberPrintParser {

    private val moneyRegex =
        Regex("""R\$\s*(\d+[,.]\d{2})""")

    private val motoRegex =
        Regex(
            """Moto\s*(\d+)\s*min.*?(\d+[,.]\d+)\s*km""",
            RegexOption.IGNORE_CASE
        )

    private val timeRegex =
        Regex("""\d{2}:\d{2}""")

    fun parseLines(
        lines: List<OCRLine>
    ): List<UberRideData> {

        val sorted =
            lines.sortedBy { it.top }

        val rides =
            mutableListOf<UberRideData>()

        var i = 0

        while (i < sorted.size) {

            val line = sorted[i]
            val txt =
                line.text
                    .replace("|", "1")
                    .replace("I", "1")
                    .replace("l", "1")

            //--------------------------------------------------
            // CANCELADA
            //--------------------------------------------------

            if (
                txt.contains(
                    "Cancelado",
                    true
                )
            ) {

                rides.add(

                    UberRideData(

                        amount = 0.0,

                        km = 0.0,

                        minutes = 0,

                        time = "",

                        note = "Cancelada"

                    )

                )

                i++
                continue
            }

            //--------------------------------------------------
            // MISSÃO
            //--------------------------------------------------

            if (
                txt.contains(
                    "Missão",
                    true
                )
            ) {

                val value =

                    moneyRegex
                        .find(
                            sorted
                                .take(i)
                                .lastOrNull {
                                    moneyRegex.containsMatchIn(it.text)
                                }
                                ?.text
                                ?: ""
                        )
                        ?.groupValues
                        ?.get(1)
                        ?.replace(",", ".")
                        ?.toDoubleOrNull()
                        ?: 0.0

                rides.add(

                    UberRideData(

                        amount = value,

                        km = 0.0,

                        minutes = 0,

                        time = "",

                        note = "Missão"

                    )

                )

                i++
                continue
            }

            //--------------------------------------------------
            // VALOR
            //--------------------------------------------------

            val money =

                moneyRegex.find(txt)

            if (money == null) {

                i++
                continue

            }

            val amount =

                money.groupValues[1]
                    .replace(",", ".")
                    .toDouble()

            var time = ""

            var minutes = 0

            var km = 0.0

            var j = i + 1
		            while (j < sorted.size) {

                val next =

                    sorted[j].text
                        .replace("|", "1")
                        .replace("I", "1")
                        .replace("l", "1")

                //--------------------------------------------------
                // Horário
                //--------------------------------------------------

                if (
                    time.isEmpty() &&
                    timeRegex.containsMatchIn(next)
                ) {

                    time =
                        timeRegex
                            .find(next)
                            ?.value
                            ?: ""

                }

                //--------------------------------------------------
                // Moto
                //--------------------------------------------------

                val moto =

                    motoRegex.find(next)

                if (moto != null) {

                    minutes =
                        moto.groupValues[1]
                            .toIntOrNull()
                            ?: 0

                    km =
                        moto.groupValues[2]
                            .replace(",", ".")
                            .toDoubleOrNull()
                            ?: 0.0

                    break
                }

                //--------------------------------------------------
                // Se apareceu outro valor antes da Moto,
                // encerra este bloco
                //--------------------------------------------------

                if (
                    j > i &&
                    moneyRegex.containsMatchIn(next)
                ) {

                    break
                }

                j++
            }

            if (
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

            i++
        }

        return rides.distinctBy {

            "${it.amount}-${it.km}-${it.minutes}-${it.note}"

        }

    }

}