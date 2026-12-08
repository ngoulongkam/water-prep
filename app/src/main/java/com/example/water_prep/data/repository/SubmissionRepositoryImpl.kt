package com.example.water_prep.data.repository

import com.example.water_prep.data.local.SubmissionStorage
import com.example.water_prep.di.IoDispatcher
import com.example.water_prep.domain.model.LastSubmission
import com.example.water_prep.domain.repository.SubmissionRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubmissionRepositoryImpl @Inject constructor(
    private val storage: SubmissionStorage,
    @IoDispatcher private val io: CoroutineDispatcher,
) : SubmissionRepository {
    override suspend fun getLast(): LastSubmission? = withContext(io) { storage.load() }

    override suspend fun save(submission: LastSubmission) = withContext(io) {
        storage.save(submission)
    }
}
