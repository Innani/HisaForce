package com.example.hisaforce1.data.remote

import android.annotation.SuppressLint
import com.example.hisaforce1.data.remote.request.*
import com.example.hisaforce1.data.remote.response.*
import com.example.hisaforce1.utils.UrlList
import com.jakewharton.retrofit2.adapter.kotlin.coroutines.CoroutineCallAdapterFactory
import kotlinx.coroutines.Deferred
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

interface ApiService {
    @POST(UrlList.URL_OTP_REQ)
    fun postOtpAsync(@Body authRequest: OtpRequest): Deferred<OtpResponse>

    @POST(UrlList.URL_OTP_VALIDATE)
    fun postValidateAsync(@Body validationRequest: ValidasiRequest): Deferred<ValidasiResponse>

    @POST(UrlList.URL_CDN)
    fun postCdnAsync(
        @Header("x-access-token") token: String,
        @Body cdnRequest: CdnRequest
    ): Call<CdnResponse>

    @POST(UrlList.URL_TASK_UPLOAD)
    fun postUploadAsync(
        @Header("x-access-token") token: String,
        @Body taskUploadRequest: TaskUploadRequest
    ): Call<TaskUploadResponse>

    @POST(UrlList.URL_TIMEZONE)
    fun postTimezoneAsync(
        @Header("x-access-token") token: String,
        @Body timezoneRequest: TimezoneRequest
    ): Call<TimezoneResponse>

    @GET(UrlList.URL_SESSION)
    fun postSession(
        @Header("x-access-token") token: String
    ): Call<SessionResponse>

    @Multipart
    @POST(UrlList.URL_UPLOAD_FOTO)
    fun uploadAbsensiAsync(
        @Header("data_created") dataCreated: String,
        @Header("appname") appname: String,
        @Part file: MultipartBody.Part
    ): Call<AbsensiUploadResponse>

    @GET(UrlList.URL_TEMUAN_LIST)
    fun getTemuanList(
        @Header("x-access-token") token: String
    ): Call<TemuanListResponse>

    @GET(UrlList.URL_TEMUAN_LIST+"/{temuan_id}")
    fun getTemuanListDetail(
        @Header("x-access-token") token: String,
        @Path("temuan_id", encoded = true) temuanId: String
    ): Call<KomentarListResponse>

    @POST(UrlList.URL_TEMUAN_TAMBAH)
    fun postTemuanTambah(
        @Header("x-access-token") token: String,
        @Body temuanTambahRequest: TemuanTambahRequest
    ): Call<TemuanTambahResponse>

    @POST(UrlList.URL_TEMUAN_KOMENTAR)
    fun postTemuanKomentar(
        @Header("x-access-token") token: String,
        @Body temuanKomentarRequest: TemuanKomentarRequest
    ): Call<TemuanKomentarResponse>

}

object ApiNetworkReal {

    private val retrofit = Retrofit.Builder()
            .baseUrl(UrlList.BASE_URL)
            .client(getUnsafeOkHttpClient())
            .addConverterFactory(GsonConverterFactory.create())
            .addCallAdapterFactory(CoroutineCallAdapterFactory())
            .build()

    val service = retrofit.create(ApiService::class.java)

    fun getUnsafeOkHttpClient(): OkHttpClient {

        try {
            // Create a trust manager that does not validate certificate chains
            val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
                @SuppressLint("TrustAllX509TrustManager")
                @Throws(CertificateException::class)
                override fun checkClientTrusted(
                        chain: Array<java.security.cert.X509Certificate>,
                        authType: String
                ) {
                }

                @SuppressLint("TrustAllX509TrustManager")
                @Throws(CertificateException::class)
                override fun checkServerTrusted(
                        chain: Array<java.security.cert.X509Certificate>,
                        authType: String
                ) {
                }

                override fun getAcceptedIssuers(): Array<X509Certificate?> {
                    return arrayOfNulls(0)
                }
            })

            // Install the all-trusting trust manager
            val sslContext = SSLContext.getInstance("TLS")
            sslContext.init(
                    null, trustAllCerts,
                    java.security.SecureRandom()
            )
            // Create an ssl socket factory with our all-trusting manager
            val sslSocketFactory = sslContext
                    .socketFactory

            var okHttpClient = OkHttpClient()
            okHttpClient = okHttpClient.newBuilder()
                    .sslSocketFactory(sslSocketFactory)
                    .connectTimeout(300, TimeUnit.SECONDS)
                    .readTimeout(300, TimeUnit.SECONDS)
                    .retryOnConnectionFailure(false)
                    .hostnameVerifier(org.apache.http.conn.ssl.SSLSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER)
                    .build()

            return okHttpClient
        } catch (e: Exception) {
            throw RuntimeException(e)
        }

    }
}

interface ApiServiceBaseURL{
    @GET("url.json")
    fun getBaseUrl(): Call<String>
}

interface ApiServiceWorldTime{
    @GET("api/timezone/"+"{timezone}")
    fun getWorldTime(
        @Path("timezone", encoded = true) timeZone: String
    ): Call<WorldTimeResponse>
}

object ApiNetworkBaseURL{
    val instance: ApiServiceBaseURL by lazy {
        val retrofitGetBase = Retrofit.Builder()
                .baseUrl("https://kacab-1da13-default-rtdb.firebaseio.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        retrofitGetBase.create(ApiServiceBaseURL::class.java)
    }
}

object ApiNetworkWorldTime{
    val instance: ApiServiceWorldTime by lazy {
        val retrofitGetBase = Retrofit.Builder()
                .baseUrl("http://worldtimeapi.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        retrofitGetBase.create(ApiServiceWorldTime::class.java)
    }
}