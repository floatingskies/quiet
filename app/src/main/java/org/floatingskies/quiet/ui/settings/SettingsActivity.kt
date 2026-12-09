package org.floatingskies.quiet.ui.settings

import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import org.floatingskies.quiet.App
import org.floatingskies.quiet.R
import org.floatingskies.quiet.databinding.ActivitySettingsBinding
import org.floatingskies.quiet.util.PhoneUtils
import org.floatingskies.quiet.util.PrefsManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Locale

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener { finish() }

        val prefs = App.instance.prefs

        binding.txtTemaSelecionado.text = textoTema(prefs.tema)
        binding.cardTema.setOnClickListener { mostrarDialogTema() }

        // Protection toggle
        binding.switchProtecao.isChecked = prefs.protecaoAtiva
        binding.switchProtecao.setOnCheckedChangeListener { _, checked ->
            prefs.protecaoAtiva = checked
        }

        // Block hidden numbers
        binding.switchOcultos.isChecked = prefs.bloquearOcultos
        binding.switchOcultos.setOnCheckedChangeListener { _, checked ->
            prefs.bloquearOcultos = checked
        }

        // Block international numbers
        binding.switchInternacionais.isChecked = prefs.bloquearInternacionais
        binding.switchInternacionais.setOnCheckedChangeListener { _, checked ->
            prefs.bloquearInternacionais = checked
        }

        // Emergency bypass
        binding.switchEmergencia.isChecked = prefs.emergencyBypass
        binding.switchEmergencia.setOnCheckedChangeListener { _, checked ->
            prefs.emergencyBypass = checked
        }

        // Notify on block
        binding.switchNotificar.isChecked = prefs.notificarBloqueio
        binding.switchNotificar.setOnCheckedChangeListener { _, checked ->
            prefs.notificarBloqueio = checked
        }

        // Night schedule toggle
        binding.switchHorarioNoturno.isChecked = prefs.horarioNoturnoAtivo
        binding.switchHorarioNoturno.setOnCheckedChangeListener { _, checked ->
            prefs.horarioNoturnoAtivo = checked
            binding.cardHorarioDetalhe.visibility = if (checked) android.view.View.VISIBLE else android.view.View.GONE
        }

        // Night schedule detail: show current times and click to edit
        binding.cardHorarioDetalhe.visibility = if (prefs.horarioNoturnoAtivo) android.view.View.VISIBLE else android.view.View.GONE
        binding.txtHorarioNoturno.text = formatarHorario(
            prefs.horarioNoturnoInicio,
            prefs.horarioNoturnoInicioMinuto,
            prefs.horarioNoturnoFim,
            prefs.horarioNoturnoFimMinuto
        )
        binding.cardHorarioDetalhe.setOnClickListener { mostrarDialogHorario() }

        // Block prefix
        binding.txtPrefixoStatus.text = if (prefs.bloquearPrefixos.isNullOrBlank()) {
            getString(R.string.cfg_prefixo_nenhum)
        } else {
            getString(R.string.cfg_prefixo_ativo, prefs.bloquearPrefixos)
        }
        binding.cardPrefixo.setOnClickListener { mostrarDialogPrefixo() }

        atualizarResumoNumerosBloqueados()
        binding.cardNumerosBloqueados.setOnClickListener { mostrarDialogNumerosBloqueados() }

        // Version info
        binding.txtVersao.text = getString(R.string.cfg_versao)
    }

    private fun mostrarDialogHorario() {
        val prefs = App.instance.prefs
        val seletorInicio = TimePickerDialog(
            this,
            { _, horaInicio, minutoInicio ->
                val seletorFim = TimePickerDialog(
                    this,
                    { _, horaFim, minutoFim ->
                        if (horaInicio == horaFim && minutoInicio == minutoFim) {
                            MaterialAlertDialogBuilder(this)
                                .setMessage(R.string.cfg_horario_intervalo)
                                .setPositiveButton(R.string.ok, null)
                                .show()
                        } else {
                            prefs.horarioNoturnoInicio = horaInicio
                            prefs.horarioNoturnoInicioMinuto = minutoInicio
                            prefs.horarioNoturnoFim = horaFim
                            prefs.horarioNoturnoFimMinuto = minutoFim
                            binding.txtHorarioNoturno.text = formatarHorario(
                                horaInicio, minutoInicio, horaFim, minutoFim
                            )
                        }
                    },
                    prefs.horarioNoturnoFim,
                    prefs.horarioNoturnoFimMinuto,
                    android.text.format.DateFormat.is24HourFormat(this)
                ).apply {
                    setTitle(getString(R.string.cfg_horario_fim))
                }
                seletorFim.show()
            },
            prefs.horarioNoturnoInicio,
            prefs.horarioNoturnoInicioMinuto,
            android.text.format.DateFormat.is24HourFormat(this)
        ).apply {
            setTitle(getString(R.string.cfg_horario_inicio))
        }
        seletorInicio.show()
    }

    private fun mostrarDialogPrefixo() {
        val prefs = App.instance.prefs
        val view = layoutInflater.inflate(R.layout.dialog_prefixo, null)
        val edtPrefixos = view.findViewById<EditText>(R.id.edtPrefixos)
        edtPrefixos.setText(prefs.bloquearPrefixos ?: "")

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(R.string.cfg_prefixo_titulo)
            .setMessage(R.string.cfg_prefixo_mensagem)
            .setView(view)
            .setPositiveButton(R.string.salvar, null)
            .setNegativeButton(R.string.cancelar, null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val texto = edtPrefixos.text.toString().trim()
                val prefixos = if (texto.isBlank()) emptyList() else {
                    texto.split(Regex("[,;\\s]+"))
                }
                if (prefixos.any { !it.matches(Regex("\\d{2}")) }) {
                    edtPrefixos.error = getString(R.string.cfg_prefixo_invalido)
                    return@setOnClickListener
                }
                val salvos = prefixos.distinct()
                prefs.bloquearPrefixos = salvos.takeIf { it.isNotEmpty() }?.joinToString(",")
                binding.txtPrefixoStatus.text = if (salvos.isEmpty()) {
                    getString(R.string.cfg_prefixo_nenhum)
                } else {
                    getString(R.string.cfg_prefixo_ativo, salvos.joinToString(", "))
                }
            }
        }
        dialog.show()
    }

    private fun mostrarDialogTema() {
        val opcoes = arrayOf(
            getString(R.string.cfg_tema_sistema),
            getString(R.string.cfg_tema_claro),
            getString(R.string.cfg_tema_escuro)
        )
        val valores = arrayOf(
            PrefsManager.TEMA_SISTEMA,
            PrefsManager.TEMA_CLARO,
            PrefsManager.TEMA_ESCURO
        )
        val selecionado = valores.indexOf(App.instance.prefs.tema).coerceAtLeast(0)
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.cfg_tema_dialogo)
            .setSingleChoiceItems(opcoes, selecionado) { dialog, which ->
                val tema = valores[which]
                App.instance.prefs.tema = tema
                binding.txtTemaSelecionado.text = textoTema(tema)
                AppCompatDelegate.setDefaultNightMode(PrefsManager.modoNoturno(tema))
                dialog.dismiss()
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    private fun textoTema(tema: String): String = when (tema) {
        PrefsManager.TEMA_CLARO -> getString(R.string.cfg_tema_claro)
        PrefsManager.TEMA_ESCURO -> getString(R.string.cfg_tema_escuro)
        else -> getString(R.string.cfg_tema_sistema)
    }

    private fun atualizarResumoNumerosBloqueados() {
        val numeros = App.instance.prefs.numerosBloqueados
            ?.split(",")
            ?.filter { it.isNotBlank() }
            .orEmpty()
        binding.txtNumerosBloqueados.text = if (numeros.isEmpty()) {
            getString(R.string.cfg_numeros_bloqueados_vazio)
        } else {
            getString(R.string.cfg_numeros_bloqueados_ativo, numeros.size)
        }
    }

    private fun mostrarDialogNumerosBloqueados() {
        val entrada = EditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
            setText(App.instance.prefs.numerosBloqueados.orEmpty())
            hint = getString(R.string.cfg_numeros_bloqueados)
            minLines = 2
        }
        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(R.string.cfg_numeros_bloqueados_titulo)
            .setMessage(R.string.cfg_numeros_bloqueados_mensagem)
            .setView(entrada)
            .setPositiveButton(R.string.salvar, null)
            .setNegativeButton(R.string.cancelar, null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val texto = entrada.text.toString().trim()
                val partes = if (texto.isBlank()) emptyList() else {
                    texto.split(Regex("[,;\\n]+")).map(String::trim)
                }
                val normalizados = partes.map(PhoneUtils::normalizar)
                val validos = normalizados.all { it.length in 10..15 }
                if (!validos) {
                    entrada.error = getString(R.string.cfg_numeros_bloqueados_invalido)
                    return@setOnClickListener
                }
                App.instance.prefs.numerosBloqueados =
                    normalizados.distinct().takeIf { it.isNotEmpty() }?.joinToString(",")
                atualizarResumoNumerosBloqueados()
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun formatarHorario(inicioHora: Int, inicioMinuto: Int, fimHora: Int, fimMinuto: Int): String =
        String.format(
            Locale.getDefault(),
            "%02d:%02d - %02d:%02d",
            inicioHora,
            inicioMinuto,
            fimHora,
            fimMinuto
        )
}