package com.ant.intelligence.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ant.intelligence.data.AntRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class ReceiptProcessingWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val repository: AntRepository,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = runCatching {
        repository.recalculateInsights()
        Result.success()
    }.getOrElse { if (runAttemptCount < 3) Result.retry() else Result.failure() }
}
