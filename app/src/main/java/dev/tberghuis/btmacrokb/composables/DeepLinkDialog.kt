package dev.tberghuis.btmacrokb.composables

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.tberghuis.btmacrokb.screens.MacroDetailScreenVm

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeepLinkDialog(
  onDismissRequest: () -> Unit,
  vm: MacroDetailScreenVm = viewModel()
) {
  val clipboardManager = LocalClipboardManager.current
  BasicAlertDialog(
    onDismissRequest = onDismissRequest,
    modifier = Modifier,
  ) {
    Surface() {
      Column(modifier = Modifier.padding(16.dp)) {
        Text("Deep Link")
        Text(
          text = "Click OK to copy link to clipboard.",
        )
        PairedDeviceDropdown()
        Row(
          modifier = Modifier.align(Alignment.End),
        ) {
          TextButton(
            onClick = { onDismissRequest() },
            modifier = Modifier
          ) {
            Text("Cancel")
          }
          TextButton(
            onClick = {
              val macroId = vm.getMacroId() ?: return@TextButton
              vm.deepLinkVmc.deepLinkToClipboard(
                clipboardManager = clipboardManager,
                macroId = macroId,
              )
              onDismissRequest()
            },
            modifier = Modifier
          ) {
            Text("OK")
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PairedDeviceDropdown(
  vm: MacroDetailScreenVm = viewModel()
) {
  var expanded by remember { mutableStateOf(false) }

  ExposedDropdownMenuBox(
    expanded = expanded,
    onExpandedChange = { expanded = !expanded },
    modifier = Modifier,
  ) {
    TextField(
      value = deviceDisplayText(vm.deepLinkVmc.selectedDevice),
      onValueChange = {},
      modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
      readOnly = true,
      trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
    )

    ExposedDropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
      modifier = Modifier.exposedDropdownSize()
    ) {
      vm.deepLinkVmc.pairedDevices.value.forEach { bluetoothDevice ->
        DropdownMenuItem(
          text = { Text(deviceDisplayText(bluetoothDevice)) },
          onClick = {
            vm.deepLinkVmc.selectedDevice = bluetoothDevice
            expanded = false
          }
        )
      }
    }
  }
}

@SuppressLint("MissingPermission")
fun deviceDisplayText(bluetoothDevice: BluetoothDevice?): String {
  return if (bluetoothDevice == null) {
    "choose device"
  } else {
    "${bluetoothDevice.name} - ${bluetoothDevice.address}"
  }
}