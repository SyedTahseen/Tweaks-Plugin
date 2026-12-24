package com.forge.tweaks

import androidx.lifecycle.viewModelScope
import com.rk.activities.main.ui.fileTreeViewModel
import com.rk.events.Events
import com.rk.events.FileTreeEvent
import com.rk.file.FileEntry
import com.rk.file.FileObject
import com.rk.file.isZip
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
    val children: List<FileTreeNode>,
)

private suspend fun FileTreeViewModel.childNodesOf(dir: FileObject): List<FileTreeNode> {
    val node = dir.toFileTreeNode()
    withContext(Dispatchers.IO) { loadChildrenForNodeSynchronous(node) }
    return getNodeChildren(node)
}

private fun FileTreeViewModel.cachedParentOf(files: List<FileObject>): FileObject? =
    fileListCache.value.entries
        .firstOrNull { (_, nodes) -> nodes.map { it.file }.toSet().containsAll(files) }
        ?.key

private suspend fun FileTreeViewModel.resolveTarget(files: List<FileObject>): SelectionTarget? {
    if (files.isEmpty()) return null

    if (files.size > 1) {
        val parent = cachedParentOf(files) ?: return null
        return SelectionTarget(emptyList(), childNodesOf(parent))
    }

    var container = files.first()
    val isZip = container.isZip()
    if (!container.isDirectory() && !isZip) return null

    val expand = mutableListOf(container)
    var nodes = childNodesOf(container)
    if (isZip) {
        while (nodes.size == 1 && nodes.first().fileSnapshot.isDirectory) {
            container = nodes.first().file
            expand += container
            nodes = childNodesOf(container)
        }
    }
    return SelectionTarget(expand, nodes)
}

private fun isEverySiblingSelected(files: List<FileEntry>): Boolean {
    if (files.size < 2) return false
    val viewModel = fileTreeViewModel.get() ?: return false
    val selected = files.map { it.file }.toSet()
    val parent = viewModel.cachedParentOf(selected.toList()) ?: return false
    return viewModel.fileListCache.value[parent].orEmpty().all { it.file in selected }
}

internal object SelectAllAction : MultiFileAction() {
    override val icon = Icon.VectorIcon(Vectors.SelectAll)
    override val title = "Select all"
    override val type = FileActionType.All

    override val importance = 9

    override fun isSupported(files: List<FileEntry>, root: FileEntry?): Boolean {
        val viewModel = fileTreeViewModel.get() ?: return false
        if (files.size > 1) {
            return viewModel.cachedParentOf(files.map { it.file }) != null && !isEverySiblingSelected(files)
        }
        val entry = files.firstOrNull() ?: return false
        if (!entry.snapshot.isDirectory && !entry.snapshot.isZip()) return false
        return viewModel.fileListCache.value[entry.file]?.isEmpty() != true
    }

    override suspend fun execute(context: MultiFileActionContext) {
        val root = context.projectRoot ?: return
        val viewModel = context.viewModel
        val files = context.fileObjects

        viewModel.viewModelScope.launch {
            val target = viewModel.resolveTarget(files) ?: return@launch
            if (target.children.isEmpty()) return@launch

            target.expand.forEach { if (!viewModel.isNodeExpanded(root, it)) viewModel.toggleNodeExpansion(root, it) }

            viewModel.unselectAllFiles(root)
            yield()
            target.children.forEach { viewModel.selectFile(root, it.fileEntry) }
            Events.publish(FileTreeEvent.SelectionChanged(root, target.children.map { it.file }))
        }
    }
}

internal object DeselectAllAction : MultiFileAction() {
    override val icon = Icon.VectorIcon(Vectors.DeselectAll)
    override val title = "Deselect all"
    override val type = FileActionType.All
    override val importance = 9

    override fun isSupported(files: List<FileEntry>, root: FileEntry?): Boolean = isEverySiblingSelected(files)

    override suspend fun execute(context: MultiFileActionContext) {
        context.projectRoot?.let { context.viewModel.unselectAllFiles(it) }
    }
}
