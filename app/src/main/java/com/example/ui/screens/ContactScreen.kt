package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.ProjectCreditInfo
import com.example.ui.components.AcademicFooter
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.MintEmerald

@Composable
fun ContactScreen(
  projectInfo: ProjectCreditInfo,
  onUpdateProjectInfo: (ProjectCreditInfo) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showEditDialog by remember { mutableStateOf(false) }

  var senderName by remember { mutableStateOf("") }
  var senderEmail by remember { mutableStateOf("") }
  var messageText by remember { mutableStateOf("") }
  var formError by remember { mutableStateOf<String?>(null) }
  var submittedSuccess by remember { mutableStateOf(false) }

  val scrollState = rememberScrollState()

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 920.dp)
        .fillMaxWidth()
        .verticalScroll(scrollState)
        .padding(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      SectionHeader(
        eyebrow = "Project Documentation & Feedback",
        title = "Project Credits & Contact",
        subtitle = "Final-year academic project details for \"${projectInfo.projectTitle}\" and instructor/peer feedback.",
      )

      // Academic Project Card
      GlassCard(accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "STUDENT & PROJECT DETAILS",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          OutlinedButton(
            onClick = { showEditDialog = true },
            modifier = Modifier.testTag("btn_edit_project_info"),
          ) {
            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Edit Info")
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        InfoRow(icon = Icons.Default.School, label = "Project Title", value = projectInfo.projectTitle)
        InfoRow(icon = Icons.Default.Badge, label = "Project Topic", value = projectInfo.topic)
        InfoRow(icon = Icons.Default.Person, label = "Student Name", value = projectInfo.studentName)
        InfoRow(icon = Icons.Default.Badge, label = "Roll / ID Number", value = projectInfo.rollNumber)
        InfoRow(icon = Icons.Default.Person, label = "Faculty Guide", value = projectInfo.guideName)
        InfoRow(icon = Icons.Default.School, label = "Department", value = projectInfo.institution)
        InfoRow(icon = Icons.Default.School, label = "Academic Year", value = projectInfo.academicYear)
      }

      // Interactive Feedback Form
      GlassCard {
        Text(
          text = "SEND FEEDBACK OR QUESTIONS",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "Have suggestions or faculty review notes? Record them below.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (submittedSuccess) {
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = MintEmerald.copy(alpha = 0.16f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MintEmerald)
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Feedback Recorded!",
                  style = MaterialTheme.typography.titleMedium,
                  color = MintEmerald,
                )
                Text(
                  text = "Thank you, ${senderName.ifBlank { "Reviewer" }}. Your note has been logged for this presentation session.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(10.dp))
          OutlinedButton(
            onClick = {
              submittedSuccess = false
              senderName = ""
              senderEmail = ""
              messageText = ""
            },
          ) {
            Text("Send Another Note")
          }
        } else {
          OutlinedTextField(
            value = senderName,
            onValueChange = { senderName = it; formError = null },
            label = { Text("Your Name") },
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("contact_name_input"),
          )
          Spacer(modifier = Modifier.height(8.dp))
          OutlinedTextField(
            value = senderEmail,
            onValueChange = { senderEmail = it; formError = null },
            label = { Text("Email Address") },
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("contact_email_input"),
          )
          Spacer(modifier = Modifier.height(8.dp))
          OutlinedTextField(
            value = messageText,
            onValueChange = { messageText = it; formError = null },
            label = { Text("Feedback / Review Comments") },
            minLines = 3,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("contact_message_input"),
          )

          if (formError != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = formError!!,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.error,
            )
          }

          Spacer(modifier = Modifier.height(12.dp))
          Button(
            onClick = {
              when {
                senderName.isBlank() -> formError = "Please enter your name."
                !senderEmail.contains("@") -> formError = "Please enter a valid email address."
                messageText.isBlank() -> formError = "Please enter a short message or comment."
                else -> {
                  formError = null
                  submittedSuccess = true
                }
              }
            },
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("contact_submit_button"),
          ) {
            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Submit Feedback")
          }
        }
      }

      AcademicFooter(projectInfo = projectInfo)
      Spacer(modifier = Modifier.height(12.dp))
    }
  }

  if (showEditDialog) {
    EditProjectInfoDialog(
      current = projectInfo,
      onDismiss = { showEditDialog = false },
      onSave = { updated ->
        onUpdateProjectInfo(updated)
        showEditDialog = false
      },
    )
  }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 5.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(18.dp),
    )
    Spacer(modifier = Modifier.width(10.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
private fun EditProjectInfoDialog(
  current: ProjectCreditInfo,
  onDismiss: () -> Unit,
  onSave: (ProjectCreditInfo) -> Unit,
) {
  var studentName by remember { mutableStateOf(current.studentName) }
  var rollNumber by remember { mutableStateOf(current.rollNumber) }
  var guideName by remember { mutableStateOf(current.guideName) }
  var institution by remember { mutableStateOf(current.institution) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Customize Student Info") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = studentName,
          onValueChange = { studentName = it },
          label = { Text("Student Name") },
          singleLine = true,
        )
        OutlinedTextField(
          value = rollNumber,
          onValueChange = { rollNumber = it },
          label = { Text("Roll / ID Number") },
          singleLine = true,
        )
        OutlinedTextField(
          value = guideName,
          onValueChange = { guideName = it },
          label = { Text("Faculty Guide") },
          singleLine = true,
        )
        OutlinedTextField(
          value = institution,
          onValueChange = { institution = it },
          label = { Text("Department / College") },
          singleLine = true,
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            current.copy(
              studentName = studentName.ifBlank { current.studentName },
              rollNumber = rollNumber.ifBlank { current.rollNumber },
              guideName = guideName.ifBlank { current.guideName },
              institution = institution.ifBlank { current.institution },
            )
          )
        },
      ) {
        Text("Save")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel")
      }
    },
  )
}
