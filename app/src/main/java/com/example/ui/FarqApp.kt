package com.example.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.ui.components.MeshGradientBackground
import com.example.ui.components.MezoCapsuleButton
import com.example.ui.components.MezoMood
import com.example.ui.components.MezoTile
import com.example.ui.components.WhiteCapsuleButton
import com.example.ui.screens.ComparisonScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InfoSettingsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.BrandCharcoal
import com.example.ui.theme.BrandLilac
import com.example.ui.theme.LocalMezoColors
import com.example.ui.viewmodel.FarqViewModel

object FarqRoutes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val STATS = "stats"
    const val INFO = "info"
    const val COMPARISON = "comparison/{comparisonId}"
    const val QUIZ = "quiz"
    const val RESULT = "result"

    fun comparisonRoute(id: Long): String = "comparison/$id"
}

private data class FloatingNavTab(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector,
    val testTag: String,
)

@Composable
fun FarqApp(
    viewModel: FarqViewModel,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalMezoColors.current
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        val comparisons by viewModel.comparisons.collectAsStateWithLifecycle()
        val stats by viewModel.stats.collectAsStateWithLifecycle()
        val badges by viewModel.badges.collectAsStateWithLifecycle()
        val studentName by viewModel.studentName.collectAsStateWithLifecycle()
        val quizSession by viewModel.quizSession.collectAsStateWithLifecycle()
        val lastQuizResult by viewModel.lastQuizResult.collectAsStateWithLifecycle()

        var showSettingsDialog by remember { mutableStateOf(false) }

        val bottomTabs = listOf(
            FloatingNavTab(
                route = FarqRoutes.HOME,
                labelRes = R.string.nav_home,
                icon = Icons.Rounded.Home,
                testTag = "nav_home",
            ),
            FloatingNavTab(
                route = FarqRoutes.STATS,
                labelRes = R.string.nav_stats,
                icon = Icons.Rounded.BarChart,
                testTag = "nav_stats",
            ),
            FloatingNavTab(
                route = FarqRoutes.INFO,
                labelRes = R.string.nav_info,
                icon = Icons.Rounded.Info,
                testTag = "nav_info",
            ),
        )

        val showBottomBar = currentRoute in bottomTabs.map { it.route }

        MeshGradientBackground(modifier = modifier) {
            NavHost(
                navController = navController,
                startDestination = FarqRoutes.ONBOARDING,
                modifier = Modifier.fillMaxSize(),
            ) {
                composable(FarqRoutes.ONBOARDING) {
                    OnboardingScreen(
                        onStartExploring = {
                            viewModel.completeOnboarding()
                            navController.navigate(FarqRoutes.HOME) {
                                popUpTo(FarqRoutes.ONBOARDING) { inclusive = true }
                            }
                        },
                    )
                }

                composable(FarqRoutes.HOME) {
                    HomeScreen(
                        comparisons = comparisons,
                        stats = stats,
                        studentName = studentName,
                        isDarkTheme = isDarkTheme,
                        onOpenSettings = { showSettingsDialog = true },
                        onToggleTheme = { viewModel.toggleDarkTheme(isDarkTheme) },
                        onComparisonClick = { comparisonId ->
                            navController.navigate(FarqRoutes.comparisonRoute(comparisonId))
                        },
                        onAddComparison = { title, category, c1Name, c1Traits, c2Name, c2Traits, essentialDiff ->
                            viewModel.addCustomComparison(
                                title = title,
                                category = category,
                                conceptOneName = c1Name,
                                conceptOneTraits = c1Traits,
                                conceptTwoName = c2Name,
                                conceptTwoTraits = c2Traits,
                                essentialDifference = essentialDiff,
                            )
                        },
                    )
                }

                composable(FarqRoutes.STATS) {
                    StatsScreen(
                        stats = stats,
                        badges = badges,
                        isDarkTheme = isDarkTheme,
                        onOpenSettings = { showSettingsDialog = true },
                        onToggleTheme = { viewModel.toggleDarkTheme(isDarkTheme) },
                    )
                }

                composable(FarqRoutes.INFO) {
                    InfoSettingsScreen(
                        isDarkTheme = isDarkTheme,
                        onOpenSettings = { showSettingsDialog = true },
                        onToggleTheme = { viewModel.toggleDarkTheme(isDarkTheme) },
                        onResetAllData = { viewModel.resetAllData() },
                    )
                }

                composable(
                    route = FarqRoutes.COMPARISON,
                    arguments = listOf(navArgument("comparisonId") { type = NavType.LongType }),
                ) { backStackEntry ->
                    val comparisonId = backStackEntry.arguments?.getLong("comparisonId") ?: -1L
                    val comparison = comparisons.firstOrNull { it.id == comparisonId }
                    ComparisonScreen(
                        comparison = comparison,
                        onBack = { navController.popBackStack() },
                        onBackToHome = {
                            navController.navigate(FarqRoutes.HOME) {
                                popUpTo(FarqRoutes.HOME) { inclusive = true }
                            }
                        },
                        onStartQuiz = { selected ->
                            viewModel.startQuiz(selected)
                            navController.navigate(FarqRoutes.QUIZ)
                        },
                        onDeleteComparison = { id ->
                            viewModel.deleteComparison(id)
                            navController.popBackStack()
                        },
                    )
                }

                composable(FarqRoutes.QUIZ) {
                    QuizScreen(
                        session = quizSession,
                        onBack = { navController.popBackStack() },
                        onSelectCard = { cardId -> viewModel.selectCard(cardId) },
                        onAssignCardToBox = { cardId, boxIdx ->
                            viewModel.assignCardToBox(cardId, boxIdx)
                        },
                        onAssignSelectedToBox = { boxIdx ->
                            viewModel.assignSelectedCardToBox(boxIdx)
                        },
                        onUnassignCard = { cardId -> viewModel.unassignCard(cardId) },
                        onToggleHint = { viewModel.toggleHint() },
                        onVerifyQuiz = {
                            val result = viewModel.verifyQuiz()
                            if (result != null) {
                                navController.navigate(FarqRoutes.RESULT) {
                                    popUpTo(FarqRoutes.QUIZ) { inclusive = true }
                                }
                            }
                        },
                    )
                }

                composable(FarqRoutes.RESULT) {
                    val reviewedComparison = lastQuizResult?.comparisonId?.let { viewModel.getComparisonById(it) }
                    ResultScreen(
                        result = lastQuizResult,
                        comparison = reviewedComparison,
                        studentName = studentName,
                        onRetryQuiz = {
                            val targetId = lastQuizResult?.comparisonId
                            val comparison = targetId?.let { viewModel.getComparisonById(it) }
                            if (comparison != null) {
                                viewModel.startQuiz(comparison)
                                navController.navigate(FarqRoutes.QUIZ) {
                                    popUpTo(FarqRoutes.RESULT) { inclusive = true }
                                }
                            } else {
                                navController.popBackStack()
                            }
                        },
                        onBackToHome = {
                            navController.navigate(FarqRoutes.HOME) {
                                popUpTo(FarqRoutes.HOME) { inclusive = true }
                            }
                        },
                    )
                }
            }

            // Separate Floating Circular Navigation Buttons
            if (showBottomBar) {
                SeparatedCircularBottomNav(
                    tabs = bottomTabs,
                    currentRoute = currentRoute,
                    onTabSelected = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                )
            }
        }

        if (showSettingsDialog) {
            MezoSettingsDialog(
                currentName = studentName,
                onDismiss = { showSettingsDialog = false },
                onSaveName = { newName ->
                    viewModel.saveStudentName(newName)
                    showSettingsDialog = false
                },
                onResetAll = {
                    viewModel.resetAllData()
                    showSettingsDialog = false
                },
            )
        }
    }
}

