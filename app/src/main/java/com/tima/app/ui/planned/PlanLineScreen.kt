package com.tima.app.ui.planned

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.flow.flowOf
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.tima.app.R
import com.tima.app.ui.components.TimaAnimatedIcon
import com.tima.app.ui.components.TimaIconKind
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tima.app.data.db.PlanNodeEntity
import com.tima.app.data.db.PlanWorkspaceEntity

@Composable
fun PlanLineScreen(viewModel: PlanLineViewModel, onBack: () -> Unit = {}) {
    val workspaces by viewModel.workspaces.collectAsStateWithLifecycle()
    var selectedWorkspaceId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showWorkspaceDialog by remember { mutableStateOf(false) }
    var workspaceDialogTitle by remember { mutableStateOf("") }
    var editingWorkspace by remember { mutableStateOf<PlanWorkspaceEntity?>(null) }
    var showWorkspaceMenu by remember { mutableStateOf(false) }
    var editingNode by remember { mutableStateOf<PlanNodeEntity?>(null) }
    var addParentId by remember { mutableStateOf<Long?>(null) }
    var showNodeDialog by remember { mutableStateOf(false) }
    var showDeleteWorkspace by remember { mutableStateOf(false) }
    var showDeleteNode by remember { mutableStateOf<PlanNodeEntity?>(null) }

    LaunchedEffect(workspaces) {
        if (workspaces.isNotEmpty() && (selectedWorkspaceId == null || workspaces.none { it.id == selectedWorkspaceId })) {
            selectedWorkspaceId = workspaces.first().id
        }
    }
    val selectedWorkspace = workspaces.firstOrNull { it.id == selectedWorkspaceId }
    val nodesFlow = remember(selectedWorkspaceId) { selectedWorkspaceId?.let(viewModel::nodes) ?: flowOf(emptyList()) }
    val nodes by nodesFlow.collectAsStateWithLifecycle(initialValue = emptyList())

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(horizontal = 16.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.nav_tasks),
                )
            }
            TimaAnimatedIcon(TimaIconKind.PLAN_LINE, selected = true, modifier = Modifier.size(35.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.plan_line_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.plan_line_subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box {
                IconButton(onClick = { showWorkspaceMenu = true }, enabled = selectedWorkspace != null) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = stringResource(R.string.plan_line_workspace_options))
                }
                DropdownMenu(expanded = showWorkspaceMenu, onDismissRequest = { showWorkspaceMenu = false }) {
                    DropdownMenuItem(text = { Text(stringResource(R.string.plan_line_rename_workspace)) }, leadingIcon = { Icon(Icons.Rounded.Edit, null) }, onClick = {
                        showWorkspaceMenu = false
                        editingWorkspace = selectedWorkspace
                        workspaceDialogTitle = selectedWorkspace?.title.orEmpty()
                        showWorkspaceDialog = true
                    })
                    DropdownMenuItem(text = { Text(stringResource(R.string.plan_line_delete_workspace)) }, leadingIcon = { Icon(Icons.Rounded.Delete, null) }, onClick = {
                        showWorkspaceMenu = false; showDeleteWorkspace = true
                    })
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            workspaces.forEach { workspace ->
                val selected = workspace.id == selectedWorkspaceId
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier.clickable { selectedWorkspaceId = workspace.id },
                ) {
                    Text(
                        workspace.title,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                    )
                }
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                modifier = Modifier.size(40.dp).clickable {
                    editingWorkspace = null
                    workspaceDialogTitle = ""
                    showWorkspaceDialog = true
                },
            ) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.plan_line_create_workspace), tint = MaterialTheme.colorScheme.primary) }
            }
        }

        if (selectedWorkspace == null) {
            Column(
                Modifier.weight(1f).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(stringResource(R.string.plan_line_empty_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(stringResource(R.string.plan_line_empty_body), Modifier.padding(top = 6.dp, bottom = 12.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = { editingWorkspace = null; workspaceDialogTitle = ""; showWorkspaceDialog = true }) { Text(stringResource(R.string.plan_line_create_first)) }
            }
        }

        if (selectedWorkspace != null) {
            val ordered = remember(nodes) { PlanLineTree.flatten(nodes) }
            val completedCount = nodes.count { it.isCompleted }
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(28.dp),
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.plan_line_progress), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.weight(1f))
                        Text(stringResource(R.string.plan_line_progress_count, completedCount, nodes.size), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                    }
                    val progress by animateFloatAsState(if (nodes.isEmpty()) 0f else completedCount.toFloat() / nodes.size, label = "planProgress")
                    Box(Modifier.fillMaxWidth().padding(top = 9.dp).height(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)) {
                        Box(Modifier.fillMaxWidth(progress).height(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                    }
                }
            }
            if (nodes.isEmpty()) {
                Spacer(Modifier.weight(1f))
                Text(stringResource(R.string.plan_line_empty_roadmap), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.weight(1f))
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(ordered, key = { it.node.id }) { item ->
                        RoadmapNode(
                            item = item,
                            onToggle = { viewModel.setCompleted(item.node.id, it) },
                            onEdit = {
                                if (item.node.isRoot) {
                                    editingWorkspace = selectedWorkspace
                                    workspaceDialogTitle = selectedWorkspace.title
                                    showWorkspaceDialog = true
                                } else {
                                    editingNode = item.node
                                    addParentId = item.node.parentId
                                    showNodeDialog = true
                                }
                            },
                            onAddChild = {
                                editingNode = null
                                addParentId = item.node.id
                                showNodeDialog = true
                            },
                            onDelete = { showDeleteNode = item.node },
                        )
                    }
                    item {
                        Row(Modifier.fillMaxWidth().padding(start = 18.dp, top = 4.dp, bottom = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(42.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)).clickable {
                                editingNode = null
                                addParentId = nodes.firstOrNull { it.isRoot }?.id
                                showNodeDialog = true
                            }, contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.plan_line_add_milestone), tint = MaterialTheme.colorScheme.primary)
                            }
                            Text(stringResource(R.string.plan_line_add_milestone), Modifier.padding(start = 12.dp), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }

    if (showWorkspaceDialog) {
        AlertDialog(
            onDismissRequest = { showWorkspaceDialog = false },
            title = { Text(stringResource(if (editingWorkspace == null) R.string.plan_line_new_workspace else R.string.plan_line_rename_workspace)) },
            text = { OutlinedTextField(value = workspaceDialogTitle, onValueChange = { workspaceDialogTitle = it }, label = { Text(stringResource(R.string.plan_line_main_goal)) }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    val title = workspaceDialogTitle.trim()
                    if (title.isNotEmpty()) {
                        val editing = editingWorkspace
                        if (editing == null) viewModel.createWorkspace(title) { selectedWorkspaceId = it }
                        else viewModel.renameWorkspace(editing.id, title)
                        showWorkspaceDialog = false
                    }
                }) { Text(stringResource(R.string.tasks_save)) }
            },
            dismissButton = { TextButton(onClick = { showWorkspaceDialog = false }) { Text(stringResource(R.string.tasks_cancel)) } },
        )
    }

    val nodeEditorWorkspaceId = selectedWorkspaceId
    if (showNodeDialog && nodeEditorWorkspaceId != null) {
        NodeEditorDialog(
            node = editingNode,
            nodes = nodes,
            initialParentId = addParentId,
            onDismiss = { showNodeDialog = false },
            onSave = { title, parent ->
                viewModel.saveNode(editingNode?.id, nodeEditorWorkspaceId, parent, title)
                showNodeDialog = false
            },
        )
    }
    if (showDeleteWorkspace && selectedWorkspace != null) {
        AlertDialog(
            onDismissRequest = { showDeleteWorkspace = false },
            title = { Text(stringResource(R.string.plan_line_delete_workspace_question)) },
            text = { Text(stringResource(R.string.plan_line_delete_workspace_confirmation, selectedWorkspace.title)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteWorkspace(selectedWorkspace.id)
                    selectedWorkspaceId = null
                    showDeleteWorkspace = false
                }) { Text(stringResource(R.string.tasks_delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showDeleteWorkspace = false }) { Text(stringResource(R.string.tasks_cancel)) } },
        )
    }
    showDeleteNode?.let { node ->
        AlertDialog(
            onDismissRequest = { showDeleteNode = null },
            title = { Text(stringResource(R.string.plan_line_delete_milestone_question)) },
            text = { Text(stringResource(R.string.plan_line_delete_milestone_confirmation, node.title)) },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteNode(node.id); showDeleteNode = null }) { Text(stringResource(R.string.tasks_delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showDeleteNode = null }) { Text(stringResource(R.string.tasks_cancel)) } },
        )
    }
}

