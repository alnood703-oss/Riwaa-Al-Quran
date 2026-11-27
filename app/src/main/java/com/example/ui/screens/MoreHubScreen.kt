package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.NoorScreenHeader
import com.example.ui.components.ResponsiveCenteredContainer
import com.example.ui.navigation.NoorRoutes
import com.example.ui.theme.LuxuryGold

private data class HubDestination(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun MoreHubScreen(
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        HubDestination("مواقيت الصلاة", "المواقيت الخمس والتقويم الهجري", Icons.Default.AccessTime, NoorRoutes.PRAYER),
        HubDestination("الأحاديث النبوية", "أحاديث صحيحة مصنفة وموثقة", Icons.Default.Book, NoorRoutes.HADITH),
        HubDestination("مكتبة الأدعية", "أدعية القرآن والسنة والأنبياء", Icons.Default.VolunteerActivism, NoorRoutes.DUAS),
        HubDestination("أسماء الله الحسنى", "الأسماء الـ٩٩ مع الشرح والتدبر", Icons.Default.AutoAwesome, NoorRoutes.ASMA),
        HubDestination("المكتبة الإسلامية", "الأنبياء، السيرة، الرقية، الأطفال", Icons.Default.LocalLibrary, NoorRoutes.LIBRARY),
        HubDestination("الإنجازات والتحديات", "سلسلة الاستمرارية والشارات", Icons.Default.EmojiEvents, NoorRoutes.ACHIEVEMENTS),
        HubDestination("الملف الشخصي", "أهدافك اليومية والمحفوظات", Icons.Default.Person, NoorRoutes.PROFILE),
        HubDestination("الإعدادات", "منبه الذكر كل ٢٠ د والوضع الليلي", Icons.Default.Settings, NoorRoutes.SETTINGS),
        HubDestination("لوحة الإدارة", "إدارة المحتوى والتنبيهات العامة", Icons.Default.AdminPanelSettings, NoorRoutes.ADMIN)
    )

    ResponsiveCenteredContainer {
        Column(modifier = Modifier.fillMaxSize()) {
            NoorScreenHeader(
                title = "أقسام رواء القرآن",
                subtitle = "جميع الخدمات والمكتبات الإيمانية في مكان واحد"
            )
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 165.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items) { dest ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigate(dest.route) }
                            .testTag("hub_item_${dest.route}"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = dest.icon,
                                    contentDescription = dest.title,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(dest.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                dest.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
