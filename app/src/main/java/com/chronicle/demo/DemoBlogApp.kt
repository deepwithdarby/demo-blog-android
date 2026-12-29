package com.chronicle.demo

import android.app.Application
import com.chronicle.demo.worker.BlogSyncWorker

class DemoBlogApp : Application() {
    override fun onCreate() {
        super.onCreate()
        BlogSyncWorker.schedule(this)
    }
}
