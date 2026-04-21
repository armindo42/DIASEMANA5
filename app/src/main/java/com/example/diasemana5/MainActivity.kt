package com.example.diasemana5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.diasemana5.ui.theme.DIASEMANA5Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DIASEMANA5Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ZodiacoScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun ZodiacoScreen(modifier: Modifier = Modifier) {
    var dd by remember { mutableStateOf("") }
    var mm by remember { mutableStateOf("") }
    var aaaa by remember { mutableStateOf("") }
    var diaDoZodiaco by remember { mutableStateOf("") }
    var diaDaSemana by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    // 1. Obter o FocusManager e criar FocusRequesters
    val focusManager = LocalFocusManager.current
    val (diaFocus, mesFocus, anoFocus) = remember { FocusRequester.createRefs() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "VER DIA DA SEMANA",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(24.dp))

        Text(text = "INFORME A DATA")
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = dd,
                onValueChange = {
                    if (it.length <= 2) {
                        dd = it.filter { c -> c.isDigit() }
                        // Se o campo DIA tem 2 dígitos, move o foco para o MÊS
                        if (dd.length == 2) {
                            mesFocus.requestFocus()
                        }
                    }
                },
                label = { Text("DIA") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(diaFocus) // Associa o requester
            )
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedTextField(
                value = mm,
                onValueChange = {
                    if (it.length <= 2) {
                        mm = it.filter { c -> c.isDigit() }
                        // Se o campo MÊS tem 2 dígitos, move o foco para o ANO
                        if (mm.length == 2) {
                            anoFocus.requestFocus()
                        }
                    }
                },
                label = { Text("MES") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(mesFocus) // Associa o requester
            )
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedTextField(
                value = aaaa,
                onValueChange = {
                    if (it.length <= 4) {
                        aaaa = it.filter { c -> c.isDigit() }
                        // Se o campo ANO tem 4 dígitos, limpa o foco (esconde o teclado)
                        if (aaaa.length == 4) {
                            focusManager.clearFocus()
                        }
                    }
                },
                label = { Text("ANO") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .weight(1.5f)
                    .focusRequester(anoFocus) // Associa o requester
            )
        }

        validationError?.let {
            Text(
                text = it,
                color = Color.Red,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            // Limpa o foco para esconder o teclado ao clicar no botão
            focusManager.clearFocus()

            validationError = null
            diaDoZodiaco = ""
            diaDaSemana = ""

            val diaInt = dd.toIntOrNull()
            val mesInt = mm.toIntOrNull()
            val anoInt = aaaa.toIntOrNull()

            if (diaInt == null || mesInt == null || anoInt == null) {
                validationError = "Por favor, preencha todos os campos da data."
            } else {
                val bissexto = VeSeEhBissexto(anoInt)
                val erroValidacao = validaData(diaInt, mesInt, anoInt, bissexto)

                if (erroValidacao != null) {
                    validationError = erroValidacao
                } else {
                    diaDoZodiaco = calculaDiaDaSemana(diaInt, mesInt, anoInt, bissexto)
                }
            }

            if (dd == "99") {
                diaDaSemana = "DOMINGO $aaaa"
            }
        }) {
            Text("Calcular")
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "O DIA DA SEMANA É ",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = diaDoZodiaco,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "    ",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = diaDaSemana,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

fun validaData(dd: Int, mm: Int, aaaa: Int, bissexto: Char): String? {
    if (aaaa < 1 || aaaa > 2500) {
        return "ano invalido - informe um ano maior que 0 e menor que 2500"
    }
    if (mm < 1 || mm > 12) {
        return "mes invalido"
    }
    if (dd < 1 || dd > 31) {
        return "informe um dia valido"
    }
    if (mm == 2 && dd > 29) {
        return "dia invalido"
    }
    if (mm == 2 && bissexto == 'N' && dd > 28) {
        return "dia invalido"
    }
    val mesesCom30Dias = listOf(4, 6, 9, 11)
    if (mm in mesesCom30Dias && dd > 30) {
        return "dia invalido."
    }
    return null
}

fun calculaDiaDaSemana(dd: Int, mm: Int, aaaa: Int, bissexto: Char): String {
    var anoinicial = 0
    var diasemana = 6
    var mutableAaaa = aaaa

    while (mutableAaaa >= 400) {
        mutableAaaa -= 400
    }

    while (anoinicial < mutableAaaa) {
        diasemana += 1
        anoinicial += 1

        if (VeSeEhBissexto(anoinicial) == 'S') {
            diasemana += 1
        }
    }

    while (diasemana > 6) {
        diasemana -= 7
    }

    diasemana += 1
    diasemana += dd

    when (mm) {
        2 -> diasemana += 3
        3 -> diasemana += 3
        4 -> diasemana += 6
        5 -> diasemana += 1
        6 -> diasemana += 4
        7 -> diasemana += 6
        8 -> diasemana += 2
        9 -> diasemana += 5
        10 -> diasemana += 7 // Embora seja 0 mod 7, mantendo a lógica original
        11 -> diasemana += 3
        12 -> diasemana += 5
    }

    if (VeSeEhBissexto(aaaa) == 'S' && mm < 3) {
        diasemana -= 1
    }

    // Simplificando o cálculo do dia da semana final
    val diaFinal = diasemana % 7

    return when (diaFinal) {
        1 -> " DOMINGO  "
        2 -> " SEGUNDA FEIRA  "
        3 -> " TERÇA FEIRA   "
        4 -> " QUARTA FEIRA  "
        5 -> " QUINTA FEIRA   "
        6 -> " SEXTA FEIRA  "
        0 -> " SABADO   " // Ajustado de 7 para 0, que é o resultado de (diasemana % 7) para sábado
        else -> " dia da semana não calculado: $diaFinal "
    }
}

fun VeSeEhBissexto(aaaa: Int): Char {
    return if (aaaa % 4 != 0 || (aaaa % 100 == 0 && aaaa % 400 != 0)) {
        'N'
    } else {
        'S'
    }
}

@Preview(showBackground = true)
@Composable
fun ZodiacoScreenPreview() {
    DIASEMANA5Theme {
        ZodiacoScreen()
    }
}