package com.mouli.splitit

import android.app.Application
import com.google.firebase.FirebaseApp
import com.mouli.splitit.data.ActivityNotifier
import com.mouli.splitit.data.AndroidContactsRepository
import com.mouli.splitit.data.FirebaseSplitItRepository
import com.mouli.splitit.data.MlKitReceiptScanner
import com.mouli.splitit.data.NoOpSplitItRepository
import com.mouli.splitit.data.ReceiptScanner
import com.mouli.splitit.data.SplitItRepository
import com.mouli.splitit.data.ThemePreferences

class SplitItApplication : Application() {

    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        val firebaseEnabled = BuildConfig.HAS_FIREBASE_CONFIG && FirebaseApp.initializeApp(this) != null
        appContainer = AppContainer(
            repository = if (firebaseEnabled) FirebaseSplitItRepository(this) else NoOpSplitItRepository(),
            contactsRepository = AndroidContactsRepository(this),
            receiptScanner = MlKitReceiptScanner(this),
            themePreferences = ThemePreferences(this),
            activityNotifier = ActivityNotifier(this),
        )
    }
}

data class AppContainer(
    val repository: SplitItRepository,
    val contactsRepository: AndroidContactsRepository,
    val receiptScanner: ReceiptScanner,
    val themePreferences: ThemePreferences,
    val activityNotifier: ActivityNotifier,
)
