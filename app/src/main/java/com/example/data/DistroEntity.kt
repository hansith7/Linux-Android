package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Entity(tableName = "built_distros")
data class DistroEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val kernel: String,
    val desktopEnvironment: String,
    val shell: String = "GNU bash",
    val driverInstaller: Boolean = true,
    val gpuDrivers: String = "Generic All-In-One",
    val extraPackages: String = "Developer Tools, Utilities",
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "SUCCESS",
    val isoSizeMb: Int = 2450,
    val checksum: String = "",
    val readmeContent: String? = null,
    val installScriptContent: String? = null
) {
    val formattedDate: String
        get() = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(timestamp))
}
