package com.forge.tweaks

import androidx.lifecycle.viewModelScope
import com.rk.activities.main.ui.fileTreeViewModel
import com.rk.events.Events
import com.rk.events.FileTreeEvent
import com.rk.file.FileObject
import com.rk.file.snapshot
import com.rk.filetree.FileActionType
import com.rk.filetree.FileTreeNode
import com.rk.filetree.FileTreeViewModel
import com.rk.filetree.MultiFileAction
import com.rk.filetree.MultiFileActionContext
import com.rk.filetree.toFileTreeNode
import com.rk.icons.Icon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield

internal class SelectionTarget(
    val expand: List<FileObject>,
    val children: List<FileObject>,
) {
    fun isFullySelected(selected: List<FileObject>): Boolean {
        val set = selected.toSet()
        return children.isNotEmpty() && children.all { it in set }
    }
}

private suspend fun FileTreeViewModel.childNodesOf(dir: FileObject): List<FileTreeNode> {
    val node = dir.snapshot().toFileTreeNode()
    withContext(Dispatchers.IO) { loadChildrenForNodeSynchronous(node) }
    return getNodeChildren(node)
}

private suspend fun FileTreeViewModel.childrenOf(dir: FileObject): List<FileObject> =
    childNodesOf(dir).map { it.file }

private class CachedTarget(val files: List<FileObject>, val at: Long, val target: SelectionTarget?)

@Volatile private var cached: CachedTarget? = null
private const val CACHE_TTL_MS = 1500L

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
        val snapshot = file.snapshot()
        if (!snapshot.isDirectory && !snapshot.isZip) return null

        var container = file
        val expand = mutableListOf(container)
        var nodes = vm.childNodesOf(container)
        if (snapshot.isZip) {
            while (nodes.size == 1 && nodes.first().snapshot.isDirectory) {
                container = nodes.first().file
                expand += container
                nodes = vm.childNodesOf(container)
            }
        }
        return SelectionTarget(expand, nodes.map { it.file })
    }

    val parent = files.first().getParentFile() ?: return null
    if (files.any { it.getParentFile() != parent }) return null
    return SelectionTarget(emptyList(), vm.childrenOf(parent))
}

internal object SelectAllAction : MultiFileAction() {
    override val icon = Icon.VectorIcon(Vectors.SelectAll)
    override val title = "Select all"
    override val type = FileActionType.All

    override val importance = 9

    override suspend fun isSupported(files: List<FileObject>, root: FileObject?): Boolean {
        val target = resolveTargetCached(files) ?: return false
        return target.children.isNotEmpty() && !target.isFullySelected(files)
    }

    override suspend fun execute(context: MultiFileActionContext) {
        val root = context.root ?: return
        val viewModel = context.viewModel
        val files = context.files

        viewModel.viewModelScope.launch {
            val target = resolveTarget(files) ?: return@launch
            if (target.children.isEmpty()) return@launch

            target.expand.forEach { if (!viewModel.isNodeExpanded(root, it)) viewModel.toggleNodeExpansion(root, it) }

            viewModel.unselectAllFiles(root)
            yield()
            target.children.forEach { viewModel.selectFile(root, it) }
            Events.publish(FileTreeEvent.SelectionChanged(root, target.children))
        }
    }
}

internal object DeselectAllAction : MultiFileAction() {
    override val icon = Icon.VectorIcon(Vectors.DeselectAll)
    override val title = "Deselect all"
    override val type = FileActionType.All
    override val importance = 9

    override suspend fun isSupported(files: List<FileObject>, root: FileObject?): Boolean =
        resolveTargetCached(files)?.isFullySelected(files) == true

    override suspend fun execute(context: MultiFileActionContext) {
        context.root?.let { context.viewModel.unselectAllFiles(it) }
    }
}
