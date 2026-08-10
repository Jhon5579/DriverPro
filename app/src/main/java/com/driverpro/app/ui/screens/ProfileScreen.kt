package com.driverpro.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.driverpro.app.data.DriverProfile
import com.driverpro.app.data.Goals
import com.driverpro.app.ui.components.SectionTitle


@Composable
fun ProfileScreen(
    profile: DriverProfile,
    goals: Goals,
    onSaveProfile: (DriverProfile) -> Unit,
    onSaveGoals: (Goals) -> Unit,
    saveLabel: String = "Salvar cadastro",
    onSaved: () -> Unit = {}
) {

    var p by remember(profile) {
        mutableStateOf(profile)
    }

    var g by remember(goals) {
        mutableStateOf(goals)
    }


    val context = LocalContext.current


    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->

        if (uri != null) {

            try {

                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )

            } catch (_: Exception) {

            }


            p = p.copy(
                photoUri = uri.toString()
            )
        }
    }



    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {


        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {


            Box(

                Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .clickable {

                        picker.launch(

                            PickVisualMediaRequest(
                                ActivityResultContracts
                                    .PickVisualMedia
                                    .ImageOnly
                            )

                        )

                    },

                contentAlignment = Alignment.Center

            ) {


                if (p.photoUri != null) {


                    AsyncImage(

                        model = p.photoUri,

                        contentDescription = "Foto do motorista",

                        contentScale = ContentScale.Crop,

                        modifier = Modifier.fillMaxSize()

                    )


                } else {


                    Text(
                        "Foto",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                }

            }



            Spacer(
                Modifier.width(14.dp)
            )



            Text(

                "Toque na foto para escolher uma imagem da galeria.",

                style = MaterialTheme.typography.bodyMedium,

                color = MaterialTheme.colorScheme.onSurfaceVariant

            )

        }



        SectionTitle("Dados do motorista")


        Field("Nome", p.name) {
            p = p.copy(name = it)
        }


        Field("Cidade", p.city) {
            p = p.copy(city = it)
        }




        SectionTitle("Veiculo")


        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {


            listOf("Carro", "Moto")
                .forEach { type ->


                    FilterChip(

                        selected = p.vehicleType == type,

                        onClick = {
                            p = p.copy(vehicleType = type)
                        },

                        label = {
                            Text(type)
                        }

                    )

                }

        }



        Field("Marca", p.brand) {
            p = p.copy(brand = it)
        }


        Field("Modelo", p.model) {
            p = p.copy(model = it)
        }


        Field(
            "Ano",
            p.year,
            KeyboardType.Number
        ) {

            p = p.copy(year = it)

        }




        SectionTitle("Configuracao de custos")


        NumberField(
            "Valor do combustivel (R$/litro)",
            p.fuelPrice
        ) {

            p = p.copy(fuelPrice = it)

        }


        NumberField(
            "Consumo do veiculo (km/l)",
            p.consumption
        ) {

            p = p.copy(consumption = it)

        }


        NumberField(
            "Manutencao mensal (R$)",
            p.monthlyMaintenance
        ) {

            p = p.copy(monthlyMaintenance = it)

        }


        NumberField(
            "Outros custos mensais (R$)",
            p.otherMonthlyCosts
        ) {

            p = p.copy(otherMonthlyCosts = it)

        }




        SectionTitle("Metas")


        NumberField(
            "Meta diaria (R$)",
            g.daily
        ) {

            g = g.copy(daily = it)

        }


        NumberField(
            "Meta semanal (R$)",
            g.weekly
        ) {

            g = g.copy(weekly = it)

        }


        NumberField(
            "Meta mensal (R$)",
            g.monthly
        ) {

            g = g.copy(monthly = it)

        }




        Spacer(
            Modifier.height(20.dp)
        )



        Button(

            onClick = {

                onSaveProfile(p)

                onSaveGoals(g)

                onSaved()

            },

            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),

            shape = RoundedCornerShape(14.dp)

        ) {

            Text(saveLabel)

        }



        Spacer(
            Modifier.height(28.dp)
        )

    }
}



@Composable
fun Field(
    label: String,
    value: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    onChange: (String) -> Unit
) {


    OutlinedTextField(

        value = value,

        onValueChange = onChange,

        label = {
            Text(label)
        },

        singleLine = true,

        keyboardOptions =
            androidx.compose.foundation.text.KeyboardOptions(
                keyboardType = keyboardType
            ),

        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)

    )

}




@Composable
fun NumberField(
    label: String,
    value: Double,
    onChange: (Double) -> Unit
) {


    var text by remember(value) {

        mutableStateOf(
            if (value == 0.0)
                ""
            else
                value.toString()
        )

    }



    OutlinedTextField(

        value = text,

        onValueChange = {

            text = it.replace(',', '.')

            onChange(
                text.toDoubleOrNull() ?: 0.0
            )

        },

        label = {
            Text(label)
        },

        singleLine = true,

        keyboardOptions =
            androidx.compose.foundation.text.KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),

        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)

    )

}