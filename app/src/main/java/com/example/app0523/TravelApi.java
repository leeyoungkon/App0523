package com.example.app0523;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface TravelApi {
    @GET("/api/travel/plan")
    Call<TravelPlanResponse> getTravelPlan(@Query("region") String region);
}