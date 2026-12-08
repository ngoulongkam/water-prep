package com.example.water_prep.domain.repository

import com.example.water_prep.domain.model.LastSubmission

interface SubmissionRepository {
    suspend fun getLast(): LastSubmission?
    suspend fun save(submission: LastSubmission)
}
