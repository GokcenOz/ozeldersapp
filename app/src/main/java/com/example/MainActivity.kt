package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppTab
import com.example.ui.components.AppTopBar
import com.example.ui.components.BottomRoleBar
import com.example.ui.components.RailRoleBar
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.BidModalDialog
import com.example.ui.screens.DiplomaPreviewDialog
import com.example.ui.screens.LandingScreen
import com.example.ui.screens.RejectTutorDialog
import com.example.ui.screens.StudentScreen
import com.example.ui.screens.TutorScreen
import com.example.ui.theme.DersOnayTheme
import com.example.ui.theme.Emerald200
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Indigo950
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate900
import com.example.ui.viewmodel.DersOnayViewModel
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.WHITE,
                android.graphics.Color.WHITE
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.WHITE,
                android.graphics.Color.WHITE
            )
        )
        setContent {
            DersOnayTheme {
                DersOnayApp()
            }
        }
    }
}

@Composable
fun DersOnayApp(
    viewModel: DersOnayViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var lastMessageIsInfo by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.feedback.collectLatest { message ->
            lastMessageIsInfo = message.isInfo
            snackbarHostState.showSnackbar(
                message = message.text,
                duration = SnackbarDuration.Short
            )
        }
    }

    // Secondary tabs return to Landing on hardware Back press
    if (uiState.activeTab != AppTab.LANDING) {
        BackHandler {
            viewModel.selectTab(AppTab.LANDING)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Slate50,
            topBar = {
                Box(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                    AppTopBar(
                        onLogoClick = { viewModel.selectTab(AppTab.LANDING) },
                        onResetDemoClick = { viewModel.resetDemo() }
                    )
                }
            },
            bottomBar = {
                if (!useNavigationRail) {
                    BottomRoleBar(
                        activeTab = uiState.activeTab,
                        pendingBidsCount = uiState.pendingBidsCount,
                        pendingAdminCount = uiState.pendingAdminCount,
                        onSelectTab = { viewModel.selectTab(it) }
                    )
                }
            },
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .then(if (useNavigationRail) Modifier.navigationBarsPadding() else Modifier)
                ) { data ->
                    Snackbar(
                        shape = RoundedCornerShape(14.dp),
                        containerColor = if (lastMessageIsInfo) Slate900 else Emerald700,
                        contentColor = PureWhite
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Emerald200,
                                modifier = Modifier.padding(end = 10.dp)
                            )
                            Text(
                                text = data.visuals.message,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    RailRoleBar(
                        activeTab = uiState.activeTab,
                        pendingBidsCount = uiState.pendingBidsCount,
                        pendingAdminCount = uiState.pendingAdminCount,
                        onSelectTab = { viewModel.selectTab(it) }
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    if (uiState.isLoading) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = Indigo950)
                        }
                    } else {
                        Crossfade(
                            targetState = uiState.activeTab,
                            label = "tab_crossfade"
                        ) { tab ->
                            when (tab) {
                                AppTab.LANDING -> LandingScreen(
                                    verifiedTutorsCount = uiState.verifiedTutorsCount,
                                    activeRequestsCount = uiState.requests.size,
                                    onStartStudent = { viewModel.startStudentRequestFlow() },
                                    onStartTutor = { viewModel.selectTab(AppTab.TUTOR) },
                                    onGoStudent = { viewModel.selectTab(AppTab.STUDENT) },
                                    onGoAdmin = { viewModel.selectTab(AppTab.ADMIN) }
                                )

                                AppTab.STUDENT -> StudentScreen(
                                    requests = uiState.requests,
                                    bids = uiState.bids,
                                    tutors = uiState.tutors,
                                    showCreateForm = uiState.showCreateRequestForm,
                                    onToggleCreateForm = { viewModel.setCreateRequestFormVisible(it) },
                                    onCreateRequest = { name, subject, level, format, city, district, freq, minB, maxB, desc ->
                                        viewModel.createRequest(
                                            studentName = name,
                                            subject = subject,
                                            level = level,
                                            format = format,
                                            city = city,
                                            district = district,
                                            frequency = freq,
                                            budgetMin = minB,
                                            budgetMax = maxB,
                                            description = desc
                                        )
                                    },
                                    onAcceptBid = { bidId, reqId ->
                                        viewModel.acceptBid(bidId, reqId)
                                    },
                                    onRejectBid = { bidId ->
                                        viewModel.rejectBid(bidId)
                                    }
                                )

                                AppTab.TUTOR -> TutorScreen(
                                    tutors = uiState.tutors,
                                    activeTutorId = uiState.activeTutorId,
                                    requests = uiState.requests,
                                    bids = uiState.bids,
                                    onSelectTutor = { viewModel.selectActiveTutor(it) },
                                    onSubmitApplication = { isNew, name, subjects, uni, dept, year, file, bio, phone, email ->
                                        viewModel.submitTutorApplication(
                                            isNewApplication = isNew,
                                            name = name,
                                            subjects = subjects,
                                            university = uni,
                                            department = dept,
                                            graduationYear = year,
                                            diplomaFileName = file,
                                            bio = bio,
                                            phone = phone,
                                            email = email
                                        )
                                    },
                                    onOpenBidModal = { viewModel.openBidModal(it) }
                                )

                                AppTab.ADMIN -> AdminScreen(
                                    tutors = uiState.tutors,
                                    totalBidsCount = uiState.bids.size,
                                    activeRequestsCount = uiState.activeRequestsCount,
                                    completedMatchesCount = uiState.completedMatchesCount,
                                    onPreviewDiploma = { viewModel.openDiplomaPreview(it) },
                                    onApproveTutor = { viewModel.approveTutor(it) },
                                    onOpenRejectModal = { viewModel.openRejectModal(it) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Active Modals
    uiState.bidModalRequest?.let { request ->
        BidModalDialog(
            request = request,
            onDismiss = { viewModel.openBidModal(null) },
            onSubmit = { price, message ->
                viewModel.sendBid(request.id, price, message)
            }
        )
    }

    uiState.diplomaPreviewTutor?.let { tutor ->
        DiplomaPreviewDialog(
            tutor = tutor,
            onDismiss = { viewModel.openDiplomaPreview(null) },
            onApprove = { viewModel.approveTutor(tutor) },
            onReject = { viewModel.openRejectModal(tutor) }
        )
    }

    uiState.rejectModalTutor?.let { tutor ->
        RejectTutorDialog(
            tutor = tutor,
            onDismiss = { viewModel.openRejectModal(null) },
            onConfirm = { reason ->
                viewModel.rejectTutor(tutor, reason)
            }
        )
    }
}
