package com.forge.tweaks

import com.rk.extension.ExtensionAPI
import com.rk.extension.ExtensionContext
import com.rk.filetree.DeleteAction
import com.rk.filetree.FileActionProvider
import com.rk.filetree.PasteAction

/**
 * Tweaks plugin entry point (`mainClass` in manifest.json).
 *
 *  1. Paste: Xed's own PasteAction is replaced by [HeaderPasteAction], which is identical except that it ranks
 *     first in the selection header as soon as something is copied, instead of landing in the ⋮ menu.
 *  2. Select all / Deselect all: [SelectAllAction] is added for folders and zips; once everything is selected it is
 *     replaced by [DeselectAllAction].
 *
 *  3. Icons: Paste and Delete are re-registered with icons scaled to match the other header icons.
 *
 * Everything is undone in [onDispose], so disabling the plugin restores stock behaviour.
 */
class TweaksExtension(context: ExtensionContext) : ExtensionAPI(context) {

    override fun onLoad() {
        FileActionProvider.unregisterAction(PasteAction)
        FileActionProvider.unregisterAction(DeleteAction)
        FileActionProvider.registerAction(HeaderDeleteAction)
        FileActionProvider.registerAction(HeaderPasteAction)
        FileActionProvider.registerAction(SelectAllAction)
        FileActionProvider.registerAction(DeselectAllAction)
    }

    override fun onDispose() {
        FileActionProvider.unregisterAction(DeselectAllAction)
        FileActionProvider.unregisterAction(SelectAllAction)
        FileActionProvider.unregisterAction(HeaderPasteAction)
        FileActionProvider.unregisterAction(HeaderDeleteAction)
        FileActionProvider.registerAction(DeleteAction)
        FileActionProvider.registerAction(PasteAction)
    }
}