@Composable
private fun SeparatedCircularBottomNav(
    tabs: List<FloatingNavTab>,
    currentRoute: String?,
    onTabSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalMezoColors.current
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEach { tab ->
            val selected = currentRoute == tab.route
            Surface(
                shape = CircleShape,
                color = if (selected) BrandLilac else palette.card,
                shadowElevation = if (palette.isDark) 2.dp else 10.dp,
                modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .clickable { onTabSelected(tab.route) }
                    .testTag(tab.testTag),
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = stringResource(id = tab.labelRes),
                        tint = if (selected) BrandCharcoal else palette.mute,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MezoSettingsDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onSaveName: (String) -> Unit,
    onResetAll: () -> Unit,
) {
    val palette = LocalMezoColors.current
    var nameInput by remember(currentName) { mutableStateOf(currentName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        shape = RoundedCornerShape(36.dp),
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MezoTile(mood = MezoMood.HAPPY, size = 84.dp)
                Text(
                    text = "الإعدادات",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.ink,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TextField(
                    value = nameInput,
                    onValueChange = { if (it.length <= 20) nameInput = it },
                    placeholder = {
                        Text(
                            text = "اسمك",
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleMedium.copy(textAlign = TextAlign.Center),
                    shape = RoundedCornerShape(22.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = palette.bg,
                        unfocusedContainerColor = palette.bg,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = palette.ink,
                        unfocusedTextColor = palette.ink,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_name_input"),
                )

                MezoCapsuleButton(
                    onClick = { onSaveName(nameInput) },
                    containerColor = BrandLilac,
                    contentColor = BrandCharcoal,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_name_button"),
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("حفظ الاسم", fontWeight = FontWeight.ExtraBold)
                }

                MezoCapsuleButton(
                    onClick = onResetAll,
                    containerColor = palette.bg,
                    contentColor = palette.ink,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_reset_button"),
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(stringResource(id = R.string.reset_data), fontWeight = FontWeight.ExtraBold)
                }
            }
        },
        confirmButton = {
            WhiteCapsuleButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("إغلاق", fontWeight = FontWeight.ExtraBold)
            }
        },
    )
}
