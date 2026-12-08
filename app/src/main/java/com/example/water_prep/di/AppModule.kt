package com.example.water_prep.di

import android.content.Context
import android.content.SharedPreferences
import androidx.work.WorkManager
import com.example.water_prep.data.local.PREFS_REMINDERS
import com.example.water_prep.data.local.PREFS_SUBMISSION
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import java.time.Clock
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    @Named(PREFS_SUBMISSION)
    fun submissionPrefs(@ApplicationContext context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_SUBMISSION, Context.MODE_PRIVATE)

    @Provides
    @Singleton
    @Named(PREFS_REMINDERS)
    fun reminderPrefs(@ApplicationContext context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_REMINDERS, Context.MODE_PRIVATE)

    @Provides
    fun workManager(@ApplicationContext context: Context): WorkManager =
        WorkManager.getInstance(context)

    @Provides
    fun clock(): Clock = Clock.systemDefaultZone()

    @Provides
    @IoDispatcher
    fun ioDispatcher(): CoroutineDispatcher = Dispatchers.IO
}
