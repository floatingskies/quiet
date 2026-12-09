package org.floatingskies.quiet

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.floatingskies.quiet.databinding.ActivityMainBinding
import org.floatingskies.quiet.ui.blocked.BlockedCallsActivity
import org.floatingskies.quiet.ui.settings.SettingsActivity
import org.floatingskies.quiet.ui.whitelist.WhitelistActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        atualizarStatus()
        configurarCliques()
    }

    override fun onResume() {
        super.onResume()
        atualizarStatus()
    }

    private fun atualizarStatus() {
        val prefs = App.instance.prefs

        // Toggle de proteção
        binding.switchProtecao.setOnCheckedChangeListener(null)
        binding.switchProtecao.isChecked = prefs.protecaoAtiva
        binding.switchProtecao.setOnCheckedChangeListener { _, isChecked ->
            prefs.protecaoAtiva = isChecked
            atualizarCardStatus()
        }
        atualizarCardStatus()

        // Contadores
        lifecycleScope.launch {
            val db = App.instance.database
            val whitelist = withContext(Dispatchers.IO) { db.whitelistDao().listarTodos() }
            val bloqueadas = withContext(Dispatchers.IO) { db.blockedCallDao().contar() }
            val bloqueadasHoje = withContext(Dispatchers.IO) { db.blockedCallDao().contarHoje() }

            binding.txtWhitelistCount.text = "${whitelist.size}"
            binding.txtBlockedToday.text = "$bloqueadasHoje"

            binding.txtBlockedCount.text = if (bloqueadas == 0) {
                getString(R.string.dash_card_blocked_desc)
            } else {
                "$bloqueadas ${getString(R.string.dash_blocked_total)}"
            }
        }
    }

    private fun atualizarCardStatus() {
        val prefs = App.instance.prefs
        val agora = System.currentTimeMillis()
        val pausada = prefs.protecaoPausadaAte > agora
        binding.btnPausarProtecao.visibility =
            if (prefs.protecaoAtiva || pausada) View.VISIBLE else View.GONE

        if (pausada) {
            binding.cardStatus.setCardBackgroundColor(ContextCompat.getColor(this, R.color.bg_card_destaque))
            binding.cardStatus.strokeColor = ContextCompat.getColor(this, R.color.amarelo)
            binding.txtStatus.text = getString(R.string.dash_status_pausado)
            binding.txtStatus.setTextColor(ContextCompat.getColor(this, R.color.amarelo))
            val horarioRetorno = SimpleDateFormat("HH:mm", Locale.getDefault())
                .format(Date(prefs.protecaoPausadaAte))
            binding.txtStatusDesc.text = getString(R.string.dash_status_pausado_ate, horarioRetorno)
            binding.btnPausarProtecao.setText(R.string.dash_retomar_protecao)
        } else if (prefs.protecaoAtiva) {
            binding.cardStatus.setCardBackgroundColor(ContextCompat.getColor(this, R.color.ativo_verde))
            binding.cardStatus.strokeColor = ContextCompat.getColor(this, R.color.ativo_verde_borda)
            binding.txtStatus.text = getString(R.string.dash_status_ativo)
            binding.txtStatus.setTextColor(ContextCompat.getColor(this, R.color.verde))
            binding.txtStatusDesc.text = getString(R.string.dash_status_bloqueando)
            binding.btnPausarProtecao.setText(R.string.dash_pausar_protecao)
        } else {
            binding.cardStatus.setCardBackgroundColor(ContextCompat.getColor(this, R.color.inativo_vermelho))
            binding.cardStatus.strokeColor = ContextCompat.getColor(this, R.color.inativo_vermelho_borda)
            binding.txtStatus.text = getString(R.string.dash_status_inativo)
            binding.txtStatus.setTextColor(ContextCompat.getColor(this, R.color.vermelho))
            binding.txtStatusDesc.text = getString(R.string.dash_status_livre)
        }
    }

    private fun configurarCliques() {
        binding.cardWhitelist.setOnClickListener {
            startActivity(Intent(this, WhitelistActivity::class.java))
        }
        binding.cardBlocked.setOnClickListener {
            startActivity(Intent(this, BlockedCallsActivity::class.java))
        }
        binding.cardConfig.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        binding.btnPausarProtecao.setOnClickListener {
            val prefs = App.instance.prefs
            if (prefs.protecaoPausadaAte > System.currentTimeMillis()) {
                prefs.protecaoAtiva = true
                atualizarStatus()
            } else {
                val opcoes = arrayOf(
                    getString(R.string.dash_pausa_1h),
                    getString(R.string.dash_pausa_8h),
                    getString(R.string.dash_pausa_24h)
                )
                val duracoes = longArrayOf(60L, 8 * 60L, 24 * 60L)
                MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.dash_pausa_titulo)
                    .setItems(opcoes) { _, escolha ->
                        prefs.pausarProtecaoPor(duracoes[escolha] * 60_000L)
                        atualizarStatus()
                    }
                    .setNegativeButton(R.string.cancelar, null)
                    .show()
            }
        }
    }
}