package com.example.v2_medtime.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.v2_medtime.screens.components.BackgroundPadrao
import com.example.v2_medtime.viewmodel.PerfilViewModel

@Composable
fun ConfiguracoesScreen(
    navController: NavController,
    viewModel: PerfilViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var mostrarDialogoDesativar by remember { mutableStateOf(false) }
    var desativandoConta by remember { mutableStateOf(false) }

    val textoEscuro = Color(0xFF0F172A)
    val textoSecundario = Color(0xFF64748B)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF3F8FD))
    ) {
        BackgroundPadrao()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            // Bloco superior rolável (empurra a seção "Conta" para o final da tela)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 16.dp, bottom = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // Cabeçalho com botão Voltar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable(enabled = !desativandoConta) {
                                navController.popBackStack()
                            },
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 2.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Voltar",
                                tint = textoEscuro,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Text(
                        text = "Configurações",
                        color = textoEscuro,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Seção 1: Segurança e privacidade
                Text(
                    text = "Segurança e privacidade",
                    color = textoEscuro,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(14.dp))

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ConfiguracaoOpcaoCard(
                        icon = Icons.Outlined.Lock,
                        iconeFundo = Color(0xFFE3F7F2),
                        iconeCor = Color(0xFF16A37A),
                        titulo = "Alterar senha",
                        subtitulo = "Atualize sua senha de acesso",
                        onClick = {
                            navController.navigate("alterar_senha")
                        }
                    )

                    ConfiguracaoOpcaoCard(
                        icon = Icons.Outlined.LocationOn,
                        iconeFundo = Color(0xFFE5F3FD),
                        iconeCor = Color(0xFF1592D0),
                        titulo = "Localização",
                        subtitulo = "Gerencie permissões de localização",
                        onClick = {
                            Toast.makeText(
                                context,
                                "Permissões de localização",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                }
            }

            // Bloco inferior fixado na base da tela
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 20.dp)
            ) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = Color(0xFFE2E8F0)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Conta",
                    color = textoEscuro,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !desativandoConta) {
                            mostrarDialogoDesativar = true
                        },
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    shadowElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFDECEC)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Desativar conta",
                                tint = Color(0xFFB91C1C),
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Desativar conta",
                                color = Color(0xFFB91C1C),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Encerrar acesso ao aplicativo",
                                color = textoSecundario,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // Diálogo de confirmação seguro
        if (mostrarDialogoDesativar) {
            AlertDialog(
                onDismissRequest = {
                    if (!desativandoConta) mostrarDialogoDesativar = false
                },
                shape = RoundedCornerShape(24.dp),
                containerColor = Color.White,
                icon = {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(Color(0xFFFDECEC), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            tint = Color(0xFFB91C1C),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                },
                title = {
                    Text(
                        text = "Desativar conta?",
                        color = textoEscuro,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = "Sua conta será desativada e você perderá o acesso ao aplicativo. Deseja realmente continuar?",
                        color = textoSecundario,
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    )
                },
                confirmButton = {
                    Button(
                        enabled = !desativandoConta,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF086FA7),
                            contentColor = Color.White
                        ),
                        onClick = { mostrarDialogoDesativar = false }
                    ) {
                        Text("Cancelar", fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        enabled = !desativandoConta,
                        border = BorderStroke(1.dp, Color(0xFFFECACA)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFFB91C1C)
                        ),
                        onClick = {
                            desativandoConta = true
                            viewModel.desativarConta(
                                onSucesso = {
                                    desativandoConta = false
                                    mostrarDialogoDesativar = false
                                    Toast.makeText(
                                        context,
                                        "Conta desativada com sucesso.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    navController.navigate("boas_vindas") {
                                        popUpTo(0) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                },
                                onErro = { mensagem ->
                                    desativandoConta = false
                                    Toast.makeText(context, mensagem, Toast.LENGTH_LONG).show()
                                }
                            )
                        }
                    ) {
                        if (desativandoConta) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color(0xFFB91C1C)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Desativando...", fontWeight = FontWeight.SemiBold)
                        } else {
                            Text("Sim, desativar", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun ConfiguracaoOpcaoCard(
    icon: ImageVector,
    iconeFundo: Color,
    iconeCor: Color,
    titulo: String,
    subtitulo: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconeFundo),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = titulo,
                    tint = iconeCor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    color = Color(0xFF0F172A),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitulo,
                    color = Color(0xFF64748B),
                    fontSize = 13.sp
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFF64748B),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}