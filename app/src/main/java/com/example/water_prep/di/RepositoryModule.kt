package com.example.water_prep.di

import com.example.water_prep.data.repository.ReminderRepositoryImpl
import com.example.water_prep.data.repository.SubmissionRepositoryImpl
import com.example.water_prep.domain.repository.ReminderRepository
import com.example.water_prep.domain.repository.SubmissionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun submissions(impl: SubmissionRepositoryImpl): SubmissionRepository

    @Binds
    abstract fun reminders(impl: ReminderRepositoryImpl): ReminderRepository
}
