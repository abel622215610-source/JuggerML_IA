package com.example.juggerml_ia_generativa.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Modelo de ejemplo provisional para visualizar la lista hasta enlazar con vuestra entidad/BD
data class EnfrentamientoItem(
    val id: String,
    val titulo: String,
    val tipo: String, // "Partido" o "Duelo"
    val detalle: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnfrentamientosScreen(
    enfrentamientos: List<EnfrentamientoItem> = emptyList(),
    onCreateMatch: () -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    onSettings: () -> Unit = {}
) {
    val context = LocalContext.current

    // Estado del filtro desplegable ("Todo", "Partidos", "Duelos")
    val opcionesFiltro = listOf("Todo", "Partidos", "Duelos")
    var filtroSeleccionado by remember { mutableStateOf("Todo") }
    var menuDesplegado by remember { mutableStateOf(false) }

    // Lista filtrada según la opción elegida
    val listaFiltrada = remember(enfrentamientos, filtroSeleccionado) {
        when (filtroSeleccionado) {
            "Partidos" -> enfrentamientos.filter { it.tipo.equals("Partido", ignoreCase = true) }
            "Duelos" -> enfrentamientos.filter { it.tipo.equals("Duelo", ignoreCase = true) }
            else -> enfrentamientos
        }
    }

    // En esta pantalla la pestaña activa en la barra inferior es Home (1) o puede marcarse según vuestro flujo
    var selectedTab by remember { mutableIntStateOf(1) }

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                selectedTab = selectedTab,
                onTabSelected = { index ->
                    when (index) {
                        0 -> Toast.makeText(context, "Por implementar", Toast.LENGTH_SHORT).show()
                        1 -> {
                            selectedTab = 1
                            onNavigateToHome()
                        }
                        2 -> onSettings()
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // 1. CABECERA: Título "Enfrentamientos" + botón explícito para volver a Home
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Enfrentamientos",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedButton(
                    onClick = onNavigateToHome,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "< Home",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. BOTONES DE ACCIÓN: "Crear Duelo" y "Crear Partido"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        Toast.makeText(context, "Por implementar", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6A1B9A), // Morado similar al boceto
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Crear Duelo",
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onCreateMatch, // Salta a la pantalla ya desarrollada que crea partidos
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0288D1), // Azul similar al boceto
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Crear Partido",
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. CONTENEDOR PRINCIPAL: "Lista de enfrentamientos", filtro y listado
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                ) {
                    // Cabecera interna con título y selector desplegable ("Todo")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Lista de enfrentamientos",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        ExposedDropdownMenuBox(
                            expanded = menuDesplegado,
                            onExpandedChange = { menuDesplegado = !menuDesplegado },
                            modifier = Modifier.width(125.dp)
                        ) {
                            OutlinedTextField(
                                value = filtroSeleccionado,
                                onValueChange = {},
                                readOnly = true,
                                singleLine = true,
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuDesplegado)
                                },
                                modifier = Modifier
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                                textStyle = LocalTextStyle.current.copy(fontSize = 14.sp)
                            )

                            ExposedDropdownMenu(
                                expanded = menuDesplegado,
                                onDismissRequest = { menuDesplegado = false }
                            ) {
                                opcionesFiltro.forEach { opcion ->
                                    DropdownMenuItem(
                                        text = { Text(opcion) },
                                        onClick = {
                                            filtroSeleccionado = opcion
                                            menuDesplegado = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Listado de enfrentamientos (vacio o poblado desde BD)
                    if (listaFiltrada.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No hay enfrentamientos registrados",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(listaFiltrada, key = { it.id }) { item ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = item.titulo,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 15.sp
                                        )
                                        Text(
                                            text = "${item.tipo} · ${item.detalle}",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun EnfrentamientosScreenPreview() {
    val datosPrueba = listOf(
        EnfrentamientoItem("1", "HELLSING vs Equipo Rival", "Partido", "Viernes · 18:30"),
        EnfrentamientoItem("2", "Duelo de Pompfen", "Duelo", "Domingo · 11:00")
    )
    MaterialTheme {
        EnfrentamientosScreen(enfrentamientos = datosPrueba)
    }
}