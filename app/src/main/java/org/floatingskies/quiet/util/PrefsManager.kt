package org.floatingskies.quiet.util

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate

/**
 * Gerencia preferências persistentes do app.
 */
class PrefsManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("bloqueador_prefs", Context.MODE_PRIVATE)

    // ===== Configurações =====
    var bloquearOcultos: Boolean
        get() = prefs.getBoolean(KEY_BLOQUEAR_OCULTOS, true)
        set(value) = prefs.edit().putBoolean(KEY_BLOQUEAR_OCULTOS, value).apply()

    var protecaoAtiva: Boolean
        get() = prefs.getBoolean(KEY_PROTECAO_ATIVA, true) &&
            protecaoPausadaAte <= System.currentTimeMillis()
        set(value) = prefs.edit()
            .putBoolean(KEY_PROTECAO_ATIVA, value)
            .putLong(KEY_PROTECAO_PAUSADA_ATE, 0L)
            .apply()

    val protecaoPausadaAte: Long
        get() = prefs.getLong(KEY_PROTECAO_PAUSADA_ATE, 0L)

    fun pausarProtecaoPor(duracaoMillis: Long) {
        prefs.edit()
            .putBoolean(KEY_PROTECAO_ATIVA, true)
            .putLong(KEY_PROTECAO_PAUSADA_ATE, System.currentTimeMillis() + duracaoMillis)
            .apply()
    }

    var tema: String
        get() = prefs.getString(KEY_TEMA, TEMA_SISTEMA) ?: TEMA_SISTEMA
        set(value) = prefs.edit().putString(KEY_TEMA, value).apply()

    var onboardingConcluido: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDING, value).apply()

    var ativado: Boolean
        get() = prefs.getBoolean(KEY_ATIVADO, false)
        set(value) = prefs.edit().putBoolean(KEY_ATIVADO, value).apply()

    var codigoAtivacao: String?
        get() = prefs.getString(KEY_CODIGO_ATIVACAO, null)
        set(value) = prefs.edit().putString(KEY_CODIGO_ATIVACAO, value).apply()

    var dataAtivacao: Long
        get() = prefs.getLong(KEY_DATA_ATIVACAO, 0L)
        set(value) = prefs.edit().putLong(KEY_DATA_ATIVACAO, value).apply()

    var emailAtivacao: String?
        get() = prefs.getString(KEY_EMAIL_ATIVACAO, null)
        set(value) = prefs.edit().putString(KEY_EMAIL_ATIVACAO, value).apply()

    var primeiroUso: Boolean
        get() = prefs.getBoolean(KEY_PRIMEIRO_USO, true)
        set(value) = prefs.edit().putBoolean(KEY_PRIMEIRO_USO, value).apply()

    // ===== Anti-scam settings =====
    var bloquearInternacionais: Boolean
        get() = prefs.getBoolean(KEY_BLOQUEAR_INTERNACIONAIS, false)
        set(value) = prefs.edit().putBoolean(KEY_BLOQUEAR_INTERNACIONAIS, value).apply()

    var horarioNoturnoAtivo: Boolean
        get() = prefs.getBoolean(KEY_HORARIO_NOTURNO, false)
        set(value) = prefs.edit().putBoolean(KEY_HORARIO_NOTURNO, value).apply()

    var horarioNoturnoInicio: Int  // hour 0-23, default 22
        get() = prefs.getInt(KEY_HR_INICIO, 22)
        set(value) = prefs.edit().putInt(KEY_HR_INICIO, value).apply()

    var horarioNoturnoFim: Int  // hour 0-23, default 7
        get() = prefs.getInt(KEY_HR_FIM, 7)
        set(value) = prefs.edit().putInt(KEY_HR_FIM, value).apply()

    var horarioNoturnoInicioMinuto: Int
        get() = prefs.getInt(KEY_MIN_INICIO, 0)
        set(value) = prefs.edit().putInt(KEY_MIN_INICIO, value.coerceIn(0, 59)).apply()

    var horarioNoturnoFimMinuto: Int
        get() = prefs.getInt(KEY_MIN_FIM, 0)
        set(value) = prefs.edit().putInt(KEY_MIN_FIM, value.coerceIn(0, 59)).apply()

    var notificarBloqueio: Boolean
        get() = prefs.getBoolean(KEY_NOTIFICAR_BLOQUEIO, false)
        set(value) = prefs.edit().putBoolean(KEY_NOTIFICAR_BLOQUEIO, value).apply()

    var emergencyBypass: Boolean
        get() = prefs.getBoolean(KEY_EMERGENCY_BYPASS, true)
        set(value) = prefs.edit().putBoolean(KEY_EMERGENCY_BYPASS, value).apply()

    var bloquearPrefixos: String?  // comma-separated DDD codes, e.g. "11,21,31"
        get() = prefs.getString(KEY_BLOQUEAR_PREFIXOS, null)
        set(value) = prefs.edit().putString(KEY_BLOQUEAR_PREFIXOS, value).apply()

    var numerosBloqueados: String?
        get() = prefs.getString(KEY_NUMEROS_BLOQUEADOS, null)
        set(value) = prefs.edit().putString(KEY_NUMEROS_BLOQUEADOS, value).apply()

    companion object {
        const val TEMA_SISTEMA = "system"
        const val TEMA_CLARO = "light"
        const val TEMA_ESCURO = "dark"

        fun modoNoturno(tema: String): Int = when (tema) {
            TEMA_CLARO -> AppCompatDelegate.MODE_NIGHT_NO
            TEMA_ESCURO -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }

        private const val KEY_BLOQUEAR_OCULTOS = "bloquear_ocultos"
        private const val KEY_PROTECAO_ATIVA = "protecao_ativa"
        private const val KEY_PROTECAO_PAUSADA_ATE = "protecao_pausada_ate"
        private const val KEY_TEMA = "tema"
        private const val KEY_ONBOARDING = "onboarding_concluido"
        private const val KEY_ATIVADO = "ativado"
        private const val KEY_CODIGO_ATIVACAO = "codigo_ativacao"
        private const val KEY_DATA_ATIVACAO = "data_ativacao"
        private const val KEY_EMAIL_ATIVACAO = "email_ativacao"
        private const val KEY_PRIMEIRO_USO = "primeiro_uso"
        private const val KEY_BLOQUEAR_INTERNACIONAIS = "bloquear_internacionais"
        private const val KEY_HORARIO_NOTURNO = "horario_noturno_ativo"
        private const val KEY_HR_INICIO = "horario_noturno_inicio"
        private const val KEY_HR_FIM = "horario_noturno_fim"
        private const val KEY_MIN_INICIO = "horario_noturno_inicio_minuto"
        private const val KEY_MIN_FIM = "horario_noturno_fim_minuto"
        private const val KEY_NOTIFICAR_BLOQUEIO = "notificar_bloqueio"
        private const val KEY_EMERGENCY_BYPASS = "emergency_bypass"
        private const val KEY_BLOQUEAR_PREFIXOS = "bloquear_prefixos"
        private const val KEY_NUMEROS_BLOQUEADOS = "numeros_bloqueados"
    }
}