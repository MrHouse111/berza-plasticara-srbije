package com.berzaplasticara.srbije.ui.screens.oglas

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.ImageNotSupported
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.berzaplasticara.srbije.R
import com.berzaplasticara.srbije.ui.screens.profile.AddReviewDialog
import com.berzaplasticara.srbije.ui.screens.profile.ReviewViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OglasDetailScreen(
    oglasId: String,
    viewModel: OglasDetailViewModel,
    reviewViewModel: ReviewViewModel = viewModel(),
    onBackClick: () -> Unit,
    onNavigateToChat: (String) -> Unit,
    onNavigateToReviews: (String, String) -> Unit,
    onNavigateToLogin: () -> Unit
) {
    val context = LocalContext.current
    val oglas by viewModel.oglas.collectAsState()
    val isFavorite by viewModel.isFavorite.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var showLoginPromptDialog by remember { mutableStateOf(false) }
    var loginDialogText by remember { mutableStateOf("") }
    var showAddReviewDialog by remember { mutableStateOf(false) }

    LaunchedEffect(oglasId) {
        viewModel.loadOglas(oglasId)
    }

    if (showLoginPromptDialog) {
        AlertDialog(
            onDismissRequest = { showLoginPromptDialog = false },
            title = { Text("Potrebna prijava", fontWeight = FontWeight.Bold) },
            text = { Text(loginDialogText, fontSize = 16.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        showLoginPromptDialog = false
                        onNavigateToLogin()
                    }
                ) {
                    Text("Prijavi se / Registruj se")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLoginPromptDialog = false }) {
                    Text("Odustani")
                }
            }
        )
    }

    if (showAddReviewDialog && oglas != null) {
        val og = oglas!!
        AddReviewDialog(
            sellerName = if (og.userName.isNotBlank()) og.userName else "Prodavac",
            onDismiss = { showAddReviewDialog = false },
            onSubmitReview = { isPositive, comment ->
                reviewViewModel.addReview(
                    targetUserId = og.userId,
                    oglasId = og.id,
                    oglasTitle = og.title,
                    isPositive = isPositive,
                    comment = comment,
                    onSuccess = { showAddReviewDialog = false }
                )
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(oglas?.title ?: "Detalji oglasa", maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Nazad")
                    }
                },
                actions = {
                    if (oglas != null) {
                        val og = oglas!!
                        IconButton(
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Oglas na Berzi Plastike Srbija: ${og.title}\nCena: ${if (og.price.isBlank()) "Po dogovoru" else og.price}\nLokacija: ${og.location}\n\nPogledaj oglas u aplikaciji Berza Plastike Srbija!"
                                    )
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Podeli oglas putem:"))
                            }
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Podeli oglas")
                        }
                    }

                    IconButton(
                        onClick = {
                            viewModel.toggleFavorite {
                                loginDialogText = "Čuvanje oglasa u Omiljeno zahteva besplatan nalog."
                                showLoginPromptDialog = true
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Sačuvaj oglas",
                            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (oglas == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Oglas nije pronađen.", fontSize = 18.sp)
            }
        } else {
            val og = oglas!!
            val isGuest = viewModel.currentUserId == null

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Galerija slika ili "Nema slike" kartica
                if (og.imageUrls.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                    ) {
                        items(og.imageUrls) { url ->
                            AsyncImage(
                                model = url,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(300.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                } else {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.ImageNotSupported,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Nema dostupnih slika za ovaj oglas",
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Text(
                    text = og.title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (og.price.isBlank()) "Cena: Po dogovoru" else "Cena: ${og.price}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(16.dp))

                // Detaljni podaci
                DetailRow(label = "Kategorija", value = og.category)
                if (og.materialType.isNotBlank()) DetailRow(label = "Tip plastike", value = og.materialType)
                if (og.quantity.isNotBlank()) DetailRow(label = "Količina", value = og.quantity)
                if (og.location.isNotBlank()) DetailRow(label = "Lokacija", value = og.location)
                if (og.userName.isNotBlank()) DetailRow(label = "Oglašivač", value = og.userName)

                Spacer(modifier = Modifier.height(12.dp))

                // Ocene oglašivača
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { onNavigateToReviews(og.userId, og.userName) }) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Pogledajte utiske oglašivača", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }

                    if (viewModel.currentUserId != og.userId) {
                        OutlinedButton(
                            onClick = {
                                if (isGuest) {
                                    loginDialogText = "Ocenjivanje oglašivača zahteva besplatan nalog."
                                    showLoginPromptDialog = true
                                } else {
                                    showAddReviewDialog = true
                                }
                            }
                        ) {
                            Text("Ocenite", fontSize = 14.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Opis oglasa:",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = og.description.ifBlank { "Nema dodatnog opisa." },
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Dugmad za kontakt
                if (viewModel.currentUserId != og.userId) {
                    Button(
                        onClick = {
                            if (isGuest) {
                                loginDialogText = "Slanje direktnih poruka oglašivaču zahteva besplatan nalog."
                                showLoginPromptDialog = true
                            } else {
                                viewModel.startChatWithSeller { chatId ->
                                    onNavigateToChat(chatId)
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Message, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.contact_seller_btn), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }

                    if (og.showPhone && og.userPhone.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        val isPhoneRestrictedForGuest = og.requireLoginForPhone && isGuest

                        OutlinedButton(
                            onClick = {
                                if (isPhoneRestrictedForGuest) {
                                    loginDialogText = "Prodavac je naznačio da je broj telefona vidljiv samo prijavljenim korisnicima. Registrujte se besplatno za prikaz broja."
                                    showLoginPromptDialog = true
                                } else {
                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${og.userPhone}"))
                                    context.startActivity(intent)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                        ) {
                            if (isPhoneRestrictedForGuest) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Prikaži broj telefona (Zahteva prijavu)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Default.Call, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Pozovi (${og.userPhone})", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onBackground)
    }
}
