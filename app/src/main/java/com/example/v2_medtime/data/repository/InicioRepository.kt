package com.example.v2_medtime.data.repository

import com.example.v2_medtime.data.model.DiaCalendarioItem
import com.example.v2_medtime.data.model.EstoqueResumoItem
import com.example.v2_medtime.data.model.ProximoMedicamentoItem
import com.example.v2_medtime.data.model.StatusDoseHoje
import com.example.v2_medtime.data.remote.RetrofitClient
import com.example.v2_medtime.data.remote.texto
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

interface InicioRepository {
    suspend fun obterDiasCalendario(): Result<List<DiaCalendarioItem>>
    suspend fun obterProximosMedicamentos(diaId: String): Result<List<ProximoMedicamentoItem>>
    suspend fun obterResumoEstoque(): Result<List<EstoqueResumoItem>>
    suspend fun registrarDoseTomada(doseId: Long): Result<Unit>
}

class ApiInicioRepository(
    private val cacheDir: File? = null
) : InicioRepository {

    var idUsuario: Long = 0L
    private val api get() = RetrofitClient.api
    private val dosesPorId = mutableMapOf<Long, Pair<Long, String>>()
    private var proximoIdDose = 0L

    private fun obterTotalReferenciaEstoque(idReceita: Long, quantidadeAtual: Int): Int {
        val dir = cacheDir ?: return quantidadeAtual.coerceAtLeast(1)
        if (idReceita <= 0L) return quantidadeAtual.coerceAtLeast(1)

        val arquivo = File(dir, "medtime_estoque_referencia.json")
        val root = runCatching {
            if (arquivo.exists()) JsonParser.parseString(arquivo.readText()).asJsonObject else JsonObject()
        }.getOrDefault(JsonObject())

        val salvo = runCatching { root.get(idReceita.toString())?.asInt }.getOrNull() ?: 0
        val total = maxOf(salvo, quantidadeAtual).coerceAtLeast(1)

        if (total != salvo && quantidadeAtual > 0) {
            runCatching {
                root.addProperty(idReceita.toString(), total)
                arquivo.writeText(root.toString())
            }
        }

        return total
    }

    private fun extrairImagem(obj: JsonObject): String? {
        val direta = obj.texto("imagem")?.takeIf { it.isNotBlank() }
            ?: obj.texto("imagem_medicamento")?.takeIf { it.isNotBlank() }
        if (direta != null) return direta

        val medElemento = obj.get("medicamento")
        val medObj = when {
            medElemento == null -> null
            medElemento.isJsonObject -> medElemento.asJsonObject
            medElemento.isJsonArray -> medElemento.asJsonArray.firstOrNull()
                ?.takeIf { it.isJsonObject }?.asJsonObject
            else -> null
        }
        return medObj?.texto("imagem")?.takeIf { it.isNotBlank() }
    }

    private fun extrairIdReceita(obj: JsonObject): Long? {
        val direto = obj.texto("id_receita_medica")?.toLongOrNull()
            ?: obj.texto("id")?.toLongOrNull()
        if (direto != null) return direto

        val recElemento = obj.get("receita_medica")
        val recObj = when {
            recElemento == null -> null
            recElemento.isJsonObject -> recElemento.asJsonObject
            recElemento.isJsonArray -> recElemento.asJsonArray.firstOrNull()
                ?.takeIf { it.isJsonObject }?.asJsonObject
            else -> null
        }
        return recObj?.texto("id_receita_medica")?.toLongOrNull()
            ?: recObj?.texto("id")?.toLongOrNull()
    }

    private suspend fun carregarImagensPorReceita(): Map<Long, String> = try {
        val resposta = api.listarReceitas(idUsuario)
        if (resposta.code() == 404) {
            emptyMap()
        } else {
            resposta.objetos("receita_medica", "Não foi possível localizar as receitas.")
                .mapNotNull { dados ->
                    val idReceita = extrairIdReceita(dados) ?: return@mapNotNull null
                    val imagem = extrairImagem(dados) ?: return@mapNotNull null
                    idReceita to imagem
                }
                .toMap()
        }
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        emptyMap()
    }

    override suspend fun obterDiasCalendario(): Result<List<DiaCalendarioItem>> {
        val hoje = LocalDate.now()
        val idioma = Locale.forLanguageTag("pt-BR")
        return Result.success((-2L..2L).map { deslocamento ->
            val dia = hoje.plusDays(deslocamento)
            DiaCalendarioItem(
                id = dia.toString(),
                diaSemana = dia.dayOfWeek.getDisplayName(TextStyle.SHORT, idioma)
                    .trimEnd('.').replaceFirstChar { it.uppercase() },
                diaNumero = dia.dayOfMonth.toString(),
                isHoje = dia == hoje
            )
        })
    }

    override suspend fun obterProximosMedicamentos(diaId: String) = requisitar {
        coroutineScope {
            val fuso = ZoneId.systemDefault()
            val agendaDeferred = async { api.consultarAgenda(idUsuario, diaId, fuso.id) }
            val imagensDeferred = async { carregarImagensPorReceita() }

            val resposta = agendaDeferred.await()
            val agenda = resposta.objetos("agenda", "Não foi possível carregar a agenda.")
            val imagensPorReceita = imagensDeferred.await()
            dosesPorId.clear()

            agenda.mapNotNull { dose ->
                val idReceita = dose.texto("id_receita_medica")?.toLongOrNull() ?: return@mapNotNull null
                val horario = dose.texto("horario_programado") ?: return@mapNotNull null
                val instante = Instant.parse(horario)
                val idDose = ++proximoIdDose
                dosesPorId[idDose] = idReceita to horario

                ProximoMedicamentoItem(
                    id = idDose,
                    medicamentoId = idReceita,
                    nome = dose.texto("nome_medicamento").orEmpty(),
                    concentracao = dose.texto("concentracao").orEmpty(),
                    unidadeMedida = dose.texto("unidade_concentracao").orEmpty(),
                    dosagemTexto = listOfNotNull(dose.texto("dosagem"), dose.texto("tipo_dosagem")).joinToString(" "),
                    horario = instante.atZone(fuso).format(DateTimeFormatter.ofPattern("HH:mm")),
                    horarioProgramado = instante,
                    status = when (dose.texto("status")?.trim()?.uppercase()) {
                        "TOMADO" -> StatusDoseHoje.TOMADO
                        "ATRASADO" -> StatusDoseHoje.ATRASADO
                        else -> StatusDoseHoje.PENDENTE
                    },
                    imagemUrl = extrairImagem(dose) ?: imagensPorReceita[idReceita]
                )
            }
        }
    }

    override suspend fun obterResumoEstoque() = requisitar {
        val resposta = api.consultarEstoque(idUsuario)
        if (resposta.code() == 404) {
            emptyList()
        } else {
            val receitas = api.listarReceitas(idUsuario)
            val idsReceitas = if (receitas.code() == 404) {
                emptyMap()
            } else {
                receitas.objetos("receita_medica", "Não foi possível localizar as receitas.")
                    .associate { it.texto("id_medicamento") to it.texto("id_receita_medica")?.toLongOrNull() }
            }
            resposta.objetos("estoques", "Não foi possível carregar o estoque.").mapNotNull { estoque ->
                val idReceita = idsReceitas[estoque.texto("id_medicamento")] ?: return@mapNotNull null
                val quantidade = estoque.texto("quantidade_em_estoque")?.toBigDecimalOrNull()?.toInt() ?: 0
                EstoqueResumoItem(
                    medicamentoId = idReceita,
                    nome = estoque.texto("nome_medicamento").orEmpty(),
                    atual = quantidade,
                    total = obterTotalReferenciaEstoque(idReceita, quantidade),
                    unidade = estoque.texto("tipo_dosagem").orEmpty()
                )
            }
        }
    }

    override suspend fun registrarDoseTomada(doseId: Long) = requisitar {
        val (idReceita, horario) = dosesPorId[doseId] ?: error("Atualize a agenda antes de registrar a dose.")
        val horarioProgramado = Instant.parse(horario)
        check(!Instant.now().isBefore(horarioProgramado.minusSeconds(30 * 60))) {
            "A dose só pode ser registrada a partir de 30 minutos antes do horário programado."
        }
        val dados = JsonObject().apply { addProperty("horario_programado", horario) }
        api.confirmarIngestao(idReceita, dados).exigirSucesso("Não foi possível registrar a dose.")
    }
}