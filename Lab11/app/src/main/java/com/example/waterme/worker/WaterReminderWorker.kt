
package com.example.waterme.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.waterme.R

class WaterReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {

        // Nhận tên cây được truyền từ WorkManager
        val plantName = inputData.getString(nameKey)
            ?: return Result.failure()

        // Tạo và hiển thị thông báo nhắc tưới cây
        val notificationMessage =
            applicationContext.resources.getString(
                R.string.time_to_water,
                plantName
            )

        makePlantReminderNotification(
            notificationMessage,
            applicationContext
        )

        // Báo tác vụ đã hoàn thành
        return Result.success()
    }

    companion object {
        const val nameKey = "NAME"
    }
}
