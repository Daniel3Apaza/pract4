package com.dan.practico_4.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.dan.practico_4.model.Route

@Composable
fun RoutesScreen(
    username: String,
    routes: List<Route>,
    loading: Boolean,
    selectedRouteId: Int?,
    onSelectRoute: (Int) -> Unit,
    onRefresh: (String) -> Unit,
    onCreateRoute: (String, String) -> Unit,
    onOpen: (Route) -> Unit,
    renameRoute: (Int, String, String) -> Unit,
    deleteRoute: (Int, String) -> Unit
) {
    var showCreate by remember { mutableStateOf(false) }
    var showRename by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var routeToEdit by remember { mutableStateOf<Route?>(null) }
    var routeToDelete by remember { mutableStateOf<Route?>(null) }
    var newName by remember { mutableStateOf("") }

    LaunchedEffect(username) {
        if (username.isNotBlank()) onRefresh(username)
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                newName = ""
                showCreate = true
            }) {
                Text("+")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                loading -> {
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                }

                routes.isEmpty() -> {
                    Text(
                        "Aún no tienes rutas. Crea la primera.",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    LazyColumn {
                        items(routes) { r ->
                            val isSelected = r.id == selectedRouteId
                            RouteRow(
                                route = r,
                                selected = isSelected,
                                onOpen = {
                                    onSelectRoute(r.id)
                                    onOpen(r)
                                },
                                onRename = { route ->
                                    newName = route.name
                                    routeToEdit = route
                                    showRename = true
                                },
                                onDelete = { route ->
                                    routeToDelete = route
                                    showDelete = true
                                }
                            )
                            Divider()
                        }
                    }
                }
            }

            if (showCreate) {
                AlertDialog(
                    onDismissRequest = { showCreate = false },
                    title = { Text("Nueva ruta") },
                    text = {
                        OutlinedTextField(
                            value = newName,
                            onValueChange = { newName = it },
                            label = { Text("Nombre de la ruta") }
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            if (newName.isNotBlank()) {
                                onCreateRoute(newName, username)
                            }
                            showCreate = false
                        }) { Text("Crear") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showCreate = false }) {
                            Text("Cancelar")
                        }
                    }
                )
            }

            if (showRename && routeToEdit != null) {
                AlertDialog(
                    onDismissRequest = { showRename = false },
                    title = { Text("Renombrar ruta") },
                    text = {
                        OutlinedTextField(
                            value = newName,
                            onValueChange = { newName = it },
                            label = { Text("Nuevo nombre") }
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            if (newName.isNotBlank()) {
                                renameRoute(routeToEdit!!.id, newName, username)
                            }
                            showRename = false
                        }) { Text("Guardar") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showRename = false }) {
                            Text("Cancelar")
                        }
                    }
                )
            }

            if (showDelete && routeToDelete != null) {
                AlertDialog(
                    onDismissRequest = { showDelete = false },
                    title = { Text("Eliminar ruta") },
                    text = {
                        Text("¿Seguro que quieres eliminar \"${routeToDelete!!.name}\"?")
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            deleteRoute(routeToDelete!!.id, username)
                            showDelete = false
                        }) { Text("Eliminar") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDelete = false }) {
                            Text("Cancelar")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun RouteRow(
    route: Route,
    onOpen: () -> Unit,
    onRename: (Route) -> Unit,
    onDelete: (Route) -> Unit,
    selected: Boolean
) {
    var menu by remember { mutableStateOf(false) }

    val backgroundColor =
        if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
        else MaterialTheme.colorScheme.surface

    ListItem(
        headlineContent = { Text(route.name) },
        supportingContent = { Text(route.username) },
        trailingContent = {
            Box {
                IconButton(onClick = { menu = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = null)
                }
                DropdownMenu(
                    expanded = menu,
                    onDismissRequest = { menu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Renombrar") },
                        onClick = {
                            menu = false
                            onRename(route)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Eliminar") },
                        onClick = {
                            menu = false
                            onDelete(route)
                        }
                    )
                }
            }
        },
        modifier = Modifier
            .clickable { onOpen() }
            .background(backgroundColor)
    )
}
