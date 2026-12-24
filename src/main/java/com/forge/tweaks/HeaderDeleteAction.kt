package com.forge.tweaks

import com.rk.file.FileEntry
import com.rk.filetree.DeleteAction
import com.rk.filetree.FileActionType
import com.rk.filetree.MultiFileAction
import com.rk.filetree.MultiFileActionContext
import com.rk.icons.Icon

internal object HeaderDeleteAction : MultiFileAction() {
    override val icon = Icon.VectorIcon(Vectors.Delete)
    override val title = DeleteAction.title
    override val type: FileActionType = DeleteAction.type
    override val importance = DeleteAction.importance

    override suspend fun execute(context: MultiFileActionContext) = DeleteAction.execute(context)

    override fun isSupported(files: List<FileEntry>, root: FileEntry?): Boolean =
        DeleteAction.isSupported(files, root)

    override fun isEnabled(files: List<FileEntry>, root: FileEntry?): Boolean = DeleteAction.isEnabled(files, root)
}
