package com.example.p2.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.p2.PassbookRoute
import com.example.p2.room.AppDatabase
import com.example.p2.room.User
import com.example.p2.room.UserViewModel
import com.example.p2.room.UserViewModelFactory
import com.example.p2.ui.theme.P2Theme
import kotlinx.coroutines.launch

private val Brand = Color(0xFF425883)   // same blue family as your Menu title
private val AvatarColors = listOf(
    Color(0xFF425883), Color(0xFF2E8B7A), Color(0xFFC84B5B),
    Color(0xFFB7791F), Color(0xFF6B5BB5), Color(0xFF3B82F6)
)

/**
 * The real screen used by NavHost. It connects Room (via the ViewModel) and navigation,
 * then hands plain data + callbacks to P4Content.
 */
@Composable
fun P4(navController: NavController) {
    val context = LocalContext.current
    val viewModel: UserViewModel = viewModel(
        factory = UserViewModelFactory(AppDatabase.getDatabase(context).userDao())
    )
    val users by viewModel.allUsers.collectAsState()

    P4Content(
        users = users,
        onAddUser = { name, age -> viewModel.addUser(name, age) },
        onDeleteUser = { viewModel.deleteUser(it) },
        onRestoreUser = { viewModel.restoreUser(it) },
        onBack = { navController.popBackStack() },
        onOpenPassbook = { navController.navigate(PassbookRoute) }
    )
}

/**
 * Stateless UI: no database, no ViewModel, no NavController.
 * That is what makes it previewable.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun P4Content(
    users: List<User>,
    onAddUser: (name: String, age: Int) -> Unit,
    onDeleteUser: (User) -> Unit,
    onRestoreUser: (User) -> Unit,
    onBack: () -> Unit,
    onOpenPassbook: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var age by rememberSaveable { mutableStateOf("") }
    var nameError by rememberSaveable { mutableStateOf<String?>(null) }
    var ageError by rememberSaveable { mutableStateOf<String?>(null) }

    val focusManager = LocalFocusManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun submit() {
        val trimmed = name.trim()
        val ageValue = age.toIntOrNull()
        nameError = if (trimmed.isEmpty()) "Enter a name" else null
        ageError = when {
            ageValue == null -> "Enter an age"
            ageValue !in 1..120 -> "Age must be between 1 and 120"
            else -> null
        }
        if (nameError == null && ageError == null) {
            onAddUser(trimmed, ageValue!!)
            name = ""
            age = ""
            focusManager.clearFocus()
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar("$trimmed saved to the database")
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = { Text("Room SQLite Database", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onOpenPassbook) {
                        Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = "Open Paytm Passbook")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Summary


            // Form
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Add a user", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it; nameError = null },
                            label = { Text("Name") },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                            isError = nameError != null,
                            supportingText = { nameError?.let { Text(it) } },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = age,
                            onValueChange = {
                                if (it.length <= 3 && it.all(Char::isDigit)) {
                                    age = it
                                    ageError = null
                                }
                            },
                            label = { Text("Age") },
                            leadingIcon = { Icon(Icons.Rounded.Cake, contentDescription = null) },
                            isError = ageError != null,
                            supportingText = { ageError?.let { Text(it) } },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { submit() }),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = { submit() },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Brand),
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Save to database", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // List header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Saved users", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Text(
                        text = "${users.size}",
                        color = Brand,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .background(Brand.copy(alpha = 0.12f), CircleShape)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            if (users.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Rounded.Inbox,
                            contentDescription = null,
                            modifier = Modifier.size(52.dp),
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Spacer(Modifier.height(10.dp))
                        Text("No users yet", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Text(
                            "Add a name and age above. It shows up here straight away.",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(users, key = { it.id }) { user ->
                    UserRow(
                        user = user,
                        modifier = Modifier.animateItem(),
                        onDelete = {
                            onDeleteUser(user)
                            scope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                val result = snackbarHostState.showSnackbar(
                                    message = "${user.name} deleted",
                                    actionLabel = "Undo",
                                    duration = SnackbarDuration.Short
                                )
                                if (result == SnackbarResult.ActionPerformed) {
                                    onRestoreUser(user)
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun UserRow(user: User, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    val color = AvatarColors[user.id % AvatarColors.size]
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(46.dp).background(color.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = user.name.firstOrNull()?.uppercase() ?: "?",
                    color = color,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(user.name, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, maxLines = 1)
                Text(
                    text = "Age ${user.age}, ID #${user.id}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Rounded.Delete,
                    contentDescription = "Delete ${user.name}",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Previews (they use fake data, so no database is needed)
// ---------------------------------------------------------------------------

private val previewUsers = listOf(
    User(id = 1, name = "Aarav Sharma", age = 21),
    User(id = 2, name = "Meera Patel", age = 24),
    User(id = 3, name = "Rohan Verma", age = 19)
)

@Preview(name = "With users", showBackground = true, showSystemUi = true)
@Composable
fun P4Preview() {
    P2Theme {
        P4Content(
            users = previewUsers,
            onAddUser = { _, _ -> },
            onDeleteUser = {},
            onRestoreUser = {},
            onBack = {},
            onOpenPassbook = {}
        )
    }
}

@Preview(name = "Empty state", showBackground = true, showSystemUi = true)
@Composable
fun P4EmptyPreview() {
    P2Theme {
        P4Content(
            users = emptyList(),
            onAddUser = { _, _ -> },
            onDeleteUser = {},
            onRestoreUser = {},
            onBack = {},
            onOpenPassbook = {}
        )
    }
}

@Preview(
    name = "Dark mode",
    showBackground = true,
    showSystemUi = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun P4DarkPreview() {
    P2Theme {
        P4Content(
            users = previewUsers,
            onAddUser = { _, _ -> },
            onDeleteUser = {},
            onRestoreUser = {},
            onBack = {},
            onOpenPassbook = {}
        )
    }
}