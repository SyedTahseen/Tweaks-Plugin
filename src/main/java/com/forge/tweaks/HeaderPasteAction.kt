package com.forge.tweaks

import com.rk.file.FileObject
import com.rk.file.FileOperations
import com.rk.filetree.FileAction
import com.rk.filetree.FileActionContext
import com.rk.filetree.FileActionType
import com.rk.filetree.PasteAction
import com.rk.icons.Icon

/**
 * Xed's Paste, delegated 1:1 (icon, title, behaviour, enabled state), with one difference: its importance.
 *
 * The selection header shows the highest-importance actions as buttons and puts the rest in the ⋮ menu. The stock
 * Paste only ties with Copy, so on a narrow drawer it ends up in the menu. While the clipboard holds something it is
 * now ranked above everything else; with an empty clipboard it ranks 0 like before (and is disabled anyway).
 */
internal object HeaderPasteAction : FileAction() {
    override val icon = Icon.VectorIcon(Vectors.Paste)
    override val title = PasteAction.title
    override val type: FileActionType = PasteAction.type

    override val importance: Int
        get() = if (FileOperations.clipboard.isEmpty()) 0 else PASTE_IMPORTANCE

    override suspend fun execute(context: FileActionContext) = PasteAction.execute(context)

    override suspend fun isSupported(file: FileObject, root: FileObject?): Boolean = PasteAction.isSupported(file, root)

    override suspend fun isEnabled(file: FileObject, root: FileObject?): Boolean = PasteAction.isEnabled(file, root)

    /** Higher than every built-in action (Delete is 3) and than SelectAllAction. */
    const val PASTE_IMPORTANCE = 10
}
