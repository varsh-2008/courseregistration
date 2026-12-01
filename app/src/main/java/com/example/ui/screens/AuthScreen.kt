package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun AuthScreen(
  onLogin: (String, String) -> Unit,
  onRegister: (String, String, String) -> Unit,
) {
  var isRegister by remember { mutableStateOf(false) }
  var name by remember { mutableStateOf("") }
  var email by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var localError by remember { mutableStateOf<String?>(null) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Card(
      shape = MaterialTheme.shapes.large,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          SegmentedButton(
            selected = !isRegister,
            onClick = { isRegister = false; localError = null },
            shape = SegmentedButtonDefaults.itemShape(0, 2),
            modifier = Modifier.testTag("auth_mode_login"),
          ) { Text("Login") }
          SegmentedButton(
            selected = isRegister,
            onClick = { isRegister = true; localError = null },
            shape = SegmentedButtonDefaults.itemShape(1, 2),
            modifier = Modifier.testTag("auth_mode_register"),
          ) { Text("Register") }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Text(
          text = if (isRegister) "Create Student Account" else "Sign In to CourseHub",
          style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Salted SHA-256 credentials persisted in Room SQLite.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (isRegister) {
          OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full Name") },
            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("auth_name_input"),
          )
          Spacer(modifier = Modifier.height(12.dp))
        }

        OutlinedTextField(
          value = email,
          onValueChange = { email = it },
          label = { Text("Email Address") },
          leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("auth_email_input"),
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = password,
          onValueChange = { password = it },
          label = { Text("Password") },
          leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
          visualTransformation = PasswordVisualTransformation(),
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("auth_password_input"),
        )

        if (localError != null) {
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = localError!!,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
          )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
          onClick = {
            if (isRegister && name.trim().length < 2) {
              localError = "Full name must be at least 2 characters."
              return@Button
            }
            if (!email.contains("@") || !email.contains(".")) {
              localError = "Please enter a valid email address."
              return@Button
            }
            if (password.length < 6) {
              localError = "Password must be at least 6 characters."
              return@Button
            }
            localError = null
            if (isRegister) onRegister(name, email, password) else onLogin(email, password)
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("auth_submit_button"),
        ) {
          Text(if (isRegister) "Create Account" else "Sign In")
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(
          text = "Quick Seeded Accounts",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = {
              isRegister = false
              email = "alex@coursehub.edu"
              password = "Student@123"
              localError = null
            },
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("fill_student_demo"),
          ) {
            Text("Student Demo")
          }
          OutlinedButton(
            onClick = {
              isRegister = false
              email = "admin@coursehub.edu"
              password = "Admin@123"
              localError = null
            },
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("fill_admin_demo"),
          ) {
            Text("Admin Demo")
          }
        }
      }
    }
  }
}
