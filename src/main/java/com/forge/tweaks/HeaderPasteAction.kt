package com.forge.tweaks

import com.rk.file.FileEntry
import com.rk.file.FileOperations
import com.rk.filetree.FileAction
import com.rk.filetree.FileActionContext
import com.rk.filetree.FileActionType
import com.rk.filetree.PasteAction
import com.rk.icons.Icon

internal object HeaderPasteAction : FileAction() {
    override val icon = Icon.VectorIcon(Vectors.Paste)
    override val title = PasteAction.title
    override val type: FileActionType = PasteAction.type

    override val importance: Int
        get() = if (FileOperations.clipboard.isEmpty()) 0 else PASTE_IMPORTANCE

    override suspend fun execute(context: FileActionContext) = PasteAction.execute(context)

    override fun isSupported(fileEntry: FileEntry, rootEntry: FileEntry?): Boolean =
        PasteAction.isSupported(fileEntry, rootEntry)

    override fun isEnabled(fileEntry: FileEntry, rootEntry: FileEntry?): Boolean =
        PasteAction.isEnabled(fileEntry, rootEntry)

    const val PASTE_IMPORTANCE = 10
}
