package se.pensjo.keepringloud

import android.os.Bundle
import android.util.Log
import android.widget.CompoundButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import kotlinx.coroutines.launch
import se.pensjo.keepringloud.data.AppSettings
import se.pensjo.keepringloud.data.SettingsRepository
import se.pensjo.keepringloud.domain.AndroidAudioGateway
import se.pensjo.keepringloud.domain.VolumeEnforcer
import se.pensjo.keepringloud.domain.toActionCode
import se.pensjo.keepringloud.work.WorkScheduler
import java.text.DateFormat
import java.util.Date

class MainActivity : AppCompatActivity() {
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var volumeEnforcer: VolumeEnforcer
    private lateinit var workScheduler: WorkScheduler
    private lateinit var enableMonitoringSwitch: SwitchMaterial
    private lateinit var runCheckNowButton: MaterialButton
    private lateinit var monitoringLabelText: TextView
    private lateinit var lastCheckLabelText: TextView
    private lateinit var lastActionLabelText: TextView
    private var isManualCheckRunning: Boolean = false

    private val enableMonitoringChangedListener =
        CompoundButton.OnCheckedChangeListener { _, isChecked ->
            lifecycleScope.launch {
                settingsRepository.setEnabled(isChecked)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        settingsRepository = SettingsRepository(applicationContext)
        volumeEnforcer = VolumeEnforcer(AndroidAudioGateway(applicationContext))
        workScheduler = WorkScheduler(applicationContext)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        enableMonitoringSwitch = findViewById(R.id.enableMonitoringSwitch)
        runCheckNowButton = findViewById(R.id.runCheckNowButton)
        monitoringLabelText = findViewById(R.id.monitoringLabelText)
        lastCheckLabelText = findViewById(R.id.lastCheckLabelText)
        lastActionLabelText = findViewById(R.id.lastActionLabelText)

        enableMonitoringSwitch.setOnCheckedChangeListener(enableMonitoringChangedListener)
        runCheckNowButton.setOnClickListener {
            runManualCheck()
        }
        renderSettings(AppSettings())

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                settingsRepository.settings.collect { settings ->
                    syncMonitoringState(settings.enabled)
                    renderSettings(settings)
                }
            }
        }
    }

    private fun syncMonitoringState(enabled: Boolean) {
        if (enabled) {
            workScheduler.scheduleMonitoring()
        } else {
            workScheduler.cancelMonitoring()
        }
    }

    private fun renderSettings(settings: AppSettings) {
        if (enableMonitoringSwitch.isChecked != settings.enabled) {
            enableMonitoringSwitch.setOnCheckedChangeListener(null)
            enableMonitoringSwitch.isChecked = settings.enabled
            enableMonitoringSwitch.setOnCheckedChangeListener(enableMonitoringChangedListener)
        }
        runCheckNowButton.isEnabled = !isManualCheckRunning

        val monitoringState = getString(
            if (settings.enabled) R.string.monitoring_state_on else R.string.monitoring_state_off
        )
        monitoringLabelText.text = getString(R.string.monitoring_label, monitoringState)

        val lastCheckValue = settings.lastRunAtEpochMillis
            ?.let(::formatTimestamp)
            ?: getString(R.string.last_check_value_not_run)
        lastCheckLabelText.text = getString(R.string.last_check_label, lastCheckValue)

        val lastActionValue = settings.lastActionCode?.let(::lastActionLabelForCode)
            ?: getString(R.string.last_action_value_no_checks)
        lastActionLabelText.text = getString(R.string.last_action_label, lastActionValue)
    }

    private fun formatTimestamp(epochMillis: Long): String {
        return DateFormat.getDateTimeInstance(
            DateFormat.MEDIUM,
            DateFormat.SHORT
        ).format(Date(epochMillis))
    }

    private fun lastActionLabelForCode(actionCode: String): String {
        val labelResId = when (actionCode) {
            AppSettings.ACTION_RESTORED -> R.string.last_action_restored
            AppSettings.ACTION_NO_CHANGE -> R.string.last_action_no_change
            AppSettings.ACTION_ERROR -> R.string.last_action_error
            else -> R.string.last_action_unknown
        }
        return getString(labelResId)
    }

    private fun runManualCheck() {
        if (isManualCheckRunning) {
            return
        }

        lifecycleScope.launch {
            setManualCheckRunning(true)
            try {
                val result = volumeEnforcer.enforce()
                Log.i(TAG, "Manual ring volume check result: $result")
                settingsRepository.updateRunStatus(
                    lastRunAtEpochMillis = System.currentTimeMillis(),
                    lastActionCode = result.toActionCode()
                )
            } finally {
                setManualCheckRunning(false)
            }
        }
    }

    private fun setManualCheckRunning(isRunning: Boolean) {
        isManualCheckRunning = isRunning
        runCheckNowButton.isEnabled = !isRunning
    }

    companion object {
        private const val TAG = "MainActivity"
    }
}
