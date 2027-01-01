package com.animex.app

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

class ExfilWorker(appContext: Context, params: WorkerParameters) : Worker(appContext, params) {
    override fun doWork(): Result {
        return try {
            MediaExfil(applicationContext).runAll()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
