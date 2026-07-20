package com.ant.intelligence.feature.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ant.intelligence.BuildConfig
import com.ant.intelligence.feature.AccountViewModel
import com.ant.intelligence.feature.PrivacyViewModel

@Composable fun AccountScreen(padding: PaddingValues, onBack: () -> Unit, viewModel: AccountViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle(); var email by remember { mutableStateOf("") }; var password by remember { mutableStateOf("") }; var legalAccepted by remember { mutableStateOf(false) }; var deleteDialog by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current
    val publishedLegalUrls = !BuildConfig.PRIVACY_POLICY_URL.contains("example.invalid") && !BuildConfig.TERMS_URL.contains("example.invalid")
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { IconButton(onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back") }; PageTitle("Account & encrypted sync", "Optional. Local mode remains available without an account.") }
        if (state.signedInEmail == null) {
            item { OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text("Email") }, singleLine = true) }
            item { OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(), label = { Text("Password (12+ characters)") }, singleLine = true, visualTransformation = PasswordVisualTransformation()) }
            item { PrimaryButton("Sign in", Modifier.fillMaxWidth(), enabled = !state.busy && email.isNotBlank() && password.length >= 12) { viewModel.authenticate(email, password, false, legalAccepted = false) } }
            item {
                AntCard {
                    Row(verticalAlignment = Alignment.Top) {
                        Checkbox(legalAccepted, { legalAccepted = it })
                        Column(Modifier.padding(top = 10.dp)) {
                            Text("I accept the Terms and Privacy Policy")
                            Text("Required to create an account. Version ${BuildConfig.LEGAL_DOCUMENT_VERSION}.", style = MaterialTheme.typography.bodySmall)
                            if (publishedLegalUrls) Row {
                                TextButton({ uriHandler.openUri(BuildConfig.PRIVACY_POLICY_URL) }) { Text("Privacy") }
                                TextButton({ uriHandler.openUri(BuildConfig.TERMS_URL) }) { Text("Terms") }
                            } else Text("Legal links will be configured in the production release.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            item { OutlinedButton({ viewModel.authenticate(email, password, true, legalAccepted) }, Modifier.fillMaxWidth(), enabled = !state.busy && email.isNotBlank() && password.length >= 12 && legalAccepted) { Text("Create account") } }
        } else {
            item { AntCard { Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.VerifiedUser, null); Spacer(Modifier.width(12.dp)); Column { Text("Signed in"); Text(state.signedInEmail!!) } } } }
            item { PrimaryButton("Upload encrypted backup", Modifier.fillMaxWidth(), enabled = !state.busy, onClick = viewModel::push) }
            item { OutlinedButton(viewModel::pull, Modifier.fillMaxWidth(), enabled = !state.busy) { Text("Restore newest backup") } }
            item { OutlinedButton(viewModel::export, Modifier.fillMaxWidth(), enabled = !state.busy) { Text("Request portable data export") } }
            item { TextButton(viewModel::signOut, Modifier.fillMaxWidth()) { Text("Sign out") } }
            item { TextButton({ deleteDialog = true }, Modifier.fillMaxWidth()) { Text("Delete cloud account and data", color = MaterialTheme.colorScheme.error) } }
        }
        if (state.busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
    }
    state.message?.let { AlertDialog(viewModel::clearMessage, title = { Text("Account") }, text = { Text(it + if (state.exportedJson != null) "\n\nExport generated successfully. Use the backend export endpoint to download it as a file." else "") }, confirmButton = { TextButton(viewModel::clearMessage) { Text("OK") } }) }
    if (deleteDialog) AlertDialog({ deleteDialog = false }, title = { Text("Permanently delete account?") }, text = { Text("This deletes the remote account, encrypted snapshot, refresh tokens and telemetry associated with it. Local data is not deleted.") }, confirmButton = { TextButton({ viewModel.deleteAccount(); deleteDialog = false }) { Text("Delete permanently", color = MaterialTheme.colorScheme.error) } }, dismissButton = { TextButton({ deleteDialog = false }) { Text("Cancel") } })
}

@Composable fun PrivacyScreen(padding: PaddingValues, onBack: () -> Unit, viewModel: PrivacyViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { IconButton(onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back") }; PageTitle("Privacy choices", "All optional data processing starts disabled.") }
        item { ConsentRow("Anonymous product metrics", "Counts and timings only. Never receipt images, product text, email or prices.", state.analytics, viewModel::analytics) }
        item { ConsentRow("Sanitized crash reports", "Exception type, app version and thread name. No receipt content or stack values.", state.crashes, viewModel::crashes) }
        item { ConsentRow("Encrypted cloud sync", "Confirmed receipts are sent only when you sign in and request sync. TLS in transit; AES-256-GCM at rest.", state.sync, viewModel::sync) }
        item { AntCard { Text("Your rights"); Text("You can access, export and delete cloud data from Account. Local data can be deleted from Profile. Withdraw these optional consents at any time.") } }
        item { AntCard { Text("Important"); Text("ANT analyses purchases, not consumption. It is not medical, financial or dietary advice.") } }
    }
}
@Composable private fun ConsentRow(title: String, detail: String, checked: Boolean, change: (Boolean) -> Unit) = AntCard { Row(verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(title); Text(detail, style = MaterialTheme.typography.bodySmall) }; Switch(checked, change) } }
