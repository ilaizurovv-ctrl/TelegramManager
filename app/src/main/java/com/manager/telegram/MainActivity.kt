package com.manager.telegram

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Blue = Color(0xFF3390EC)
private val Muted = Color(0xFF707579)
private val Page = Color(0xFFFFFFFF)

private data class Chat(
    val name: String,
    val preview: String,
    val time: String,
    val initials: String,
    val unread: Int = 0
)

private val sampleChats = listOf(
    Chat("Избранное", "Сохранённые сообщения", "09:40", "★"),
    Chat("Александр", "Привет! Как дела?", "09:35", "А"),
    Chat("Мария", "Отправила фотографию", "09:20", "М", 2),
    Chat("Друзья", "Кто сегодня свободен?", "Вчера", "Д"),
    Chat("Работа", "Документы готовы", "Вчера", "Р", 5),
    Chat("Новости", "Последние обновления", "Пн", "Н")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TelegramManagerApp() }
    }
}

@Composable
private fun TelegramManagerApp() {
    var search by remember { mutableStateOf("") }
    var selectedChat by remember { mutableStateOf<Chat?>(null) }
    var selectedTab by remember { mutableStateOf("Чаты") }
    var filter by remember { mutableStateOf("Все") }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Blue,
            background = Page,
            surface = Page
        )
    ) {
        Surface(Modifier.fillMaxSize(), color = Page) {
            if (selectedChat != null) {
                ChatScreen(
                    chat = selectedChat!!,
                    onBack = { selectedChat = null }
                )
            } else {
                Column(Modifier.fillMaxSize()) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Telegram Manager",
                            color = Blue,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text("✎", color = Blue, fontSize = 25.sp)
                    }

                    BasicTextField(
                        value = search,
                        onValueChange = { search = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .background(Color(0xFFF1F1F1), RoundedCornerShape(12.dp))
                            .padding(14.dp),
                        singleLine = true,
                        decorationBox = { inner ->
                            Box {
                                if (search.isEmpty()) Text("⌕  Поиск", color = Muted)
                                inner()
                            }
                        }
                    )

                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Все", "Личные", "Группы").forEach { label ->
                            FilterChip(
                                selected = filter == label,
                                onClick = { filter = label },
                                label = { Text(label) }
                            )
                        }
                    }

                    if (selectedTab == "Чаты") {
                        LazyColumn(Modifier.weight(1f)) {
                            items(
                                sampleChats.filter {
                                    it.name.contains(search, ignoreCase = true) ||
                                        it.preview.contains(search, ignoreCase = true)
                                }
                            ) { chat ->
                                ChatRow(chat) { selectedChat = chat }
                            }
                        }
                    } else {
                        Box(
                            Modifier.weight(1f).fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                when (selectedTab) {
                                    "Контакты" -> "Контакты появятся на следующем этапе"
                                    "Звонки" -> "Звонки появятся на следующем этапе"
                                    else -> "Настройки появятся на следующем этапе"
                                },
                                color = Muted
                            )
                        }
                    }

                    NavigationBar {
                        listOf("Контакты", "Звонки", "Чаты", "Настройки").forEach { item ->
                            NavigationBarItem(
                                selected = selectedTab == item,
                                onClick = { selectedTab = item },
                                icon = {
                                    Text(
                                        when (item) {
                                            "Контакты" -> "♙"
                                            "Звонки" -> "☎"
                                            "Чаты" -> "✉"
                                            else -> "⚙"
                                        },
                                        fontSize = 19.sp
                                    )
                                },
                                label = { Text(item) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatRow(chat: Chat, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(54.dp).background(Blue, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(chat.initials, color = Color.White, fontSize = 23.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(chat.name, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Spacer(Modifier.height(4.dp))
            Text(chat.preview, color = Muted, fontSize = 14.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(chat.time, color = Muted, fontSize = 11.sp)
            if (chat.unread > 0) {
                Spacer(Modifier.height(5.dp))
                Text(
                    chat.unread.toString(),
                    color = Color.White,
                    modifier = Modifier.background(Blue, CircleShape)
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun ChatScreen(chat: Chat, onBack: () -> Unit) {
    var draft by remember { mutableStateOf("") }
    var messages by remember {
        mutableStateOf(listOf("Привет! Это твой Telegram Manager."))
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().background(Blue).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "‹",
                color = Color.White,
                fontSize = 30.sp,
                modifier = Modifier.clickable(onClick = onBack)
            )
            Spacer(Modifier.width(16.dp))
            Column {
                Text(chat.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("локальный демонстрационный чат", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
            }
        }

        LazyColumn(
            Modifier.weight(1f).fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            items(messages) { message ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Text(
                        message,
                        modifier = Modifier.padding(vertical = 4.dp)
                            .background(Color(0xFFE5F3FF), RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    )
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f)
                    .background(Color(0xFFF1F1F1), RoundedCornerShape(22.dp))
                    .padding(14.dp),
                singleLine = true,
                decorationBox = { inner ->
                    Box {
                        if (draft.isEmpty()) Text("Сообщение...", color = Muted)
                        inner()
                    }
                }
            )
            Text(
                "➤",
                color = Blue,
                fontSize = 24.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
                    .clickable {
                        if (draft.isNotBlank()) {
                            messages = messages + draft.trim()
                            draft = ""
                        }
                    }
            )
        }
    }
}
