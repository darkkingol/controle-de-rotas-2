package com.controlederotas2.app.data

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID

object TripAttachments {
    private const val PROOF_DIR = "trip-proofs"

    fun import(context: Context, uri: Uri, slot: String): String {
        val dir = File(context.filesDir, PROOF_DIR).apply { mkdirs() }
        val mime = context.contentResolver.getType(uri).orEmpty()
        val extension = when {
            mime.contains("png") -> "png"
            mime.contains("webp") -> "webp"
            mime.contains("pdf") -> "pdf"
            else -> "jpg"
        }
        val target = File(dir, "$slot-${UUID.randomUUID()}.$extension")
        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Não foi possível acessar a imagem selecionada.")
            require(target.length() > 0L) { "A imagem selecionada está vazia." }
            return Uri.fromFile(target).toString()
        } catch (error: Throwable) {
            target.delete()
            throw error
        }
    }

    fun delete(context: Context, value: String?) {
        if (value.isNullOrBlank()) return
        val uri = runCatching { Uri.parse(value) }.getOrNull() ?: return
        if (uri.scheme != "file") return
        val file = uri.path?.let(::File) ?: return
        val root = File(context.filesDir, PROOF_DIR).canonicalFile
        val target = runCatching { file.canonicalFile }.getOrNull() ?: return
        if (target.path.startsWith(root.path + File.separator)) {
            target.delete()
        }
    }

    fun deleteAll(context: Context, trip: LocalTrip) {
        delete(context, trip.printOne)
        delete(context, trip.printTwo)
        delete(context, trip.printThree)
    }
}
