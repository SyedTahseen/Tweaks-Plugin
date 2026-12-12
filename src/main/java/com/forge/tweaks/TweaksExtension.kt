package com.forge.tweaks

import com.rk.extension.ExtensionAPI
import com.rk.extension.ExtensionContext
import com.rk.filetree.DeleteAction
import com.rk.filetree.FileActionProvider
import com.rk.filetree.PasteAction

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
