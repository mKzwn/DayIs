package com.nationaldaytracker.app

import android.app.Application
import com.nationaldaytracker.app.data.NationalDayRepository
import com.nationaldaytracker.app.data.UserTrackingStore
import com.nationaldaytracker.app.notifications.NotificationHelper

class NationalDayApplication : Application() {

    lateinit var repository: NationalDayRepository
        private set

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannel(this)
        val store = UserTrackingStore(this)
        repository = NationalDayRepository(this, store)
    }
}
