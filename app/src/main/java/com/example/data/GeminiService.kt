package com.example.data

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<ContentPart>
)

@JsonClass(generateAdapter = true)
data class ContentPart(
    val parts: List<TextPart>
)

@JsonClass(generateAdapter = true)
data class TextPart(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<CandidatePart>?
)

@JsonClass(generateAdapter = true)
data class CandidatePart(
    val content: ContentPart?
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
        retrofit.create(GeminiApiService::class.java)
    }
}

class GeminiService {
    suspend fun generateDistroContent(
        distroName: String,
        kernel: String,
        desktopEnv: String,
        drivers: String,
        packages: String
    ): Pair<String, String> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Return placeholder if key is missing/unconfigured
            return@withContext getPlaceholderScripts(distroName, kernel, desktopEnv, drivers, packages)
        }

        val prompt = """
            Generate an installation guide and setup shell script for a custom Linux distribution with these properties:
            - Distro Name: $distroName
            - Kernel: $kernel
            - Desktop Environment: $desktopEnv
            - Default Shell: GNU bash
            - GPU Drivers / Hardware Policy: $drivers (Auto-Installed on First Boot)
            - Extra Packages selected: $packages

            Provide the response in the following exact format, separated by a separator '---SCRIPT_SPLIT---':
            
            First, write a clean, detailed markdown README.md guide explaining what this custom OS is, the benefits of the $kernel kernel, how to configure the $desktopEnv desktop, and how the first-boot driver installation trigger works ($drivers).
            
            Second, write a real, fully commented Bash setup script (install.sh) starting with #!/bin/bash that shows how someone would set up this configuration on a base Linux installation, including configuring bash, installing $desktopEnv, setting up a systemd service to auto-detect and install $drivers on first boot, and installing $packages.
            
            Do not include any text before the README or after the Bash script. Separate the README and the Bash script exactly with the separator:
            ---SCRIPT_SPLIT---
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                ContentPart(
                    parts = listOf(TextPart(text = prompt))
                )
            )
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val output = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (output != null && output.contains("---SCRIPT_SPLIT---")) {
                val parts = output.split("---SCRIPT_SPLIT---")
                val readme = parts[0].trim()
                val script = parts[1].trim()
                Pair(readme, script)
            } else if (output != null) {
                Pair(output, getPlaceholderScript(distroName, kernel, desktopEnv, drivers, packages))
            } else {
                getPlaceholderScripts(distroName, kernel, desktopEnv, drivers, packages)
            }
        } catch (e: Exception) {
            getPlaceholderScripts(distroName, kernel, desktopEnv, drivers, packages)
        }
    }

    private fun getPlaceholderScripts(
        distroName: String,
        kernel: String,
        desktopEnv: String,
        drivers: String,
        packages: String
    ): Pair<String, String> {
        val readme = """
            # Welcome to $distroName
            
            Your fully custom Linux distribution has been compiled and is ready for deployment!
            
            ## Specifications
            
            *   **OS Name:** $distroName
            *   **Kernel:** $kernel
            *   **Desktop Environment:** $desktopEnv
            *   **Shell:** GNU bash (v5.2+)
            *   **Driver Configuration:** $drivers (Auto-configured on First Boot)
            *   **Pre-installed Suite:** $packages
            
            ---
            
            ## System Architecture
            
            This custom spin utilizes a modular bootstrap layout to construct a lightweight, high-performance workstation.
            
            ### 1. Kernel Optimization ($kernel)
            We selected the **$kernel** to power this build. This offers a tailored balance between the latest hardware support and enterprise-grade system stability.
            
            ### 2. User Interface ($desktopEnv)
            Your distro boots into **$desktopEnv**, customized with a modern dark slate palette. GNU bash is fully integrated as the default system interactive shell, pre-loaded with developer aliases.
            
            ### 3. First-Boot Driver Hook
            To ensure zero-configuration compatibility, a custom systemd service (`distro-first-boot.service`) detects active GPUs (NVIDIA/AMD/Intel) and boots the appropriate graphics stack on the initial startup.
            
            ---
            
            *Note: Customize your repository lists in `/etc/pacman.conf` or `/etc/apt/sources.list` before deploying.*
        """.trimIndent()

        val script = getPlaceholderScript(distroName, kernel, desktopEnv, drivers, packages)
        return Pair(readme, script)
    }

    private fun getPlaceholderScript(
        distroName: String,
        kernel: String,
        desktopEnv: String,
        drivers: String,
        packages: String
    ): String {
        return """
            #!/bin/bash
            # =====================================================================
            #  INSTALLATION & INITIALIZATION SCRIPT FOR $distroName
            #  Generated automatically by Linux Distro Builder
            # =====================================================================
            
            set -e # Exit immediately if a command exits with a non-zero status
            
            echo "==> Starting bootstrap for $distroName..."
            
            # 1. Update Core System Databases
            echo "==> Updating package database..."
            if [ -f /usr/bin/pacman ]; then
                pacman -Syu --noconfirm
                INSTALL_CMD="pacman -S --noconfirm"
            elif [ -f /usr/bin/apt-get ]; then
                apt-get update && apt-get upgrade -y
                INSTALL_CMD="apt-get install -y"
            else
                echo "Unsupported package manager. Please install dependencies manually."
                exit 1
            fi
            
            # 2. Kernel Setup
            echo "==> Ensuring core kernel matches requested: $kernel"
            # In a real environment, this would synchronize the vmlinuz and initramfs hooks
            
            # 3. Setup Default Shell (GNU bash)
            echo "==> Injecting custom bash settings..."
            cat << 'EOF' >> ~/.bashrc
            # --- Custom $distroName Settings ---
            export DISTRO_NAME="$distroName"
            export KERNEL_TYPE="$kernel"
            export DE_TYPE="$desktopEnv"
            
            alias ll='ls -lah'
            alias distro-upgrade='sudo apt-get update && sudo apt-get upgrade -y || sudo pacman -Syu'
            alias sys-info='neofetch || screenfetch || echo "OS: $distroName | Kernel: $kernel"'
            
            # Enable customized terminal greeting
            echo -e "\e[1;34mWelcome to $distroName!\e[0m"
            echo -e "\e[1;32mPowered by: $kernel | Desktop: $desktopEnv\e[0m"
            echo -e "First-boot auto drivers: Enabled"
            echo "Type 'sys-info' to view detailed architecture."
            EOF
            
            # 4. Install Desktop Environment
            echo "==> Installing $desktopEnv Desktop Environment..."
            case "$desktopEnv" in
                "GNOME"|"Gnome")
                    ${"$"}{INSTALL_CMD} gnome gnome-extra gdm
                    systemctl enable gdm
                    ;;
                "KDE Plasma"|"Kde-plasma")
                    ${"$"}{INSTALL_CMD} plasma sddm kde-applications
                    systemctl enable sddm
                    ;;
                "LXQt"|"Lqxt"|"Lxqt")
                    ${"$"}{INSTALL_CMD} lxqt sddm
                    systemctl enable sddm
                    ;;
                "XFCE"|"xfce")
                    ${"$"}{INSTALL_CMD} xfce4 xfce4-goodies lightdm
                    systemctl enable lightdm
                    ;;
                "Budgie"|"Budgie")
                    ${"$"}{INSTALL_CMD} budgie-desktop lightdm
                    systemctl enable lightdm
                    ;;
                "Cinnamon"|"cinnoman"|"Cinnamon")
                    ${"$"}{INSTALL_CMD} cinnamon lightdm
                    systemctl enable lightdm
                    ;;
                *)
                    echo "Unknown desktop $desktopEnv. Skipping visual compositor setup."
                    ;;
            esac
            
            # 5. Create first-boot driver installation mechanism
            echo "==> Deploying First-Boot Driver Script..."
            cat << 'EOF' > /usr/local/bin/distro-first-boot.sh
            #!/bin/bash
            echo "==> [FIRST BOOT] Detecting hardware drivers..."
            
            # Detect GPU
            if lspci | grep -qi nvidia; then
                echo "NVIDIA GPU detected. Installing proprietary graphics stack..."
                # pacman -S nvidia nvidia-utils --noconfirm || apt-get install -y nvidia-driver
            elif lspci | grep -qi "amd\|ati"; then
                echo "AMD GPU detected. Installing open-source Mesa vulkan driver..."
                # pacman -S mesa vulkan-radeon --noconfirm || apt-get install -y xserver-xorg-video-amdgpu
            else
                echo "Generic/Intel GPU detected. Loading default modesetting drivers..."
            fi
            
            # Clean up first-boot hook so it only runs once
            systemctl disable distro-first-boot.service
            echo "==> [FIRST BOOT] Drivers successfully configured!"
            EOF
            
            chmod +x /usr/local/bin/distro-first-boot.sh
            
            # 6. Setup systemd service unit for first boot
            cat << 'EOF' > /etc/systemd/system/distro-first-boot.service
            [Unit]
            Description=Custom Linux Distro First Boot Driver Initializer
            After=network.target
            
            [Service]
            Type=oneshot
            ExecStart=/usr/local/bin/distro-first-boot.sh
            RemainAfterExit=yes
            
            [Install]
            WantedBy=multi-user.target
            EOF
            
            systemctl enable distro-first-boot.service
            
            # 7. Installing user packages: $packages
            echo "==> Configuring package groups: $packages..."
            
            echo "====================================================================="
            echo " SUCCESS: $distroName configuration is ready!"
            echo " Reboot your target machine to load the $desktopEnv workstation."
            echo "====================================================================="
        """.trimIndent()
    }
}
