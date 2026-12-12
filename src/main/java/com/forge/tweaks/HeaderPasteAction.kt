package com.forge.tweaks

import com.rk.file.FileObject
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

    override suspend fun isSupported(file: FileObject, root: FileObject?): Boolean = PasteAction.isSupported(file, root)

    override suspend fun isEnabled(file: FileObject, root: FileObject?): Boolean = PasteAction.isEnabled(file, root)

    const val PASTE_IMPORTANCE = 10
}
