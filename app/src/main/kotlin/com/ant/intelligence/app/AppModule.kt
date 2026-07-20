package com.ant.intelligence.app

import android.content.Context
import androidx.room.Room
import com.ant.intelligence.data.local.AntDao
import com.ant.intelligence.data.local.AntDatabase
import com.ant.intelligence.data.local.MIGRATION_1_2
import com.ant.intelligence.data.local.MIGRATION_2_3
import com.ant.intelligence.data.remote.MockReceiptExtractionService
import com.ant.intelligence.data.remote.ReceiptExtractionApi
import com.ant.intelligence.data.remote.ReceiptExtractionService
import com.ant.intelligence.data.remote.BearerInterceptor
import com.ant.intelligence.data.remote.ProductionApi
import com.ant.intelligence.data.remote.TokenAuthenticator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import retrofit2.Retrofit
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton fun provideDatabase(@ApplicationContext context: Context): AntDatabase =
        Room.databaseBuilder(context, AntDatabase::class.java, "ant.db").addMigrations(MIGRATION_1_2, MIGRATION_2_3).build()
    @Provides fun provideDao(database: AntDatabase): AntDao = database.antDao()
    @Provides @Singleton fun provideExtractionService(mock: MockReceiptExtractionService, remote: com.ant.intelligence.data.remote.RemoteReceiptExtractionService): ReceiptExtractionService = if (com.ant.intelligence.BuildConfig.DEMO_MODE) mock else remote
    @Provides @Singleton fun provideJson(): Json = Json { ignoreUnknownKeys = false; explicitNulls = false }
    @Provides @Singleton fun provideHttpClient(auth: BearerInterceptor, tokenAuthenticator: TokenAuthenticator): OkHttpClient = OkHttpClient.Builder().addInterceptor(auth).authenticator(tokenAuthenticator).callTimeout(java.time.Duration.ofSeconds(45)).build()
    @Provides @Singleton fun provideRetrofit(client: OkHttpClient): Retrofit = Retrofit.Builder().baseUrl(com.ant.intelligence.BuildConfig.BACKEND_BASE_URL).client(client).build()
    @Provides @Singleton fun provideReceiptApi(retrofit: Retrofit): ReceiptExtractionApi = retrofit.create(ReceiptExtractionApi::class.java)
    @Provides @Singleton fun provideProductionApi(retrofit: Retrofit): ProductionApi = retrofit.create(ProductionApi::class.java)
}
