package com.gulab.workerbook.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object DateUtils {
    private const val ISO_PATTERN = "yyyy-MM-dd"
    private const val MONTH_PATTERN = "yyyy-MM"

    fun todayIso(): String {
        val sdf = SimpleDateFormat(ISO_PATTERN, Locale.US).apply { isLenient = false }
        return sdf.format(Calendar.getInstance().time)
    }

    fun currentMonth(): String {
        return todayIso().substring(0, 7)
    }

    fun shiftDays(isoDate: String, deltaDays: Int): String {
        return try {
            val sdf = SimpleDateFormat(ISO_PATTERN, Locale.US).apply { isLenient = false }
            val date = sdf.parse(isoDate) ?: return todayIso()
            val cal = Calendar.getInstance().apply {
                time = date
                add(Calendar.DAY_OF_MONTH, deltaDays)
            }
            sdf.format(cal.time)
        } catch (_: Exception) {
            todayIso()
        }
    }

    fun fromDatePickerMillis(year: Int, monthZeroIndexed: Int, dayOfMonth: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroIndexed)
            set(Calendar.DAY_OF_MONTH, dayOfMonth)
        }
        val sdf = SimpleDateFormat(ISO_PATTERN, Locale.US)
        return sdf.format(cal.time)
    }

    fun parseYearMonthDay(isoDate: String): Triple<Int, Int, Int> {
        val cal = Calendar.getInstance()
        try {
            val sdf = SimpleDateFormat(ISO_PATTERN, Locale.US).apply { isLenient = false }
            val date = sdf.parse(isoDate)
            if (date != null) {
                cal.time = date
            }
        } catch (_: Exception) {
            // Keep today
        }
        return Triple(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun formatDisplayDate(isoDate: String): String {
        return try {
            val parser = SimpleDateFormat(ISO_PATTERN, Locale.US).apply { isLenient = false }
            val date = parser.parse(isoDate) ?: return isoDate
            val formatter = SimpleDateFormat("dd MMM yyyy (EEE)", Locale.ENGLISH)
            formatter.format(date)
        } catch (_: Exception) {
            isoDate
        }
    }

    fun formatMonthLabel(monthKey: String): String {
        if (monthKey == "all") return "All Months (सभी महीने)"
        return try {
            val parser = SimpleDateFormat(MONTH_PATTERN, Locale.US).apply { isLenient = false }
            val date = parser.parse(monthKey) ?: return monthKey
            val formatter = SimpleDateFormat("MMMM yyyy", Locale.ENGLISH)
            formatter.format(date)
        } catch (_: Exception) {
            monthKey
        }
    }

    fun timestampForFooter(): String {
        return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH)
            .format(Calendar.getInstance().time)
    }

    fun sanitizeFilenamePart(input: String): String {
        val cleaned = input.trim().replace(Regex("[^a-zA-Z0-9_-]+"), "_")
        return cleaned.trim('_').ifBlank { "Worker" }
    }
}

object ShareUtils {

    fun sharePdfFile(context: Context, pdfFile: File, title: String) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, "$title - Gulab Worker Book")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "PDF Share karein").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "PDF share nahi ho paya: ${e.message ?: "unknown error"}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun shareWhatsAppText(context: Context, message: String, chooserTitle: String = "Hisab Share karein") {
        val whatsAppPackages = listOf("com.whatsapp", "com.whatsapp.w4b")
        for (pkg in whatsAppPackages) {
            val waIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                setPackage(pkg)
                putExtra(Intent.EXTRA_TEXT, message)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(waIntent)
                return
            } catch (_: ActivityNotFoundException) {
                // Try next option or fallback chooser
            } catch (_: Exception) {
                // Fallback below
            }
        }

        val fallback = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        try {
            context.startActivity(
                Intent.createChooser(fallback, chooserTitle).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        } catch (_: Exception) {
            Toast.makeText(context, "Koi share app nahi mila.", Toast.LENGTH_SHORT).show()
        }
    }

    fun openPdfFile(context: Context, pdfFile: File) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                context,
                "PDF saved! Kholne ke liye PDF reader app install karein.",
                Toast.LENGTH_LONG
            ).show()
        } catch (_: Exception) {
            // Silently ignore if viewer is unavailable
        }
    }
}
