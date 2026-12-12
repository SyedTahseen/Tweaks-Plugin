package com.forge.tweaks

import androidx.lifecycle.viewModelScope
import com.rk.activities.main.ui.fileTreeViewModel
import com.rk.events.Events
import com.rk.events.FileTreeEvent
import com.rk.file.FileObject
import com.rk.filetree.FileActionType
import com.rk.filetree.FileTreeViewModel
import com.rk.filetree.MultiFileAction
import com.rk.filetree.MultiFileActionContext
import com.rk.filetree.isZip
import com.rk.filetree.toFileTreeNode
import com.rk.icons.Icon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield

/**
 * What a Select all / Deselect all press operates on.
 *
 *  - One folder or zip selected (the long-pressed one): the items directly inside it. For a zip whose only top-level
 *    entry is a single wrapper folder (`project-main/…`, the usual layout) we look through that wrapper, the same way
 *    Xed's file tree collapses it, so the user gets the real contents instead of "1 selected".
 *  - Several items selected that share a parent: all items of that parent ("Select all" if some are missing,
 *    "Deselect all" once everything is selected).
 *
 * Items come from the file tree's own listing, so hidden/excluded files and sort order match what is drawn.
 */
internal class SelectionTarget(
    /** Folders to expand so the selection is visible (single-folder case only). */
    val expand: List<FileObject>,
    val children: List<FileObject>,
) {
    fun isFullySelected(selected: List<FileObject>): Boolean {
        val set = selected.toSet()
        return children.isNotEmpty() && children.all { it in set }
    }
}

private suspend fun FileTreeViewModel.childrenOf(dir: FileObject): List<FileObject> {
    val node = dir.toFileTreeNode()
    withContext(Dispatchers.IO) { loadChildrenForNodeSynchronous(node) }
    return getNodeChildren(node).map { it.file }
}

private class CachedTarget(val files: List<FileObject>, val at: Long, val target: SelectionTarget?)

@Volatile private var cached: CachedTarget? = null
private const val CACHE_TTL_MS = 1500L

/**
 * [SelectAllAction] and [DeselectAllAction] both ask for the target in the same action pass; share one lookup instead
 * of listing the folder (or walking a zip) twice per selection change. [execute][SelectAllAction.execute] always
 * resolves fresh.
 */
private suspend fun resolveTargetCached(files: List<FileObject>): SelectionTarget? {
    val c = cached
    val now = System.currentTimeMillis()
    if (c != null && now - c.at < CACHE_TTL_MS && c.files == files) return c.target
    val target = resolveTarget(files)
    cached = CachedTarget(files.toList(), System.currentTimeMillis(), target)
    return target
}

internal suspend fun resolveTarget(files: List<FileObject>): SelectionTarget? {
    val vm = fileTreeViewModel.get() ?: return null
    if (files.isEmpty()) return null

    if (files.size == 1) {
        val file = files.first()
        if (!file.isDirectory() && !file.isZip()) return null

        var container = file
        val expand = mutableListOf(container)
        var children = vm.childrenOf(container)
        if (file.isZip()) {
            while (children.size == 1 && children.first().isDirectory()) {
                container = children.first()
                expand += container
                children = vm.childrenOf(container)
            }
        }
        return SelectionTarget(expand, children)
    }

    val parent = files.first().getParentFile() ?: return null
    if (files.any { it.getParentFile() != parent }) return null
    return SelectionTarget(emptyList(), vm.childrenOf(parent))
}

/** Select everything in the long-pressed folder / zip (or in the shared parent of a partial selection). */
internal object SelectAllAction : MultiFileAction() {
    override val icon = Icon.VectorIcon(Vectors.SelectAll)
    override val title = "Select all"
    override val type = FileActionType.All

    /** Just below Paste, above the built-in actions. */
    override val importance = 9

    override suspend fun isSupported(files: List<FileObject>, root: FileObject?): Boolean {
        val target = resolveTargetCached(files) ?: return false
        return target.children.isNotEmpty() && !target.isFullySelected(files)
    }

    override suspend fun execute(context: MultiFileActionContext) {
        val root = context.root ?: return
        val viewModel = context.viewModel
        val files = context.files

        // The toolbar launches us in a scope that belongs to the selection header, and the header leaves the
        // composition the moment the selection is cleared (which it does right after launching us). Any suspension
        // point here (the folder listing, yield) would then throw CancellationException and the press would silently
        // do nothing, most often on a folder that is not cached yet, so the second press worked. Do the real work in
        // the view model's scope instead, like Xed's own Paste / Unzip do.
        viewModel.viewModelScope.launch {
            val target = resolveTarget(files) ?: return@launch
            if (target.children.isEmpty()) return@launch

            target.expand.forEach { if (!viewModel.isNodeExpanded(root, it)) viewModel.toggleNodeExpansion(root, it) }

            viewModel.unselectAllFiles(root)
            // unselectAllFiles publishes an empty SelectionChanged asynchronously; let it go out first so listeners
            // end on the new selection instead of "empty".
            yield()
            target.children.forEach { viewModel.selectFile(root, it) }
            Events.publish(FileTreeEvent.SelectionChanged(root, target.children))
        }
    }
}

/** Shown instead of [SelectAllAction] once everything in the folder is selected. */
internal object DeselectAllAction : MultiFileAction() {
    override val icon = Icon.VectorIcon(Vectors.DeselectAll)
    override val title = "Deselect all"
    override val type = FileActionType.All
    override val importance = 9

    override suspend fun isSupported(files: List<FileObject>, root: FileObject?): Boolean =
        resolveTargetCached(files)?.isFullySelected(files) == true

    // The toolbar clears the selection after every action it runs, which is exactly "deselect all".
    override suspend fun execute(context: MultiFileActionContext) {
        context.root?.let { context.viewModel.unselectAllFiles(it) }
    }
}
