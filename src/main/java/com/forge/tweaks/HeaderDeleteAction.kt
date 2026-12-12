package com.forge.tweaks

import com.rk.file.FileObject
import com.rk.filetree.DeleteAction
import com.rk.filetree.FileActionType
import com.rk.filetree.MultiFileAction
import com.rk.filetree.MultiFileActionContext
import com.rk.icons.Icon

/**
 * Xed's Delete, delegated 1:1 (title, importance, behaviour, protected-path check), with only the icon swapped for one
 * that is scaled to the same visual size as the other header icons (the stock Material glyph is noticeably smaller).
 */
internal object HeaderDeleteAction : MultiFileAction() {
    override val icon = Icon.VectorIcon(Vectors.Delete)
    override val title = DeleteAction.title
    override val type: FileActionType = DeleteAction.type
    override val importance = DeleteAction.importance

    override suspend fun execute(context: MultiFileActionContext) = DeleteAction.execute(context)

    override suspend fun isSupported(files: List<FileObject>, root: FileObject?): Boolean =
        DeleteAction.isSupported(files, root)

    override suspend fun isEnabled(files: List<FileObject>, root: FileObject?): Boolean =
        DeleteAction.isEnabled(files, root)
}
