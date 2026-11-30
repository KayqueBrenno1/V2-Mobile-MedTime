package com.example.v2_medtime.utils

import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

fun formatarErroRede(
    e: Throwable,
    mensagemPadrao: String = "Erro inesperado ao conectar com o servidor."
): String {
    val causas = generateSequence(e) { it.cause }.toList()
    val mensagem = e.message.orEmpty()

    return when {
        causas.any { it is UnknownHostException || it is ConnectException } ||
                mensagem.contains("Unable to resolve host", ignoreCase = true) ||
                mensagem.contains("Failed to connect", ignoreCase = true) -> {
            "Sem conexão com a internet. Verifique seu Wi-Fi ou dados móveis."
        }

        causas.any { it is SocketTimeoutException } ||
                mensagem.contains("timeout", ignoreCase = true) -> {
            "O servidor demorou para responder. Tente novamente."
        }

        else -> mensagem.ifBlank { mensagemPadrao }
    }
}