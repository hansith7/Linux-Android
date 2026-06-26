package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.DistroEntity
import com.example.data.DistroRepository
import com.example.data.GeminiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class DistroViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = DistroRepository(database.distroDao())
    private val geminiService = GeminiService()

    // Database flow of all built distros
    val allDistros: StateFlow<List<DistroEntity>> = repository.allItemsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private fun DistroRepository.allItemsFlow() = allDistros

    // Builder Configuration State
    var distroName by mutableStateOf("MyTuxOS")
    var selectedKernel by mutableStateOf("Linux LTS") // Linux, Linux LTS
    var selectedDesktop by mutableStateOf("KDE Plasma") // GNOME, KDE Plasma, LXQt, XFCE, Budgie, Cinnamon
    var driverAutoInstall by mutableStateOf(true)
    var selectedDrivers by mutableStateOf("Generic All-In-One") // Generic All-In-One, NVIDIA Proprietary, AMD/Intel Open-Source
    
    // Package Group Selection States
    var includeDevTools by mutableStateOf(true)
    var includeMediaGaming by mutableStateOf(false)
    var includeOfficeSuite by mutableStateOf(false)
    var includeSecurityTools by mutableStateOf(true)

    // Simulation/Compile States
    var buildState by mutableStateOf("IDLE") // IDLE, BUILDING, SUCCESS, FAILED
    var buildProgress by mutableStateOf(0f)
    var terminalLogs = MutableStateFlow<List<String>>(emptyList())
    var activeBuildId by mutableStateOf<Int?>(null)

    // Detail/Viewer States
    var selectedDistroForDetails by mutableStateOf<DistroEntity?>(null)
    var isGeneratingAiGuide by mutableStateOf(false)

    // Current compilation stats
    var generatedIsoSize = 0
    var generatedChecksum = ""

    fun resetBuilder() {
        distroName = "MyTuxOS"
        selectedKernel = "Linux LTS"
        selectedDesktop = "KDE Plasma"
        driverAutoInstall = true
        selectedDrivers = "Generic All-In-One"
        includeDevTools = true
        includeMediaGaming = false
        includeOfficeSuite = false
        includeSecurityTools = true
        buildState = "IDLE"
        buildProgress = 0f
        terminalLogs.value = emptyList()
        activeBuildId = null
    }

    fun startCompilation() {
        if (distroName.isBlank()) {
            distroName = "TuxDistro"
        }
        buildState = "BUILDING"
        buildProgress = 0f
        terminalLogs.value = emptyList()
        
        viewModelScope.launch {
            simulateCompilationProcess()
        }
    }

    private suspend fun simulateCompilationProcess() {
        val extraPackagesList = mutableListOf<String>()
        if (includeDevTools) extraPackagesList.add("Developer Tools (gcc, git, build-essential)")
        if (includeMediaGaming) extraPackagesList.add("Media & Gaming (steam, vlc, obs-studio)")
        if (includeOfficeSuite) extraPackagesList.add("Office Suite (libreoffice-fresh)")
        if (includeSecurityTools) extraPackagesList.add("Security Tools (gufw, rkhunter)")
        val packagesString = extraPackagesList.joinToString(", ").ifEmpty { "Minimal Base Only" }

        val logsSequence = listOf(
            "[BUILD] Starting bootstrap environment for $distroName...",
            "[SYSTEM] Allocating 16GB temporary compiler swap file...",
            "[DEPS] Downloading core GNU toolchain (gcc, binutils, glibc, GNU bash)...",
            "[SHELL] Setting GNU bash as default interactive system shell (/bin/bash)...",
            "[DEPS] Synchronizing repositories and dependency configurations...",
            "[KERNEL] Downloading official source tarball for Kernel: $selectedKernel...",
            "[KERNEL] Extracting source and setting up .config profile...",
            "[KERNEL] Compiling kernel modules & system map...",
            "[KERNEL] Build progress: 10% [================>                     ]",
            "[KERNEL] Build progress: 24% [======================>               ]",
            "[KERNEL] Build progress: 41% [=============================>        ]",
            "[KERNEL] Build progress: 62% [===================================>  ]",
            "[KERNEL] Build progress: 85% [======================================]",
            "[KERNEL] Compiling core drivers and file system modules (ext4, btrfs, xfs)...",
            "[SYSTEM] Generating initramfs (initial ramdisk image)...",
            "[DRIVERS] Injecting First-Boot driver installer config ($selectedDrivers)...",
            "[DRIVERS] Writing systemd hook: /usr/local/bin/distro-first-boot.sh",
            "[DRIVERS] Writing systemd service: /etc/systemd/system/distro-first-boot.service",
            "[DE] Downloading Desktop Packages for: $selectedDesktop...",
            "[DE] Extracting graphics assets, themes, and icon sets...",
            "[DE] Setting up display manager (SDDM/GDM/LightDM)...",
            "[DE] Injecting default $selectedDesktop user interface profile...",
            "[PACKAGES] Injecting additional packages: $packagesString...",
            "[SYSTEM] Structuring live root filesystem layout...",
            "[SYSTEM] Cleaning compiler workspace & temporary cache files...",
            "[ISO] Squashing filesystem (mksquashfs)...",
            "[ISO] Mastering final ISO image container: ${distroName.lowercase().replace(" ", "_")}-1.0.iso...",
            "[ISO] Calculating SHA256 integrity checksum...",
            "[SUCCESS] Custom Linux distribution built successfully!"
        )

        val totalSteps = logsSequence.size
        for (i in 0 until totalSteps) {
            val log = logsSequence[i]
            addLogLine(log)
            buildProgress = (i + 1).toFloat() / totalSteps
            
            // Vary delays to look more realistic
            val delayMs = when {
                log.contains("Compiling kernel") || log.contains("Build progress") -> 150L
                log.contains("Downloading") -> 250L
                log.contains("SUCCESS") -> 500L
                else -> 100L
            }
            delay(delayMs)
        }

        // Finalize distro stats
        generatedIsoSize = (1800..3200).random()
        generatedChecksum = "SHA256-" + UUID.randomUUID().toString().replace("-", "").take(16).uppercase()

        // Create the Distro Entity
        val entity = DistroEntity(
            name = distroName,
            kernel = selectedKernel,
            desktopEnvironment = selectedDesktop,
            shell = "GNU bash",
            driverInstaller = driverAutoInstall,
            gpuDrivers = selectedDrivers,
            extraPackages = packagesString,
            isoSizeMb = generatedIsoSize,
            checksum = generatedChecksum,
            status = "SUCCESS"
        )

        // Save in Database
        val id = withContext(Dispatchers.IO) {
            repository.insertDistro(entity).toInt()
        }
        activeBuildId = id
        buildState = "SUCCESS"

        // Load the saved entity so we can generate scripts
        val savedEntity = entity.copy(id = id)
        selectedDistroForDetails = savedEntity

        // Generate custom installation guide via Gemini!
        generateAiInstallerGuide(savedEntity)
    }

    private fun addLogLine(line: String) {
        val current = terminalLogs.value.toMutableList()
        current.add(line)
        terminalLogs.value = current
    }

    fun generateAiInstallerGuide(distro: DistroEntity) {
        isGeneratingAiGuide = true
        viewModelScope.launch {
            val (readme, script) = geminiService.generateDistroContent(
                distroName = distro.name,
                kernel = distro.kernel,
                desktopEnv = distro.desktopEnvironment,
                drivers = distro.gpuDrivers,
                packages = distro.extraPackages
            )

            val updatedEntity = distro.copy(
                readmeContent = readme,
                installScriptContent = script
            )

            withContext(Dispatchers.IO) {
                repository.insertDistro(updatedEntity)
            }

            if (selectedDistroForDetails?.id == distro.id) {
                selectedDistroForDetails = updatedEntity
            }
            isGeneratingAiGuide = false
        }
    }

    fun deleteDistro(distro: DistroEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteDistro(distro)
        }
        if (selectedDistroForDetails?.id == distro.id) {
            selectedDistroForDetails = null
        }
    }
}
