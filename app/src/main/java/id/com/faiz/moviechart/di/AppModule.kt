package id.com.faiz.moviechart.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import id.com.faiz.moviechart.BuildConfig
import id.com.faiz.moviechart.data.remote.Api
import id.com.faiz.moviechart.data.repository.MovieRepositoryImpl
import id.com.faiz.moviechart.domain.repository.MovieRepository
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                val originalRequest = chain.request()

                val request = originalRequest.newBuilder()
                    .header("Accept", "application/json")
                when {
                    BuildConfig.TMDB_READ_ACCESS_TOKEN.isNotBlank() ->
                        request.header("Authorization", "Bearer ${BuildConfig.TMDB_READ_ACCESS_TOKEN}")
                    BuildConfig.TMDB_API_KEY.isNotBlank() ->
                        request.url(originalRequest.url.newBuilder()
                            .addQueryParameter("api_key", BuildConfig.TMDB_API_KEY)
                            .build())
                }
                chain.proceed(request.build())
            }
            .build()
    }

    @Provides
    @Singleton
    fun provideApi(client: OkHttpClient): Api {
        return Retrofit.Builder()
            .baseUrl("https://api.themoviedb.org/3/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(Api::class.java)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindMovieRepository(
        implementation: MovieRepositoryImpl
    ): MovieRepository
}