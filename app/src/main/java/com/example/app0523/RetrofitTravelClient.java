package com.example.app0523;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitTravelClient {

    private static final String BASE_URL = "http://192.168.219.103:8085";

    private static Retrofit retrofit;

    public static TravelApi getApi() {
        if (retrofit == null) {
            // 타임아웃 설정을 위한 OkHttpClient 생성
            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .connectTimeout(1, TimeUnit.MINUTES) // 연결 타임아웃 1분
                    .readTimeout(1, TimeUnit.MINUTES)    // 읽기 타임아웃 1분 (Read timeout 해결)
                    .writeTimeout(1, TimeUnit.MINUTES)   // 쓰기 타임아웃 1분
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(okHttpClient) // 커스텀 클라이언트 설정
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(TravelApi.class);
    }
}
