package ir.celllocator.iran

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
 private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  setContent { MaterialTheme { MainScreen { permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.READ_PHONE_STATE)) } } }
 }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScreen(requestPermissions: () -> Unit) {
 var tab by remember { mutableIntStateOf(0) }
 val titles = listOf("Cell Locator", "Cell Database", "Network Survey", "Network Lab")
 val descriptions = listOf(
  "نقشه سلولی، دکل‌ها، سکتورها و محدوده پوشش",
  "ثبت دستی، جست‌وجو، اعتبارسنجی و ورود CSV",
  "برداشت میدانی، GPS و ثبت مشاهدات شبکه",
  "تحلیل، مقایسه و پیش‌بینی پوشش"
 )
 val icons = listOf(Icons.Default.Map, Icons.Default.Storage, Icons.Default.Route, Icons.Default.Analytics)
 Scaffold(
  topBar = { TopAppBar(title = { Column { Text("Cell Locator Iran", fontWeight = FontWeight.Bold); Text("نسخه پایه توسعه ۰.۱", style = MaterialTheme.typography.labelSmall) } }) },
  bottomBar = { NavigationBar { titles.forEachIndexed { i, title -> NavigationBarItem(selected = tab == i, onClick = { tab = i }, icon = { Icon(icons[i], null) }, label = { Text(listOf("نقشه","دیتابیس","برداشت","آزمایشگاه")[i]) }) } } }
 ) { padding ->
  LazyColumn(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
   item {
    Card { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
     Text(titles[tab], style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
     Text(descriptions[tab])
     Text("این نسخه اسکلت اجرایی پروژه است؛ قابلیت‌های تخصصی در مراحل بعد تکمیل می‌شوند.", style = MaterialTheme.typography.bodySmall)
    } }
   }
   item {
    when(tab) {
     0 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text("نقشه آنلاین و آفلاین در مرحله بعد متصل می‌شود.")
      Text("سلول فاقد مختصات در فهرست می‌ماند؛ نقطه ساختگی روی نقشه ایجاد نمی‌شود.")
     }
     1 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text("فیلدهای دیتابیس: اپراتور، فناوری، MCC، MNC، LAC/TAC، Cell ID و مختصات.")
      Text("اعتبارسنجی، جلوگیری از تکرار و CSV در مرحله بعد پیاده‌سازی می‌شوند.")
     }
     2 -> SurveyPermissions(requestPermissions)
     else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      listOf("مقایسه کیفیت اپراتورها","تحلیل قدرت سیگنال","تشخیص داده‌های پرت","تخمین پوشش همراه با درجه اطمینان","سناریوهای فرضی شبکه").forEach { Text("• $it") }
     }
    }
   }
   item { Text("اپراتورها: همراه اول • ایرانسل • رایتل"); Text("فناوری‌ها: 2G • 3G • 4G • 5G") }
  }
 }
}

@Composable
private fun SurveyPermissions(requestPermissions: () -> Unit) {
 val context = LocalContext.current
 val phone = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED
 val location = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
  ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
 Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
  Text("جمع‌آوری اطلاعات فقط با مجوز و اقدام آگاهانه کاربر انجام می‌شود.")
  Text("مجوز تلفن: " + if(phone) "اعطا شده" else "اعطا نشده")
  Text("مجوز مکان: " + if(location) "اعطا شده" else "اعطا نشده")
  Button(onClick = requestPermissions) { Text("درخواست مجوزهای لازم") }
  Text("خواندن CellInfo و ثبت GPS در مرحله بعد اضافه می‌شود. دسترسی واقعی به شناسه سلول به نسخه اندروید، سازنده و اپراتور وابسته است.")
 }
}