@Composable
private fun RoadmapNode(
    item: PlanLineItem,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onAddChild: () -> Unit,
    onDelete: () -> Unit,
) {
    val root = item.node.isRoot
    val connectorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
    Row(Modifier.fillMaxWidth().padding(start = (item.depth.coerceAtMost(5) * 22).dp), verticalAlignment = Alignment.CenterVertically) {
        if (item.depth > 0) {
            androidx.compose.foundation.Canvas(Modifier.width(18.dp).height(56.dp)) {
                drawLine(connectorColor, Offset(0f, 0f), Offset(0f, size.height), strokeWidth = 2.dp.toPx())
                drawLine(connectorColor, Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), strokeWidth = 2.dp.toPx())
            }
        }
        Box(
            Modifier.size(if (root) 62.dp else 46.dp)
                .clip(CircleShape)
                .background(if (item.node.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                .then(if (item.node.isCompleted) Modifier else Modifier.background(Color.Transparent))
                .clickable(onClick = onEdit),
            contentAlignment = Alignment.Center,
        ) {
            if (item.node.isCompleted) Icon(Icons.Rounded.Check, contentDescription = stringResource(R.string.planner_task_done), tint = MaterialTheme.colorScheme.onPrimary)
            else Icon(Icons.Rounded.RadioButtonUnchecked, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(if (root) 30.dp else 23.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f).clickable(onClick = onEdit)) {
            Text(item.node.title, style = if (root) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge, fontWeight = if (root) FontWeight.Bold else FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(if (item.node.isCompleted) stringResource(R.string.plan_line_completed) else if (root) stringResource(R.string.plan_line_main_goal) else stringResource(R.string.plan_line_level, item.depth), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Checkbox(checked = item.node.isCompleted, onCheckedChange = onToggle)
        IconButton(onClick = onAddChild) { Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.plan_line_add_child), tint = MaterialTheme.colorScheme.primary) }
        if (!root) IconButton(onClick = onDelete) { Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.plan_line_delete_milestone), tint = MaterialTheme.colorScheme.error) }
    }
}

@Composable
private fun NodeEditorDialog(
    node: PlanNodeEntity?,
    nodes: List<PlanNodeEntity>,
    initialParentId: Long?,
    onDismiss: () -> Unit,
    onSave: (String, Long?) -> Unit,
) {
    var title by remember(node?.id) { mutableStateOf(node?.title.orEmpty()) }
    var parentId by remember(node?.id, initialParentId) { mutableStateOf(initialParentId) }
    var expanded by remember { mutableStateOf(false) }
    val descendants = remember(node?.id, nodes) {
        node?.let { PlanLineTree.descendantIds(nodes, it.id) }.orEmpty()
    }
    val options = nodes.filter { it.id != node?.id && it.id !in descendants }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (node == null) R.string.plan_line_add_milestone else R.string.plan_line_edit_milestone)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(stringResource(R.string.plan_line_milestone_name)) }, singleLine = true)
                Box {
                    OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.plan_line_parent, options.firstOrNull { it.id == parentId }?.title ?: stringResource(R.string.plan_line_choose_parent)))
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        options.forEach { option ->
                            DropdownMenuItem(text = { Text(option.title) }, onClick = { parentId = option.id; expanded = false })
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { if (title.isNotBlank() && parentId != null) onSave(title, parentId) }) { Text(stringResource(R.string.tasks_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.tasks_cancel)) } },
    )
}
