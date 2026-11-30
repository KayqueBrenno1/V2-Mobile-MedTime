package com.example.v2_medtime.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.LinkOff
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.v2_medtime.screens.components.BackgroundPadrao

private val AzulPrincipalPerfil = Color(0xFF1592D0)
private val TextoEscuroPerfil = Color(0xFF0F172A)
private val TextoSecundarioPerfil = Color(0xFF64748B)
private val VermelhoDesvincular = Color(0xFFDC2626)
private val FundoVermelhoSuave = Color(0xFFFEE2E2)
private val BordaVermelhoSuave = Color(0xFFFECACA)

@Composable
fun PerfilPacienteScreen(
    paciente: PacienteVinculado,
    onVoltar: () -> Unit,
    onDesvincularPaciente: (PacienteVinculado) -> Unit,
    desvinculando: Boolean = false,
    email: String? = paciente.email,
    telefone: String? = paciente.telefone,
    cpf: String? = paciente.cpf,
    dataNascimento: String? = paciente.dataNascimento,
    modifier: Modifier = Modifier
) {
    var mostrarDialogoDesvincular by remember { mutableStateOf(false) }

    if (mostrarDialogoDesvincular) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoDesvincular = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    text = "Desvincular paciente?",
                    color = TextoEscuroPerfil,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Você deixará de acompanhar a agenda, o estoque e o histórico de ${paciente.nome}.",
                    color = TextoSecundarioPerfil,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarDialogoDesvincular = false
                        onDesvincularPaciente(paciente)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VermelhoDesvincular,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Desvincular",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { mostrarDialogoDesvincular = false }
                ) {
                    Text(
                        text = "Cancelar",
                        color = TextoSecundarioPerfil,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF3F8FD))
    ) {
        BackgroundPadrao()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Barra superior
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(enabled = !desvinculando, onClick = onVoltar),
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 2.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Voltar",
                                tint = TextoEscuroPerfil,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFE0F1FC)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Group,
                                contentDescription = null,
                                tint = AzulPrincipalPerfil,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Perfil do paciente",
                                color = AzulPrincipalPerfil,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // 2. Cartão principal com avatar e nome
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AvatarCircularUsuario(
                            nome = paciente.nome,
                            fotoModel = paciente.fotoUrl,
                            tamanho = 92
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = paciente.nome,
                            color = TextoEscuroPerfil,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Paciente acompanhado",
                            color = TextoSecundarioPerfil,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // 3. Informações do vínculo
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = "Informações",
                            color = TextoEscuroPerfil,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        LinhaInfoPaciente(
                            icone = Icons.Outlined.PersonOutline,
                            rotulo = "Nome",
                            valor = paciente.nome
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = Color(0xFFF1F5F9)
                        )
                        LinhaInfoPaciente(
                            icone = Icons.Outlined.Email,
                            rotulo = "E-mail",
                            valor = email?.takeIf { it.isNotBlank() } ?: "Não informado"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = Color(0xFFF1F5F9)
                        )
                        LinhaInfoPaciente(
                            icone = Icons.Outlined.Phone,
                            rotulo = "Telefone",
                            valor = telefone?.takeIf { it.isNotBlank() } ?: "Não informado"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = Color(0xFFF1F5F9)
                        )
                        LinhaInfoPaciente(
                            icone = Icons.Outlined.Badge,
                            rotulo = "Cpf",
                            valor = cpf?.takeIf { it.isNotBlank() } ?: "Não informado"
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = Color(0xFFF1F5F9)
                        )
                        LinhaInfoPaciente(
                            icone = Icons.Outlined.Cake,
                            rotulo = "Data de nascimento",
                            valor = dataNascimento?.takeIf { it.isNotBlank() } ?: "Não informado"
                        )
                    }
                }
            }

            // 4. Card de desvinculação
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 18.dp)
                    ) {
                        Text(
                            text = "Gerenciar vínculo",
                            color = TextoEscuroPerfil,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Ao desvincular, este paciente sairá da sua lista e você não receberá mais atualizações sobre as doses dele.",
                            color = TextoSecundarioPerfil,
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = !desvinculando) {
                                    mostrarDialogoDesvincular = true
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = FundoVermelhoSuave,
                            border = BorderStroke(1.dp, BordaVermelhoSuave)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 13.dp, horizontal = 16.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (desvinculando) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = VermelhoDesvincular
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Outlined.LinkOff,
                                        contentDescription = "Desvincular paciente",
                                        tint = VermelhoDesvincular,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (desvinculando) "Desvinculando..." else "Desvincular paciente",
                                    color = VermelhoDesvincular,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LinhaInfoPaciente(
    icone: ImageVector,
    rotulo: String,
    valor: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFE5F3FD)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icone,
                contentDescription = null,
                tint = AzulPrincipalPerfil,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = rotulo,
                color = TextoSecundarioPerfil,
                fontSize = 12.sp
            )
            Text(
                text = valor,
                color = TextoEscuroPerfil,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}